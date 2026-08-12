package com.nexus.shared.infrastructure.time;

import com.nexus.shared.application.ClockPort;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Component
public class SystemClockAdapter implements ClockPort {

    @Override
    public OffsetDateTime now() {
        return OffsetDateTime.now(ZoneOffset.UTC);
    }
}
