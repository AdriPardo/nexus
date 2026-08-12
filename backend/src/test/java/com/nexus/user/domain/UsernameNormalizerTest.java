package com.nexus.user.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UsernameNormalizerTest {

    @Test
    void normalizesCaseWhitespaceAndSymbols() {
        assertThat(UsernameNormalizer.normalize("  ÁlEx.The-1  ")).isEqualTo("lex.the-1");
    }
}
