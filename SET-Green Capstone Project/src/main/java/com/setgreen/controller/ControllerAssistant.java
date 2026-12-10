package com.setgreen.controller;

import java.util.Objects;
import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.setgreen.model.Game;
import com.setgreen.model.Role;
import com.setgreen.model.RoleName;
import com.setgreen.model.Teams;
import com.setgreen.model.User;
import com.setgreen.repositories.TeamsRepo;
import com.setgreen.repositories.UserRepo;
import com.setgreen.services.usergroups.RoleManager;
import com.setgreen.services.usergroups.UserReference;

import lombok.RequiredArgsConstructor;

/**
 * Works out which role strategy applies to the caller for a request.
 * Admins and assignors act on everything. A scheduler only acts on games and teams of their own school.
 */
@Component
@RequiredArgsConstructor
public class ControllerAssistant {

    /** Which team of a game the caller's school must own. */
    public enum TeamSide { HOME, AWAY, EITHER }

    private final RoleManager roleManager;
    private final UserRepo userRepo;
    private final TeamsRepo teamsRepo;

    /** @return the strategy for the best role the user holds. */
    public UserReference getRoleByBest(Authentication auth) {
        RoleName best = RoleName.UNFOUND;
        for (GrantedAuthority authority : auth.getAuthorities()) {
            try {
                RoleName rn = RoleName.valueOf(authority.getAuthority());
                if (rn.userLevel() > best.userLevel()) {
                    best = rn;
                }
            } catch (IllegalArgumentException ignored) {
                // Not one of our roles.
            }
        }
        return roleManager.build(best);
    }

    /** @return the strategy for the caller's best role that may act on this team. */
    @Transactional(readOnly = true)
    public UserReference getRoleByTeam(Authentication auth, Teams t) {
        Optional<Teams> team = Optional.ofNullable(t).flatMap(x -> teamsRepo.findById(x.getId()));
        Long schoolId = team.map(Teams::getSchool).map(s -> s.getId()).orElse(null);
        return roleManager.build(bestRole(auth, schoolId, null));
    }

    /** @return the strategy for the caller's best role that may act on this game. */
    @Transactional(readOnly = true)
    public UserReference getRoleByTeam(Authentication auth, Game g, TeamSide side) {
        Long homeSchool = side == TeamSide.AWAY ? null : schoolOfTeam(g.getHometeamId());
        Long awaySchool = side == TeamSide.HOME ? null : schoolOfTeam(g.getAwayteamId());
        return roleManager.build(bestRole(auth, homeSchool, awaySchool));
    }

    private RoleName bestRole(Authentication auth, Long schoolA, Long schoolB) {
        RoleName best = RoleName.UNFOUND;
        User user = userRepo.findByEmail(auth.getName());
        if (user == null) {
            return best;
        }
        for (Role role : user.getRoles()) {
            RoleName rn = role.getRole();
            if (rn == null || rn.userLevel() <= best.userLevel()) {
                continue;
            }
            if (!rn.hasDistrict()) {
                best = rn;
            } else if (role.getSchool() != null) {
                Long own = role.getSchool().getId();
                if (own != null && (own.equals(schoolA) || own.equals(schoolB))) {
                    best = rn;
                }
            }
        }
        return best;
    }

    private Long schoolOfTeam(Long teamId) {
        if (teamId == null) {
            return null;
        }
        return teamsRepo.findById(teamId)
                .map(Teams::getSchool)
                .filter(Objects::nonNull)
                .map(s -> s.getId())
                .orElse(null);
    }
}
