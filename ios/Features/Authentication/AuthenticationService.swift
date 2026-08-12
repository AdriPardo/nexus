import Foundation

protocol AuthenticationServicing {
    func authenticateWithApple(identityToken: String, deviceId: String, deviceName: String) async throws -> AuthTokens
}

struct AuthenticationService: AuthenticationServicing {
    private let apiClient: APIClient

    init(apiClient: APIClient = URLSessionAPIClient()) {
        self.apiClient = apiClient
    }

    func authenticateWithApple(identityToken: String, deviceId: String, deviceName: String) async throws -> AuthTokens {
        try await apiClient.send(
            APIRequest(
                path: "/auth/apple",
                method: .post,
                body: .json([
                    "identityToken": identityToken,
                    "deviceId": deviceId,
                    "deviceName": deviceName
                ])
            )
        )
    }
}

struct AuthTokens: Decodable {
    let userId: UUID
    let sessionId: UUID
    let accessToken: String
    let refreshToken: String
}
