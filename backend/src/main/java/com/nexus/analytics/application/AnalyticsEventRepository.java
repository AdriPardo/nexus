package com.nexus.analytics.application;

import com.nexus.analytics.domain.AnalyticsEvent;

import java.util.List;

public interface AnalyticsEventRepository {

    void saveAll(List<AnalyticsEvent> events);
}
