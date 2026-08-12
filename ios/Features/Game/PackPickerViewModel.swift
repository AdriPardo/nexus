import Foundation

@MainActor
final class PackPickerViewModel: ObservableObject {
    @Published private(set) var packs: [PackSummary] = []
    @Published private(set) var isLoading = false
    @Published var errorMessage: String?
    @Published var selectedPackId: UUID?
    @Published var selectedGameMode = "DIRECT_QUESTION"

    let contextType: String
    let contextId: UUID
    let participantUserIds: [UUID]

    private let packService: PackCatalogServicing
    private let gameService: GameServicing
    private let analytics: AnalyticsTracking

    init(
        contextType: String,
        contextId: UUID,
        participantUserIds: [UUID],
        dependencies: AppDependencies
    ) {
        self.contextType = contextType
        self.contextId = contextId
        self.participantUserIds = participantUserIds
        self.packService = dependencies.makePackCatalogService()
        self.gameService = dependencies.makeGameService()
        self.analytics = dependencies.analytics
    }

    func load() async {
        isLoading = true
        errorMessage = nil
        defer { isLoading = false }

        do {
            let allPacks = try await packService.fetchPacks()
            packs = allPacks.filter { $0.contextTypes.contains(contextType) }
            selectedPackId = packs.first?.id
        } catch {
            errorMessage = "No se pudieron cargar los packs."
        }
    }

    func startGame() async -> UUID? {
        guard let packId = selectedPackId else { return nil }

        isLoading = true
        errorMessage = nil
        defer { isLoading = false }

        do {
            let game = try await gameService.createGame(
                request: CreateGameRequest(
                    contextType: contextType,
                    contextId: contextId,
                    gameMode: selectedGameMode,
                    packId: packId,
                    participantUserIds: participantUserIds
                )
            )
            let started = try await gameService.startGame(gameId: game.id)
            analytics.track(event: AnalyticsEventName.gameStarted, properties: [
                AnalyticsPropertyKey.contextType: contextType,
                AnalyticsPropertyKey.gameMode: selectedGameMode,
                AnalyticsPropertyKey.packId: packId.uuidString,
                AnalyticsPropertyKey.gameId: started.id.uuidString
            ])
            Haptics.success()
            return started.id
        } catch {
            errorMessage = "No se pudo iniciar la partida."
            return nil
        }
    }

    let gameModes = [
        ("DIRECT_QUESTION", "Pregunta directa"),
        ("PREDICTION", "Predicción"),
        ("GROUP_VOTE", "Voto grupal"),
        ("SECRET_MATCH", "Match secreto")
    ]
}
