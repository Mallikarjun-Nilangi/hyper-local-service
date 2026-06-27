package com.hyperlocal.users.service;

import com.hyperlocal.users.dto.AuthResponse;
import com.hyperlocal.users.dto.LoginRequest;
import com.hyperlocal.users.dto.RegisterRequest;
import com.hyperlocal.users.model.*;
import com.hyperlocal.users.repository.ProviderProfileRepository;
import com.hyperlocal.users.repository.UserRepository;
import com.hyperlocal.users.security.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProviderProfileRepository providerProfileRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        log.info("Request to register user with email: {}", request.getEmail());
        try {
            if (userRepository.existsByEmail(request.getEmail())) {
                log.warn("Email already registered: {}", request.getEmail());
                throw new IllegalArgumentException("Error: Email is already in use!");
            }

            User user = User.builder()
                    .email(request.getEmail())
                    .password(passwordEncoder.encode(request.getPassword()))
                    .name(request.getName())
                    .phoneNumber(request.getPhoneNumber())
                    .role(request.getRole())
                    .build();

            User savedUser = userRepository.save(user);
            log.info("Successfully saved user in database. ID: {}", savedUser.getId());

            if (request.getRole() == Role.PROVIDER) {
                log.info("Registering provider profile details for user ID: {}", savedUser.getId());
                ProviderProfile profile = ProviderProfile.builder()
                        .user(savedUser)
                        .serviceCategory(request.getServiceCategory() != null ? request.getServiceCategory() : "General")
                        .experience(request.getExperience() != null ? request.getExperience() : 0)
                        .availabilityStatus(AvailabilityStatus.OFFLINE)
                        .kycStatus(KycStatus.PENDING)
                        .kycDocumentUrl(null)
                        .hourlyRate(request.getHourlyRate() != null ? request.getHourlyRate() : 0.0)
                        .rating(5.0)
                        .totalRatings(0)
                        .latitude(request.getLatitude() != null ? request.getLatitude() : 0.0)
                        .longitude(request.getLongitude() != null ? request.getLongitude() : 0.0)
                        .build();
                providerProfileRepository.save(profile);
                log.info("Successfully saved provider profile.");
            }

            log.info("Generating JWT token for user: {}", savedUser.getEmail());
            String token = jwtUtil.generateToken(savedUser.getEmail(), savedUser.getRole().name(), savedUser.getId());
            log.info("JWT token generated successfully.");

            return AuthResponse.builder()
                    .token(token)
                    .email(savedUser.getEmail())
                    .name(savedUser.getName())
                    .role(savedUser.getRole().name())
                    .userId(savedUser.getId())
                    .build();

        } catch (Exception e) {
            log.error("Exception occurred during user registration: {}", e.getMessage(), e);
            throw new RuntimeException("Registration failed: " + e.getMessage(), e);
        }
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        log.info("Request to login user: {}", request.getEmail());
        try {
            Optional<User> userOpt = userRepository.findByEmail(request.getEmail());
            if (userOpt.isEmpty() || !passwordEncoder.matches(request.getPassword(), userOpt.get().getPassword())) {
                log.warn("Invalid credentials for user: {}", request.getEmail());
                throw new IllegalArgumentException("Invalid email or password!");
            }

            User user = userOpt.get();
            log.info("Generating token for login user ID: {}", user.getId());
            String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name(), user.getId());

            return AuthResponse.builder()
                    .token(token)
                    .email(user.getEmail())
                    .name(user.getName())
                    .role(user.getRole().name())
                    .userId(user.getId())
                    .build();

        } catch (Exception e) {
            log.error("Exception occurred during login for user {}: {}", request.getEmail(), e.getMessage(), e);
            throw e;
        }
    }

    @Override
    public Map<String, Object> validateToken(String token) {
        log.info("Request to validate JWT token");
        try {
            String username = jwtUtil.extractUsername(token);
            String role = jwtUtil.extractRole(token);
            Long userId = jwtUtil.extractUserId(token);
            boolean isValid = jwtUtil.validateToken(token, username);

            Map<String, Object> body = new HashMap<>();
            body.put("valid", isValid);
            body.put("username", username);
            body.put("role", role);
            body.put("userId", userId);
            return body;
        } catch (Exception e) {
            log.error("Exception occurred during token validation: {}", e.getMessage(), e);
            throw new IllegalArgumentException("Invalid token: " + e.getMessage());
        }
    }

    @Override
    public User getProfile(Long id) {
        log.info("Request to get profile details for user ID: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User profile not found for ID: " + id));
        user.setPassword(null);
        return user;
    }

    @Override
    @Transactional
    public User updateProfile(Long id, User profileUpdate) {
        log.info("Request to update profile for user ID: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User profile not found for ID: " + id));
        
        if (profileUpdate.getName() != null) user.setName(profileUpdate.getName());
        if (profileUpdate.getPhoneNumber() != null) user.setPhoneNumber(profileUpdate.getPhoneNumber());

        User saved = userRepository.save(user);
        saved.setPassword(null);
        return saved;
    }

    // Haversine distance helper
    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double earthRadius = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return earthRadius * c;
    }

    @Override
    public List<Map<String, Object>> searchProviders(String category, double lat, double lon, double radius) {
        log.info("Searching providers. Category: {}, Lat: {}, Lon: {}, Radius: {}km", category, lat, lon, radius);
        List<ProviderProfile> providers;
        if (category != null && !category.trim().isEmpty()) {
            providers = providerProfileRepository.findByServiceCategoryAndKycStatus(category, KycStatus.APPROVED);
        } else {
            providers = providerProfileRepository.findAll().stream()
                    .filter(p -> p.getKycStatus() == KycStatus.APPROVED)
                    .collect(Collectors.toList());
        }

        return providers.stream()
                .filter(p -> p.getAvailabilityStatus() == AvailabilityStatus.AVAILABLE)
                .map(p -> {
                    double dist = calculateDistance(lat, lon, p.getLatitude(), p.getLongitude());
                    if (dist <= radius) {
                        Map<String, Object> map = new HashMap<>();
                        map.put("id", p.getId());
                        map.put("userId", p.getUser().getId());
                        map.put("name", p.getUser().getName());
                        map.put("email", p.getUser().getEmail());
                        map.put("phoneNumber", p.getUser().getPhoneNumber());
                        map.put("serviceCategory", p.getServiceCategory());
                        map.put("experience", p.getExperience());
                        map.put("hourlyRate", p.getHourlyRate());
                        map.put("rating", p.getRating());
                        map.put("totalRatings", p.getTotalRatings());
                        map.put("latitude", p.getLatitude());
                        map.put("longitude", p.getLongitude());
                        map.put("distance", Math.round(dist * 100.0) / 100.0);
                        map.put("availabilityStatus", p.getAvailabilityStatus());
                        return map;
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .sorted(Comparator.comparingDouble((Map<String, Object> m) -> (double) m.get("distance")))
                .collect(Collectors.toList());
    }

    @Override
    public ProviderProfile getProviderProfile(Long userId) {
        log.info("Request to get provider details for user ID: {}", userId);
        ProviderProfile profile = providerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new NoSuchElementException("Provider profile not found for user ID: " + userId));
        profile.getUser().setPassword(null);
        return profile;
    }

    @Override
    @Transactional
    public ProviderProfile updateAvailability(Long userId, AvailabilityStatus status) {
        log.info("Request to update status to {} for provider user ID: {}", status, userId);
        ProviderProfile profile = providerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new NoSuchElementException("Provider profile not found for user ID: " + userId));
        profile.setAvailabilityStatus(status);
        ProviderProfile saved = providerProfileRepository.save(profile);
        saved.getUser().setPassword(null);
        return saved;
    }

    @Override
    @Transactional
    public ProviderProfile updateLocation(Long userId, double lat, double lon) {
        log.info("Request to update coordinates (lat: {}, lon: {}) for provider user ID: {}", lat, lon, userId);
        ProviderProfile profile = providerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new NoSuchElementException("Provider profile not found for user ID: " + userId));
        profile.setLatitude(lat);
        profile.setLongitude(lon);
        ProviderProfile saved = providerProfileRepository.save(profile);
        saved.getUser().setPassword(null);
        return saved;
    }

    @Override
    @Transactional
    public ProviderProfile submitKyc(Long userId, String documentUrl) {
        log.info("Request to submit KYC document for provider user ID: {}", userId);
        ProviderProfile profile = providerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new NoSuchElementException("Provider profile not found for user ID: " + userId));
        profile.setKycDocumentUrl(documentUrl);
        profile.setKycStatus(KycStatus.PENDING);
        ProviderProfile saved = providerProfileRepository.save(profile);
        saved.getUser().setPassword(null);
        return saved;
    }

    @Override
    public List<ProviderProfile> getPendingKyc() {
        log.info("Request to list pending KYC profiles");
        List<ProviderProfile> pending = providerProfileRepository.findByKycStatus(KycStatus.PENDING);
        pending.forEach(p -> p.getUser().setPassword(null));
        return pending;
    }

    @Override
    @Transactional
    public ProviderProfile approveKyc(Long userId, boolean approve) {
        log.info("Request to set KYC status of user ID: {} to {}", userId, approve ? "APPROVED" : "REJECTED");
        ProviderProfile profile = providerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new NoSuchElementException("Provider profile not found for user ID: " + userId));
        profile.setKycStatus(approve ? KycStatus.APPROVED : KycStatus.REJECTED);
        if (approve) {
            profile.setAvailabilityStatus(AvailabilityStatus.AVAILABLE);
        }
        ProviderProfile saved = providerProfileRepository.save(profile);
        saved.getUser().setPassword(null);
        return saved;
    }
}
