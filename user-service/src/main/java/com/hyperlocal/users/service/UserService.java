package com.hyperlocal.users.service;

import com.hyperlocal.users.dto.AuthResponse;
import com.hyperlocal.users.dto.LoginRequest;
import com.hyperlocal.users.dto.RegisterRequest;
import com.hyperlocal.users.model.AvailabilityStatus;
import com.hyperlocal.users.model.ProviderProfile;
import com.hyperlocal.users.model.User;
import java.util.List;
import java.util.Map;

public interface UserService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    Map<String, Object> validateToken(String token);
    User getProfile(Long id);
    User updateProfile(Long id, User profileUpdate);
    List<Map<String, Object>> searchProviders(String category, double lat, double lon, double radius);
    ProviderProfile getProviderProfile(Long userId);
    ProviderProfile updateAvailability(Long userId, AvailabilityStatus status);
    ProviderProfile updateLocation(Long userId, double lat, double lon);
    ProviderProfile submitKyc(Long userId, String documentUrl);
    List<ProviderProfile> getPendingKyc();
    ProviderProfile approveKyc(Long userId, boolean approve);
}
