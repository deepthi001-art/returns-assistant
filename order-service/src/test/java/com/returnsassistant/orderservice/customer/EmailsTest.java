package com.returnsassistant.orderservice.customer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class EmailsTest {

    @Test
    void lowercasesAndTrims() {
        assertThat(Emails.normalize("  Asha.K@Example.COM ")).isEqualTo("asha.k@example.com");
    }

    @Test
    void leavesNormalisedEmailUnchanged() {
        assertThat(Emails.normalize("asha.k@example.com")).isEqualTo("asha.k@example.com");
    }

    @Test
    void rejectsNull() {
        assertThatThrownBy(() -> Emails.normalize(null)).isInstanceOf(IllegalArgumentException.class);
    }
}
