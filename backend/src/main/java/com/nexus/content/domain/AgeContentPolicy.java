package com.nexus.content.domain;

import java.time.LocalDate;
import java.time.Period;

public final class AgeContentPolicy {

    private AgeContentPolicy() {
    }

    public static boolean canAccess(ContentRating rating, LocalDate birthDate, LocalDate today) {
        if (rating != ContentRating.ADULT) {
            return true;
        }
        if (birthDate == null) {
            return false;
        }
        return Period.between(birthDate, today).getYears() >= 18;
    }
}
