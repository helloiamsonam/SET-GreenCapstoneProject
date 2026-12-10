package com.setgreen.services.implementation;

import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.setgreen.model.ResponseBody;
import com.setgreen.model.Role;
import com.setgreen.model.SignUpForm;
import com.setgreen.model.User;
import com.setgreen.payload.PasswordChangeRequest;
import com.setgreen.repositories.SchoolRepo;
import com.setgreen.repositories.UserRepo;
import com.setgreen.services.UserService;
import com.setgreen.services.mail.MailService;
import com.setgreen.util.SecureTokens;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);
    private static final int INVITE_PASSWORD_LENGTH = 30;
    private static final int RESET_TOKEN_LENGTH = 40;
    private static final Duration RESET_TOKEN_VALIDITY = Duration.ofHours(1);

    private final UserRepo userRepo;
    private final SchoolRepo schoolRepo;
    private final PasswordEncoder passwordEncoder;
    private final MailService mailService;

    @Override
    @Transactional
    public ResponseBody<User> saveUser(SignUpForm suf) {
        if (userRepo.existsByEmail(suf.getEmail())) {
            return new ResponseBody<>(HttpStatus.CONFLICT.value(), "A user with this email already exists", null);
        }
        User user = new User(suf);
        Set<Role> roles = new HashSet<>();
        for (Role role : user.getRoles()) {
            if (role == null || role.getRole() == null) {
                return badRequest("Missing reference in sent roles, ensure all role names and schools exist");
            }
            Role copy = new Role(role.getRole());
            if (role.getRole().hasDistrict()) {
                if (role.getSchool() == null || role.getSchool().getId() == null) {
                    return badRequest("A scheduler must belong to a school");
                }
                copy.setSchool(schoolRepo.findById(role.getSchool().getId()).orElse(null));
                if (copy.getSchool() == null) {
                    return badRequest("School not found");
                }
            }
            roles.add(copy);
        }
        user.setRoles(roles);
        user.setVerified(false);

        String oneTimePassword = SecureTokens.generate(INVITE_PASSWORD_LENGTH);
        user.setPassword(passwordEncoder.encode(oneTimePassword));
        User saved = userRepo.save(user);
        try {
            mailService.sendInvite(saved.getEmail(), oneTimePassword);
        } catch (MailException e) {
            log.warn("Could not send invite email to {}", saved.getEmail(), e);
            userRepo.delete(saved);
            return new ResponseBody<>(HttpStatus.UNPROCESSABLE_CONTENT.value(), "Could not send the invite email", null);
        }
        return new ResponseBody<>(HttpStatus.ACCEPTED.value(), "User Saved", saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseBody<User> fetchByEmail(String email) {
        User u = userRepo.findByEmail(email);
        if (u == null) {
            return new ResponseBody<>(HttpStatus.BAD_REQUEST.value(), "No user found", null);
        }
        return new ResponseBody<>(HttpStatus.ACCEPTED.value(), "Found user", u);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseBody<User> getById(Long id) {
        return userRepo.findById(id)
                .map(u -> new ResponseBody<>(HttpStatus.ACCEPTED.value(), "found user", u))
                .orElseGet(() -> new ResponseBody<>(HttpStatus.BAD_REQUEST.value(), "Did not find user", null));
    }

    @Override
    @Transactional
    public ResponseBody<User> updatePassAndVerify(String email, String newPassword) {
        if (newPassword == null || newPassword.length() < 8) {
            return new ResponseBody<>(HttpStatus.NOT_ACCEPTABLE.value(), "Password must be at least 8 characters", null);
        }
        User user = userRepo.findByEmail(email);
        if (user == null) {
            return new ResponseBody<>(HttpStatus.NOT_ACCEPTABLE.value(), "Did not change password", null);
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setVerified(true);
        user.setResetTokenHash(null);
        user.setResetTokenExpiresAt(null);
        return new ResponseBody<>(HttpStatus.ACCEPTED.value(), "Password Changed", userRepo.save(user));
    }

    @Override
    @Transactional
    public ResponseBody<User> updateProfile(String email, User changes) {
        User user = userRepo.findByEmail(email);
        if (user == null || (changes.getId() != null && !changes.getId().equals(user.getId()))) {
            return new ResponseBody<>(HttpStatus.FORBIDDEN.value(), "You can only edit your own profile", null);
        }
        user.setFirstname(changes.getFirstname());
        user.setLastname(changes.getLastname());
        return new ResponseBody<>(HttpStatus.ACCEPTED.value(), "profile updated", userRepo.save(user));
    }

    @Override
    @Transactional
    public ResponseBody<User> deleteUser(User u) {
        if (u.getId() == null || !userRepo.existsById(u.getId())) {
            return new ResponseBody<>(HttpStatus.BAD_REQUEST.value(), "Could not delete user", u);
        }
        userRepo.deleteById(u.getId());
        return new ResponseBody<>(HttpStatus.ACCEPTED.value(), "User Deleted", u);
    }

    @Override
    @Transactional
    public ResponseBody<User> verifyUser(User u, boolean toSet) {
        return userRepo.findById(u.getId())
                .map(user -> {
                    user.setVerified(toSet);
                    return new ResponseBody<>(HttpStatus.ACCEPTED.value(), "verification updated", userRepo.save(user));
                })
                .orElseGet(() -> new ResponseBody<>(HttpStatus.BAD_REQUEST.value(), "User not found", null));
    }

    @Override
    @Transactional
    public void forgotPassword(String email) {
        User user = email == null ? null : userRepo.findByEmail(email);
        if (user == null) {
            return; // Do not reveal which addresses have accounts.
        }
        String token = SecureTokens.generate(RESET_TOKEN_LENGTH);
        user.setResetTokenHash(SecureTokens.sha256(token));
        user.setResetTokenExpiresAt(Instant.now().plus(RESET_TOKEN_VALIDITY));
        userRepo.save(user);
        try {
            mailService.sendPasswordReset(user.getEmail(), token);
        } catch (MailException e) {
            log.warn("Could not send password reset email", e);
        }
    }

    @Override
    @Transactional
    public void clearPasswordReset(String email) {
        User user = userRepo.findByEmail(email);
        if (user != null && user.getResetTokenHash() != null) {
            user.setResetTokenHash(null);
            user.setResetTokenExpiresAt(null);
            userRepo.save(user);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseBody<User> getByResetToken(String token) {
        User user = findByValidResetToken(token);
        if (user == null) {
            return new ResponseBody<>(HttpStatus.BAD_REQUEST.value(), "Invalid or expired link", null);
        }
        return new ResponseBody<>(HttpStatus.ACCEPTED.value(), "user", user);
    }

    @Override
    @Transactional
    public ResponseBody<User> resetForgotPassword(PasswordChangeRequest p) {
        User user = findByValidResetToken(p.getAccessKey());
        if (user == null) {
            return new ResponseBody<>(HttpStatus.BAD_REQUEST.value(), "Invalid or expired link", null);
        }
        return updatePassAndVerify(user.getEmail(), p.getNewPassword());
    }

    private User findByValidResetToken(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        User user = userRepo.findByResetTokenHash(SecureTokens.sha256(token));
        if (user == null || user.getResetTokenExpiresAt() == null
                || user.getResetTokenExpiresAt().isBefore(Instant.now())) {
            return null;
        }
        return user;
    }

    private static ResponseBody<User> badRequest(String message) {
        return new ResponseBody<>(HttpStatus.BAD_REQUEST.value(), message, null);
    }
}
