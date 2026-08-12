import Foundation

@MainActor
final class AuthenticationViewModel: ObservableObject {
    @Published private(set) var isLoading = false
    @Published var errorMessage: String?
    @Published var partyCode = ""
    @Published var guestDisplayName = ""

    private let authService: AuthenticationServicing
    private let partyService: PartyServicing
    private let sessionManager: SessionManager
    private let analytics: AnalyticsTracking

    init(dependencies: AppDependencies) {
        self.authService = dependencies.makeAuthenticationService()
        self.partyService = PartyService(apiClient: dependencies.publicClient)
        self.sessionManager = dependencies.sessionManager
        self.analytics = dependencies.analytics
    }

    func signInWithApple(identityToken: String) async {
        isLoading = true
        errorMessage = nil
        defer { isLoading = false }

        do {
            let tokens = try await authService.authenticateWithApple(
                identityToken: identityToken,
                deviceId: "ios-device",
                deviceName: "iPhone"
            )
            try sessionManager.storeAuthTokens(
                accessToken: tokens.accessToken,
                refreshToken: tokens.refreshToken
            )
            analytics.track(event: AnalyticsEventName.signIn, properties: [
                AnalyticsPropertyKey.source: "apple"
            ])
            Haptics.success()
        } catch {
            errorMessage = "No se pudo iniciar sesion."
        }
    }

    func joinPartyAsGuest() async {
        let code = partyCode.trimmingCharacters(in: .whitespacesAndNewlines)
        let name = guestDisplayName.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !code.isEmpty, !name.isEmpty else {
            errorMessage = "Introduce código y nombre."
            return
        }

        isLoading = true
        errorMessage = nil
        defer { isLoading = false }

        do {
            let result = try await partyService.joinParty(code: code, displayName: name)
            guard let token = result.guestSessionToken else {
                errorMessage = "Esta party requiere cuenta."
                return
            }
            try sessionManager.storeGuestSession(token: token, partyId: result.party.id)
            analytics.track(event: AnalyticsEventName.signIn, properties: [
                AnalyticsPropertyKey.source: "party_guest"
            ])
            Haptics.success()
        } catch {
            errorMessage = "No se pudo unir a la party."
        }
    }
}
