import Foundation

protocol AnalyticsServicing {
    func track(events: [TrackedAnalyticsEvent]) async throws
}

struct TrackedAnalyticsEvent {
    let name: String
    let properties: [String: String]
    let occurredAt: Date
}

struct AnalyticsService: AnalyticsServicing {
    private let apiClient: APIClient
    private let platform: String
    private let appVersion: String

    init(
        apiClient: APIClient,
        platform: String = "ios",
        appVersion: String = Bundle.main.infoDictionary?["CFBundleShortVersionString"] as? String ?? "1.0.0"
    ) {
        self.apiClient = apiClient
        self.platform = platform
        self.appVersion = appVersion
    }

    func track(events: [TrackedAnalyticsEvent]) async throws {
        guard !events.isEmpty else { return }

        let formatter = ISO8601DateFormatter()
        formatter.formatOptions = [.withInternetDateTime]

        let payload: [[String: Any]] = events.map { event in
            [
                "name": event.name,
                "properties": event.properties,
                "occurredAt": formatter.string(from: event.occurredAt)
            ]
        }

        let _: EmptyResponse = try await apiClient.send(
            APIRequest(
                path: "/analytics/events",
                method: .post,
                body: .json([
                    "events": payload,
                    "platform": platform,
                    "appVersion": appVersion
                ])
            )
        )
    }
}
