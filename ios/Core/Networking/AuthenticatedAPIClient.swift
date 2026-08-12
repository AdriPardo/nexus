import Foundation

struct AuthenticatedAPIClient: APIClient {
    private let baseClient: URLSessionAPIClient
    private let tokenProvider: @Sendable () -> String?

    init(
        session: URLSession = .shared,
        baseURL: URL = URL(string: "http://localhost:8080/api/v1")!,
        tokenProvider: @escaping @Sendable () -> String?
    ) {
        self.baseClient = URLSessionAPIClient(session: session, baseURL: baseURL)
        self.tokenProvider = tokenProvider
    }

    func send<T: Decodable>(_ request: APIRequest) async throws -> T {
        var authenticatedRequest = request
        if let token = tokenProvider() {
            authenticatedRequest.authToken = token
        }
        return try await baseClient.send(authenticatedRequest)
    }
}
