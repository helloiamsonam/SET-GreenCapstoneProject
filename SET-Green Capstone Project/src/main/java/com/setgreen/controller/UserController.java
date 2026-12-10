package com.setgreen.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.setgreen.model.ResponseBody;
import com.setgreen.model.RoleName;
import com.setgreen.model.SignUpForm;
import com.setgreen.model.User;
import com.setgreen.payload.JWTLoginSuccessResponse;
import com.setgreen.payload.LoginRequest;
import com.setgreen.payload.PasswordChangeRequest;
import com.setgreen.security.JwtTokenProvider;
import com.setgreen.services.UserService;
import com.setgreen.util.DataObject;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * Sign in, invitations, passwords and profile.
 */
@RestController
@RequestMapping("/api/auth/")
@RequiredArgsConstructor
public class UserController {

    private final ControllerAssistant hlp;
    private final UserService userService;
    private final JwtTokenProvider tokenProvider;
    private final AuthenticationManager authenticationManager;

    /**
     * Regular sign in, for verified users.
     *
     * @return a JWT, or 400 when the credentials are wrong or the account is not verified yet
     */
    @PostMapping("login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticate(loginRequest);
        if (authentication == null) {
            return new ResponseEntity<>("Invalid username or password", HttpStatus.BAD_REQUEST);
        }
        User user = userService.fetchByEmail(authentication.getName()).getResult();
        if (!user.hasVerifiedEmail()) {
            return new ResponseEntity<>("Please verify your email first", HttpStatus.BAD_REQUEST);
        }
        // The user remembered their password: any pending reset link is no longer needed.
        userService.clearPasswordReset(user.getEmail());
        return ResponseEntity.ok(token(authentication));
    }

    /**
     * First sign in from the invitation email, with the one-time password it contains.
     * Only works while the account is not verified; the user then sets their own password.
     */
    @PostMapping("login/invite")
    public ResponseEntity<?> firstTimeLogin(@Valid @RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticate(loginRequest);
        if (authentication == null) {
            return new ResponseEntity<>("Invalid or expired invitation", HttpStatus.BAD_REQUEST);
        }
        if (userService.fetchByEmail(authentication.getName()).getResult().hasVerifiedEmail()) {
            return new ResponseEntity<>("Email already verified", HttpStatus.BAD_REQUEST);
        }
        return ResponseEntity.ok(token(authentication));
    }

    /** Body: {"email": "..."}. Always answers 202 so it cannot be used to discover accounts. */
    @PostMapping("forgotPassword")
    public ResponseBody<Void> forgotPassword(@RequestBody User u) {
        userService.forgotPassword(u.getEmail());
        return new ResponseBody<>(HttpStatus.ACCEPTED.value(),
                "If an account exists for this email, a reset link has been sent", null);
    }

    /** Body: {"newPassword": "...", "accessKey": "token from the emailed link"}. */
    @PostMapping("resetPassword")
    public ResponseBody<User> resetPassword(@Valid @RequestBody PasswordChangeRequest p) {
        return userService.resetForgotPassword(p);
    }

    /** Checks a reset link: .../resetPassword?pwd=[token]. */
    @GetMapping("resetPassword")
    public ResponseBody<User> checkResetToken(@RequestParam("pwd") String pwd) {
        return userService.getByResetToken(pwd);
    }

    /** Sets the signed-in user's password. Body: {"password": "..."}. */
    @PostMapping("setPassword")
    public ResponseBody<User> updatePassword(@RequestBody User u, Authentication auth) {
        return userService.updatePassAndVerify(auth.getName(), u.getPassword());
    }

    /** Updates the signed-in user's first and last name. */
    @PostMapping("edit")
    public ResponseBody<User> editDetails(@RequestBody User u, Authentication auth) {
        return userService.updateProfile(auth.getName(), u);
    }

    /** Invites a user. Assignors can invite schedulers and assignors, admins anyone. */
    @PostMapping("createuser")
    public ResponseBody<User> addNewUser(@Valid @RequestBody SignUpForm suf, Authentication auth) {
        return hlp.getRoleByBest(auth).inviteUser(suf);
    }

    /** Looks up a user by email. Users can look up themselves; assignors and admins anyone. */
    @PostMapping("find/email")
    public ResponseBody<User> getByEmail(@RequestBody DataObject<String> s, Authentication auth) {
        boolean self = auth.getName().equalsIgnoreCase(s.getData());
        if (!self && hlp.getRoleByBest(auth).getName().userLevel() < RoleName.ASSIGNOR.userLevel()) {
            return new ResponseBody<>(HttpStatus.FORBIDDEN.value(), "disallowed", null);
        }
        return userService.fetchByEmail(s.getData());
    }

    private Authentication authenticate(LoginRequest request) {
        try {
            return authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        } catch (org.springframework.security.core.AuthenticationException e) {
            return null;
        }
    }

    private JWTLoginSuccessResponse token(Authentication authentication) {
        String jwt = JwtTokenProvider.TOKEN_PREFIX + tokenProvider.generateToken(authentication);
        return new JWTLoginSuccessResponse(true, jwt, authentication.getAuthorities().toArray());
    }
}
