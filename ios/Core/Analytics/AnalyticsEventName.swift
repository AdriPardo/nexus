import Foundation

enum AnalyticsEventName {
    static let signIn = "sign_in"
    static let homeView = "home_view"
    static let gameStarted = "game_started"
    static let answerSubmitted = "answer_submitted"
    static let revealViewed = "reveal_viewed"
    static let betaRedeemed = "beta_redeemed"
}

enum AnalyticsPropertyKey {
    static let source = "source"
    static let contextType = "context_type"
    static let gameMode = "game_mode"
    static let packId = "pack_id"
    static let gameId = "game_id"
}
