package com.ecommerce.user_service.entity; // Package for entity classes

// JPA + Hibernate imports for mapping this class to a DB table
import jakarta.persistence.*;

// Validation imports (used for optional validation on fields)
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

// Lombok annotations to reduce boilerplate code (getters, setters, constructors, builder)
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Java standard types
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * User entity that maps to the table: user_service.users
 * It reflects your SQL schema: id, tenant_id, email, password_hash, etc.
 */
@Entity // Marks this class as a JPA entity (table-mapped)
@Table(
        name = "users"
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    // ========== Primary Key ==========

    @Id // Marks this field as the primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // GenerationType.IDENTITY -> uses PostgreSQL's BIGSERIAL auto-increment
    private Long id;

    // ========== Multi-Tenancy ==========

    @Column(name = "tenant_id", nullable = false)
    // UUID representing which tenant (customer/org) this user belongs to.
    // Defaulting here (instead of DB DEFAULT) for simplicity in JPA.
    private UUID tenantId = UUID.randomUUID();

    // ========== Authentication Fields ==========

    @Email // Validation: must be a valid email format
    @NotBlank // Validation: cannot be null or empty
    @Column(name = "email", nullable = false, unique = true, length = 255)
    private String email;

    @NotBlank
    @Column(name = "password_hash", nullable = false, length = 255)
    // Stores the BCRYPT-hashed password, NEVER the raw password.
    private String passwordHash;

    // ========== Profile Fields ==========

    @NotBlank
    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @NotBlank
    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "phone", length = 20)
    private String phone;

    // ========== Role and Status ==========

    // Enum for role: ADMIN, CUSTOMER, MODERATOR
    public enum Role {
        ADMIN,
        CUSTOMER,
        MODERATOR
    }

    // Enum for status: ACTIVE, INACTIVE, SUSPENDED
    public enum Status {
        ACTIVE,
        INACTIVE,
        SUSPENDED
    }

    @Enumerated(EnumType.STRING) // Store enum as VARCHAR ('ADMIN', 'CUSTOMER', ...)
    @Column(name = "role", nullable = false, length = 20)
    private Role role = Role.CUSTOMER; // Default role for new users

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private Status status = Status.ACTIVE; // Default account status

    // ========== Verification Flags ==========

    @Column(name = "email_verified", nullable = false)
    private boolean emailVerified = false;

    @Column(name = "phone_verified", nullable = false)
    private boolean phoneVerified = false;

    // ========== Security / Login Tracking ==========

    @Column(name = "last_login")
    // When the user last successfully logged in
    private LocalDateTime lastLogin;

    @Column(name = "failed_login_attempts", nullable = false)
    // Number of wrong password attempts
    private int failedLoginAttempts = 0;

    @Column(name = "account_locked_until")
    // If set, user is locked until this time (e.g., after too many failed attempts)
    private LocalDateTime accountLockedUntil;

    // ========== Audit Columns ==========

    @Column(name = "created_at", nullable = false)
    // When the row was created (we set manually in service or via default in DB)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at", nullable = false)
    // Last update time (update in service layer or via DB trigger)
    private LocalDateTime updatedAt = LocalDateTime.now();

    @Column(name = "created_by")
    // UUID of the user/admin who created this record (optional)
    private UUID createdBy;

    @Column(name = "updated_by")
    // UUID of the user/admin who last modified this record (optional)
    private UUID updatedBy;

    @Column(name = "deleted_at")
    // Soft-delete timestamp. If not null, the user is "deleted" but row remains.
    private LocalDateTime deletedAt;

    // Convenience method: check if user is logically active
    public boolean isActive() {
        return Status.ACTIVE.equals(status) && deletedAt == null;
    }
}
