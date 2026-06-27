package com.hyperlocal.users.model;

import jakarta.persistence.*;

@Entity
@Table(name = "provider_profiles")
public class ProviderProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "service_category", nullable = false)
    private String serviceCategory;

    @Column(nullable = false)
    private Integer experience;

    @Enumerated(EnumType.STRING)
    @Column(name = "availability_status", nullable = false)
    private AvailabilityStatus availabilityStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "kyc_status", nullable = false)
    private KycStatus kycStatus;

    @Column(name = "kyc_document_url")
    private String kycDocumentUrl;

    @Column(name = "hourly_rate", nullable = false)
    private Double hourlyRate;

    @Column(nullable = false)
    private Double rating;

    @Column(name = "total_ratings", nullable = false)
    private Integer totalRatings;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    // Constructors
    public ProviderProfile() {}

    public ProviderProfile(Long id, User user, String serviceCategory, Integer experience,
                           AvailabilityStatus availabilityStatus, KycStatus kycStatus, String kycDocumentUrl,
                           Double hourlyRate, Double rating, Integer totalRatings, Double latitude, Double longitude) {
        this.id = id;
        this.user = user;
        this.serviceCategory = serviceCategory;
        this.experience = experience;
        this.availabilityStatus = availabilityStatus;
        this.kycStatus = kycStatus;
        this.kycDocumentUrl = kycDocumentUrl;
        this.hourlyRate = hourlyRate;
        this.rating = rating;
        this.totalRatings = totalRatings;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getServiceCategory() { return serviceCategory; }
    public void setServiceCategory(String serviceCategory) { this.serviceCategory = serviceCategory; }

    public Integer getExperience() { return experience; }
    public void setExperience(Integer experience) { this.experience = experience; }

    public AvailabilityStatus getAvailabilityStatus() { return availabilityStatus; }
    public void setAvailabilityStatus(AvailabilityStatus availabilityStatus) { this.availabilityStatus = availabilityStatus; }

    public KycStatus getKycStatus() { return kycStatus; }
    public void setKycStatus(KycStatus kycStatus) { this.kycStatus = kycStatus; }

    public String getKycDocumentUrl() { return kycDocumentUrl; }
    public void setKycDocumentUrl(String kycDocumentUrl) { this.kycDocumentUrl = kycDocumentUrl; }

    public Double getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(Double hourlyRate) { this.hourlyRate = hourlyRate; }

    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }

    public Integer getTotalRatings() { return totalRatings; }
    public void setTotalRatings(Integer totalRatings) { this.totalRatings = totalRatings; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    // Static Builder Class
    public static ProviderProfileBuilder builder() {
        return new ProviderProfileBuilder();
    }

    public static class ProviderProfileBuilder {
        private Long id;
        private User user;
        private String serviceCategory;
        private Integer experience;
        private AvailabilityStatus availabilityStatus;
        private KycStatus kycStatus;
        private String kycDocumentUrl;
        private Double hourlyRate;
        private Double rating;
        private Integer totalRatings;
        private Double latitude;
        private Double longitude;

        public ProviderProfileBuilder id(Long id) { this.id = id; return this; }
        public ProviderProfileBuilder user(User user) { this.user = user; return this; }
        public ProviderProfileBuilder serviceCategory(String serviceCategory) { this.serviceCategory = serviceCategory; return this; }
        public ProviderProfileBuilder experience(Integer experience) { this.experience = experience; return this; }
        public ProviderProfileBuilder availabilityStatus(AvailabilityStatus availabilityStatus) { this.availabilityStatus = availabilityStatus; return this; }
        public ProviderProfileBuilder kycStatus(KycStatus kycStatus) { this.kycStatus = kycStatus; return this; }
        public ProviderProfileBuilder kycDocumentUrl(String kycDocumentUrl) { this.kycDocumentUrl = kycDocumentUrl; return this; }
        public ProviderProfileBuilder hourlyRate(Double hourlyRate) { this.hourlyRate = hourlyRate; return this; }
        public ProviderProfileBuilder rating(Double rating) { this.rating = rating; return this; }
        public ProviderProfileBuilder totalRatings(Integer totalRatings) { this.totalRatings = totalRatings; return this; }
        public ProviderProfileBuilder latitude(Double latitude) { this.latitude = latitude; return this; }
        public ProviderProfileBuilder longitude(Double longitude) { this.longitude = longitude; return this; }

        public ProviderProfile build() {
            return new ProviderProfile(id, user, serviceCategory, experience, availabilityStatus, kycStatus,
                    kycDocumentUrl, hourlyRate, rating, totalRatings, latitude, longitude);
        }
    }
}
