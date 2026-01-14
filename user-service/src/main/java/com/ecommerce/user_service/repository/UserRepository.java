package com.ecommerce.user_service.repository;

import com.ecommerce.user_service.entity.User;
import com.ecommerce.user_service.entity.User.Status;
import com.ecommerce.user_service.entity.User.Role;
import org.springframework.context.annotation.Bean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository for User entity.
 * Provides CRUD + custom finder methods.
 */
@Component
public interface UserRepository extends JpaRepository<User, Long> {

    // Find by email where not soft-deleted
    Optional<User> findByEmailAndDeletedAtIsNull(String email);

    // For multi-tenancy + filtering
    Page<User> findAllByTenantIdAndStatusAndDeletedAtIsNull(UUID tenantId, Status status, Pageable pageable);

    // Admin uses: find all users by role in a tenant
    Page<User> findAllByTenantIdAndRoleAndDeletedAtIsNull(UUID tenantId, Role role, Pageable pageable);

    // Soft-delete helper: check existing before mark deleted_at
    boolean existsByIdAndDeletedAtIsNull(Long id);
}
