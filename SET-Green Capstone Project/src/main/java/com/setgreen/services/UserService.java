package com.setgreen.services;

import com.setgreen.model.ResponseBody;
import com.setgreen.model.SignUpForm;
import com.setgreen.model.User;
import com.setgreen.payload.PasswordChangeRequest;

public interface UserService {

    /** Invites a new user: creates the account with a one-time password and emails it. */
    ResponseBody<User> saveUser(SignUpForm suf);

    ResponseBody<User> fetchByEmail(String email);

    ResponseBody<User> getById(Long id);

    /** Sets a new password for the signed-in user and marks the account as verified. */
    ResponseBody<User> updatePassAndVerify(String email, String newPassword);

    /** Updates first and last name of the signed-in user. */
    ResponseBody<User> updateProfile(String email, User changes);

    ResponseBody<User> deleteUser(User u);

    ResponseBody<User> verifyUser(User u, boolean toSet);

    /** Emails a password reset link if the address belongs to a user. Never reveals whether it does. */
    void forgotPassword(String email);

    /** Clears a pending password reset (the user remembered the password and signed in). */
    void clearPasswordReset(String email);

    ResponseBody<User> resetForgotPassword(PasswordChangeRequest p);

    ResponseBody<User> getByResetToken(String token);
}
