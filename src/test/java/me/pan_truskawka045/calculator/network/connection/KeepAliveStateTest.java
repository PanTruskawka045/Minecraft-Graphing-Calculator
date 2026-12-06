package me.pan_truskawka045.calculator.network.connection;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KeepAliveStateTest {
    @Test
    void generatedIdsChangeEvenWithinSameMillisecond() {
        MutableClock clock = new MutableClock(1000);
        KeepAliveState state = new KeepAliveState(clock, 1000);

        assertNotEquals(state.createId(), state.createId());
    }

    @Test
    void acceptClearsOnlyMatchingPendingId() {
        MutableClock clock = new MutableClock(1000);
        KeepAliveState state = new KeepAliveState(clock, 1000);
        long id = state.createId();
        state.markSent(id);

        assertFalse(state.accept(id + 1));
        assertTrue(state.awaitingResponse());
        assertTrue(state.accept(id));
        assertFalse(state.awaitingResponse());
    }

    @Test
    void timedOutAfterConfiguredMillis() {
        MutableClock clock = new MutableClock(1000);
        KeepAliveState state = new KeepAliveState(clock, 500);
        state.markSent(77);

        clock.setMillis(1500);
        assertFalse(state.timedOut());
        clock.setMillis(1501);
        assertTrue(state.timedOut());
    }

    @Test
    void rejectsNonPositiveTimeout() {
        assertThrows(IllegalArgumentException.class, () -> new KeepAliveState(new MutableClock(0), 0));
    }

    private static final class MutableClock extends Clock {
        private long millis;

        private MutableClock(long millis) {
            this.millis = millis;
        }

        private void setMillis(long millis) {
            this.millis = millis;
        }

        @Override
        public ZoneId getZone() {
            return ZoneId.of("UTC");
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return Instant.ofEpochMilli(millis);
        }
    }
}
