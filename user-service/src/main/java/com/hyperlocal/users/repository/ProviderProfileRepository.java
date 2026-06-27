package com.hyperlocal.users.repository;

import com.hyperlocal.users.model.AvailabilityStatus;
import com.hyperlocal.users.model.KycStatus;
import com.hyperlocal.users.model.ProviderProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ProviderProfileRepository extends JpaRepository<ProviderProfile, Long> {
    Optional<ProviderProfile> findByUserId(Long userId);
    List<ProviderProfile> findByKycStatus(KycStatus kycStatus);
    List<ProviderProfile> findByServiceCategoryAndKycStatus(String serviceCategory, KycStatus kycStatus);
    List<ProviderProfile> findByServiceCategoryAndAvailabilityStatusAndKycStatus(
            String serviceCategory, AvailabilityStatus availabilityStatus, KycStatus kycStatus);
}
