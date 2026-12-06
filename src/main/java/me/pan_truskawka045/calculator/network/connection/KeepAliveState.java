package me.pan_truskawka045.calculator.network.connection;

import lombok.Getter;
import lombok.experimental.Accessors;

import java.time.Clock;

@Accessors(fluent = true)
public final class KeepAliveState {
    private static final long DEFAULT_TIMEOUT_MILLIS = 30_000L;

    private final Clock clock;
    private final long timeoutMillis;
    private long sequence;
    @Getter
    private long pendingId;
    private long sentAtMillis;
    @Getter
    private boolean awaitingResponse;

    public KeepAliveState() {
        this(Clock.systemUTC(), DEFAULT_TIMEOUT_MILLIS);
    }

    KeepAliveState(Clock clock, long timeoutMillis) {
        if (timeoutMillis <= 0) {
            throw new IllegalArgumentException("timeoutMillis must be positive");
        }
        this.clock = clock;
        this.timeoutMillis = timeoutMillis;
    }

    public long createId() {
        long now = clock.millis();
        sequence++;
        return (now << 16) ^ sequence;
    }

    public void markSent(long id) {
        pendingId = id;
        sentAtMillis = clock.millis();
        awaitingResponse = true;
    }

    public boolean accept(long id) {
        if (!awaitingResponse || id != pendingId) {
            return false;
        }
        awaitingResponse = false;
        return true;
    }

    public boolean timedOut() {
        return awaitingResponse && clock.millis() - sentAtMillis > timeoutMillis;
    }
}
