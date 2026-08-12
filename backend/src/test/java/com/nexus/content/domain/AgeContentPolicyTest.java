package com.nexus.content.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class AgeContentPolicyTest {

    @Test
    void blocksAdultContentForUsersWithoutBirthDate() {
        assertThat(AgeContentPolicy.canAccess(ContentRating.ADULT, null, LocalDate.of(2026, 8, 12))).isFalse();
    }

    @Test
    void allowsAdultContentForAdults() {
        assertThat(AgeContentPolicy.canAccess(
            ContentRating.ADULT,
            LocalDate.of(2000, 1, 1),
            LocalDate.of(2026, 8, 12)
        )).isTrue();
    }
}
