package com.nexus.content.domain;

public enum ContentRating {
    GENERAL,
    TEEN,
    MATURE,
    ADULT;

    public boolean isAllowedForAdult(boolean adult) {
        return this != ADULT || adult;
    }
}
