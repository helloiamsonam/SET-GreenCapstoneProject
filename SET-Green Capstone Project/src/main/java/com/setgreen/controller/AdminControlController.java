package com.setgreen.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.setgreen.model.Game;
import com.setgreen.model.ResponseBody;
import com.setgreen.model.User;
import com.setgreen.model.scheduling.EventDay;
import com.setgreen.services.AdminControlService;

import lombok.RequiredArgsConstructor;

/**
 * User management, blocked days and game approval for assignors and admins.
 */
@RestController
@RequestMapping("/api/admin/")
@RequiredArgsConstructor
public class AdminControlController {

    private final ControllerAssistant hlp;
    private final AdminControlService adminControlService;

    @GetMapping("viewUnverifiedUser")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'ASSIGNOR')")
    public List<User> viewUnverified() {
        return adminControlService.viewUnverifiedUser();
    }

    @GetMapping("users")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'ASSIGNOR')")
    public List<User> viewAll() {
        return adminControlService.viewAllUsers();
    }

    @PostMapping("user/remove")
    public ResponseBody<User> removeUser(@RequestBody User u, Authentication auth) {
        return hlp.getRoleByBest(auth).removeUser(u);
    }

    /** Body: {"id": long, "verified": bool}. */
    @PostMapping("user/update/verify")
    public ResponseBody<User> updateUserVerify(@RequestBody User u, Authentication auth) {
        return hlp.getRoleByBest(auth).verifyUser(u);
    }

    @PostMapping("day/ban")
    public ResponseBody<EventDay> banDay(@RequestBody EventDay d, Authentication auth) {
        return hlp.getRoleByBest(auth).addEventDay(d);
    }

    @PostMapping("day/allow")
    public ResponseBody<EventDay> unbanDay(@RequestBody EventDay d, Authentication auth) {
        return hlp.getRoleByBest(auth).removeEventDay(d);
    }

    @PostMapping("game/verify")
    public ResponseBody<Long> verifyGame(@RequestBody Game g, Authentication auth) {
        return hlp.getRoleByBest(auth).approveGame(auth, g.getId());
    }
}
