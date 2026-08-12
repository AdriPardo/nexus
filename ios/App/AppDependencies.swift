import Foundation

@MainActor
final class AppDependencies: ObservableObject {
    static let defaultBaseURL = URL(string: "http://localhost:8080/api/v1")!

    let sessionManager: SessionManager
    let analytics: AnalyticsTracking
    private let baseURL: URL
    private let tokenProvider: SecureTokenProvider

    init(
        sessionManager: SessionManager = SessionManager(),
        baseURL: URL = AppDependencies.defaultBaseURL,
        tokenProvider: SecureTokenProvider = SecureTokenProvider(),
        analytics: AnalyticsTracking? = nil
    ) {
        self.sessionManager = sessionManager
        self.baseURL = baseURL
        self.tokenProvider = tokenProvider

        let client = AuthenticatedAPIClient(baseURL: baseURL) { tokenProvider.currentToken() }
        self.analytics = analytics ?? BackendAnalyticsTracker(
            analyticsService: AnalyticsService(apiClient: client)
        )
    }

    var authenticatedClient: APIClient {
        AuthenticatedAPIClient(baseURL: baseURL) { [tokenProvider] in
            tokenProvider.currentToken()
        }
    }

    var publicClient: APIClient {
        URLSessionAPIClient(baseURL: baseURL)
    }

    func makeAuthenticationService() -> AuthenticationServicing {
        AuthenticationService(apiClient: publicClient)
    }

    func makeUserProfileService() -> UserProfileServicing {
        UserProfileService(apiClient: authenticatedClient)
    }

    func makeCoupleService() -> CoupleServicing {
        CoupleService(apiClient: authenticatedClient)
    }

    func makeGroupService() -> GroupServicing {
        GroupService(apiClient: authenticatedClient)
    }

    func makePartyService() -> PartyServicing {
        PartyService(apiClient: authenticatedClient)
    }

    func makePackCatalogService() -> PackCatalogServicing {
        PackCatalogService(apiClient: authenticatedClient)
    }

    func makeGameService() -> GameServicing {
        GameService(apiClient: authenticatedClient)
    }

    func makeBetaService() -> BetaServicing {
        BetaService(apiClient: authenticatedClient)
    }

    func makeAnalyticsService() -> AnalyticsServicing {
        AnalyticsService(apiClient: authenticatedClient)
    }
}
