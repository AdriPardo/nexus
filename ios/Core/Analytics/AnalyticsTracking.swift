import Foundation

protocol AnalyticsTracking {
    func track(event: String, properties: [String: String])
}

struct NoopAnalyticsTracker: AnalyticsTracking {
    func track(event: String, properties: [String : String]) {
    }
}
