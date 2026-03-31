package com.jewelry.jewelry_management_system.repository.Authentication;

import com.jewelry.jewelry_management_system.entity.for_authentication.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AuthenticationRepository extends JpaRepository<User, UUID> {
      User findUserByEmail(String email);
      User findUserById(UUID id);
}
