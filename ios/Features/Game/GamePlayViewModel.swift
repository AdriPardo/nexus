import Foundation

@MainActor
final class GamePlayViewModel: ObservableObject {
    @Published private(set) var round: CurrentRound?
    @Published private(set) var isLoading = false
    @Published var answerText = ""
    @Published var errorMessage: String?

    let gameId: UUID
    private let gameService: GameServicing
    private let analytics: AnalyticsTracking

    init(gameId: UUID, dependencies: AppDependencies) {
        self.gameId = gameId
        self.gameService = dependencies.makeGameService()
        self.analytics = dependencies.analytics
    }

    func refresh() async {
        isLoading = true
        errorMessage = nil
        defer { isLoading = false }

        do {
            round = try await gameService.fetchCurrentRound(gameId: gameId)
        } catch {
            errorMessage = "No se pudo cargar la ronda."
        }
    }

    func submitAnswer() async -> Bool {
        let trimmed = answerText.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty else { return false }

        isLoading = true
        errorMessage = nil
        defer { isLoading = false }

        do {
            try await gameService.submitAnswer(
                gameId: gameId,
                responseType: "TEXT",
                responseData: trimmed
            )
            answerText = ""
            analytics.track(event: AnalyticsEventName.answerSubmitted, properties: [
                AnalyticsPropertyKey.gameId: gameId.uuidString
            ])
            Haptics.success()
            await refresh()
            return true
        } catch {
            errorMessage = "No se pudo enviar la respuesta."
            return false
        }
    }

    func reveal() async -> RevealResult? {
        isLoading = true
        errorMessage = nil
        defer { isLoading = false }

        do {
            let result = try await gameService.revealRound(gameId: gameId)
            Haptics.success()
            return result
        } catch {
            errorMessage = "No se pudo revelar la ronda."
            return nil
        }
    }

    var canSubmitAnswer: Bool {
        guard let round else { return false }
        return round.status == "ANSWERING" || round.status == "WAITING"
    }

    var canReveal: Bool {
        round?.status == "READY_TO_REVEAL"
    }

    var hasReveal: Bool {
        round?.reveal != nil
    }
}
