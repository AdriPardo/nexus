import Foundation

@MainActor
final class PartyLobbyViewModel: ObservableObject {
    @Published private(set) var party: PartyDetail?
    @Published private(set) var isLoading = false
    @Published var errorMessage: String?

    private let partyId: UUID?
    private let partyService: PartyServicing
    private let sessionManager: SessionManager
    private let analytics: AnalyticsTracking

    init(dependencies: AppDependencies, partyId: UUID? = nil) {
        self.partyId = partyId
        self.partyService = dependencies.makePartyService()
        self.sessionManager = dependencies.sessionManager
        self.analytics = dependencies.analytics
    }

    func load() async {
        guard let partyId = partyId ?? sessionManager.guestPartyId else {
            errorMessage = "No se encontró la party."
            return
        }

        isLoading = true
        errorMessage = nil
        defer { isLoading = false }

        do {
            party = try await partyService.fetchParty(partyId: partyId)
            analytics.track(event: AnalyticsEventName.homeView, properties: [
                AnalyticsPropertyKey.contextType: "PARTY"
            ])
        } catch {
            errorMessage = "No se pudo cargar la party."
        }
    }

    func signOut() {
        do {
            try sessionManager.signOut()
        } catch {
            errorMessage = "No se pudo salir."
        }
    }
}
