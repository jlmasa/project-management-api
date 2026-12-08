package com.jlmasa.pms_backend.support;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicReference;

@TestConfiguration
public class TestClockConfig {

    @Bean
    @Primary
    public Clock clock() {
        return new MutableClock(Instant.parse("2026-01-01T00:00:00Z"));
    }

    public static class MutableClock extends Clock {
        private final AtomicReference<Instant> current;
        public MutableClock(Instant start) { this.current = new AtomicReference<>(start); }
        public void advanceTo(Instant instant) { current.set(instant); }
        public void advanceBy(java.time.Duration duration) { current.updateAndGet(i -> i.plus(duration));}
        @Override public ZoneOffset getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(java.time.ZoneId zone) { return this; }
        @Override public Instant instant() { return current.get(); }
    }
}
