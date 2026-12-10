package com.setgreen.model;

import java.time.Instant;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

import org.hibernate.annotations.NaturalId;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@Entity
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NaturalId
    @NotBlank(message = "Email cannot be empty")
    @Email(message = "Username needs to be an email")
    @Column(unique = true)
    private String email;

    @NotBlank(message = "First name cannot be empty")
    private String firstname;

    @NotBlank(message = "Last name cannot be empty")
    private String lastname;

    /** BCrypt hash. Accepted in requests (to set a new password) but never written to responses. */
    @ToString.Exclude
    @NotBlank(message = "Password cannot be empty")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date create_At;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date update_At;

    /** SHA-256 hash of the password reset token, if a reset was requested. */
    @JsonIgnore
    @ToString.Exclude
    @Column(length = 64)
    private String resetTokenHash;

    @JsonIgnore
    private Instant resetTokenExpiresAt;

    @EqualsAndHashCode.Exclude
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private Set<Role> roles = new HashSet<>();

    private Boolean verified;

    public User(SignUpForm suf) {
        email = suf.getEmail();
        firstname = suf.getFirstname();
        lastname = suf.getLastname();
        roles.add(suf.getRole());
    }

    /** @return true when the user has finished the invitation (set their own password). */
    public boolean hasVerifiedEmail() {
        return Boolean.TRUE.equals(verified);
    }

    @PrePersist
    protected void onCreate() {
        this.create_At = new Date();
    }

    @PreUpdate
    protected void onUpdate() {
        this.update_At = new Date();
    }
}
