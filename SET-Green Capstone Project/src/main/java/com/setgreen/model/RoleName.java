package com.setgreen.model;

/**
 * The roles of the system, with a clearance level used to compare them.
 */
public enum RoleName {
    /** System administrators. */
    ADMIN(12000, false),
    /** Referee assignors: approve games and manage schools and teams. */
    ASSIGNOR(8000, false),
    /** School scheduling representatives: request and accept games for their school. */
    USER(4000, true),
    /** Fallback for an unknown role: every action is refused. */
    UNFOUND(-1, false);

    private final int userLevel;
    private final boolean hasDistrict;

    RoleName(int userLevel, boolean hasDistrict) {
        this.userLevel = userLevel;
        this.hasDistrict = hasDistrict;
    }

    /** @return the clearance level, used for "greater than" comparisons between roles. */
    public int userLevel() {
        return userLevel;
    }

    /** @return whether a user with this role belongs to a school (and so to a district). */
    public boolean hasDistrict() {
        return hasDistrict;
    }
}
