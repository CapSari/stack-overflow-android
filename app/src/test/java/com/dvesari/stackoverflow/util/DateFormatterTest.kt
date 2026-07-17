package com.dvesari.stackoverflow.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.util.concurrent.TimeUnit

class DateFormatterTest {

    @Test
    fun `just now for sub-minute differences`() {
        val now = 1_700_000_000_000L
        val epochSeconds = now / 1000

        assertThat(DateFormatter.relative(epochSeconds, now)).isEqualTo("just now")
    }

    @Test
    fun `minutes ago for sub-hour differences`() {
        val now = 1_700_000_000_000L
        val epochSeconds = (now - TimeUnit.MINUTES.toMillis(5)) / 1000

        assertThat(DateFormatter.relative(epochSeconds, now)).isEqualTo("5m ago")
    }

    @Test
    fun `days ago for sub-month differences`() {
        val now = 1_700_000_000_000L
        val epochSeconds = (now - TimeUnit.DAYS.toMillis(3)) / 1000

        assertThat(DateFormatter.relative(epochSeconds, now)).isEqualTo("3d ago")
    }

    @Test
    fun `short date formats as MMM d yy`() {
        // 2019-06-03T00:00:00Z
        val epochSeconds = 1559520000L

        assertThat(DateFormatter.shortDate(epochSeconds)).contains("'19")
    }
}
