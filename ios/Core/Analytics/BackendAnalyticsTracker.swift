import Foundation

final class BackendAnalyticsTracker: AnalyticsTracking {
    private let analyticsService: AnalyticsServicing
    private let queue = DispatchQueue(label: "com.nexus.analytics.queue")
    private var pendingEvents: [TrackedAnalyticsEvent] = []

    init(analyticsService: AnalyticsServicing) {
        self.analyticsService = analyticsService
    }

    func track(event: String, properties: [String: String]) {
        queue.async { [weak self] in
            self?.pendingEvents.append(
                TrackedAnalyticsEvent(name: event, properties: properties, occurredAt: Date())
            )
            self?.flushLocked()
        }
    }

    private func flushLocked() {
        guard !pendingEvents.isEmpty else { return }
        let batch = pendingEvents
        pendingEvents = []

        Task {
            try? await analyticsService.track(events: batch)
        }
    }
}
