package com.jewelry.jewelry_management_system.repository.Authentication;

import com.jewelry.jewelry_management_system.entity.for_authentication.CustomerProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CustomerProfileRepository extends JpaRepository<CustomerProfile, UUID> {
}
