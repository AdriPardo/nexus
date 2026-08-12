package com.nexus.shared.application;

import java.time.OffsetDateTime;

public interface ClockPort {

    OffsetDateTime now();
}
