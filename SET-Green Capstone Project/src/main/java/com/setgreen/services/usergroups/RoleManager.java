package com.setgreen.services.usergroups;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.setgreen.model.RoleName;

/**
 * Looks up the {@link UserReference} strategy bean for a role.
 */
@Service
public class RoleManager {

    private final Map<RoleName, UserReference> strategies = new EnumMap<>(RoleName.class);

    public RoleManager(List<UserReference> usergroups) {
        for (UserReference ur : usergroups) {
            strategies.put(ur.getName(), ur);
        }
    }

    /**
     * @param rn role of the caller, may be null
     * @return the strategy for that role, or the one that refuses everything when the role is unknown
     */
    public UserReference build(RoleName rn) {
        return strategies.get(rn == null ? RoleName.UNFOUND : rn);
    }
}
