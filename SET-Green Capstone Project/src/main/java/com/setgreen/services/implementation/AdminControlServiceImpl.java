package com.setgreen.services.implementation;

import java.util.List;

import org.springframework.stereotype.Service;

import com.setgreen.model.User;
import com.setgreen.repositories.UserRepo;
import com.setgreen.services.AdminControlService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminControlServiceImpl implements AdminControlService {

    private final UserRepo userRepo;

    @Override
    public List<User> viewUnverifiedUser() {
        return userRepo.findUnverifiedUsers();
    }

    @Override
    public List<User> viewAllUsers() {
        return userRepo.findAll();
    }
}
