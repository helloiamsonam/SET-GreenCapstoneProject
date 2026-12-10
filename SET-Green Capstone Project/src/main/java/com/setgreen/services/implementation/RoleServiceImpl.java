package com.setgreen.services.implementation;

import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.setgreen.model.Role;
import com.setgreen.model.User;
import com.setgreen.repositories.UserRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl {

    private final UserRepo userRepo;

    /** @return the roles of the user with this email, empty when there is no such user. */
    @Transactional(readOnly = true)
    public Iterable<Role> findByEmail(String email) {
        User user = userRepo.findByEmail(email);
        return user == null ? Set.of() : user.getRoles();
    }
}
