import Foundation

protocol BetaServicing {
    func fetchStatus() async throws -> BetaStatus
    func redeem(code: String) async throws -> BetaStatus
}

struct BetaService: BetaServicing {
    private let apiClient: APIClient

    init(apiClient: APIClient) {
        self.apiClient = apiClient
    }

    func fetchStatus() async throws -> BetaStatus {
        try await apiClient.send(APIRequest(path: "/beta/status", method: .get))
    }

    func redeem(code: String) async throws -> BetaStatus {
        try await apiClient.send(
            APIRequest(
                path: "/beta/redeem",
                method: .post,
                body: .json(["code": code])
            )
        )
    }
}

struct BetaStatus: Decodable {
    let closedBetaEnabled: Bool
    let requireEnrollment: Bool
    let enrolled: Bool

    var canAccessApp: Bool {
        !closedBetaEnabled || !requireEnrollment || enrolled
    }
}
