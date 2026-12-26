package pl.uekat.kakuteshop.model.user;

import jakarta.persistence.*;
import pl.uekat.kakuteshop.model.common.BaseEntity;

import java.time.Instant;
import java.util.Locale;

@Entity
@Table(name = "users",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_user_email",
                columnNames = "email"))
public class User extends BaseEntity {
    @Column(nullable = false, length = 100)
    private String firstName;
    @Column(nullable = false, length = 100)
    private String lastName;
    @Column(nullable = false, length = 320)
    private String email;
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;
    @Column(length = 30)
    private String phoneNumber;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private UserRole role = UserRole.CUSTOMER;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private UserStatus status = UserStatus.UNVERIFIED;
    private Instant lastLoginAt;
//todo   opcjonalne pola blokady konta po nieudanych próbach logowania
//    int failedLoginAttempts;
//    Instant lockedUntil;
    protected User() {
    }

    public static User create(String firstName, String lastName, String email, String passwordHash) {
        User u = new User();
        u.firstName = firstName;
        u.lastName = lastName;
        u.setEmail(email);
        u.passwordHash = passwordHash;
        return u;
    }

    public static String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String v) {
        firstName = v;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String v) {
        lastName = v;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String v) {
        email = normalizeEmail(v);
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String v) {
        passwordHash = v;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String v) {
        phoneNumber = v;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole v) {
        role = v;
    }

    public UserStatus getStatus() {
        return status;
    }

    public void setStatus(UserStatus v) {
        status = v;
    }

    public Instant getLastLoginAt() {
        return lastLoginAt;
    }

    public void setLastLoginAt(Instant v) {
        lastLoginAt = v;
    }
}
