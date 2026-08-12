import Foundation

protocol CoupleServicing {
    func fetchCurrentCouple() async throws -> CoupleSummary
    func createCouple() async throws -> CoupleSummary
    func createInvite(coupleId: UUID) async throws -> InviteLink
    func joinCouple(token: String) async throws -> CoupleSummary
}

struct CoupleService: CoupleServicing {
    private let apiClient: APIClient

    init(apiClient: APIClient) {
        self.apiClient = apiClient
    }

    func fetchCurrentCouple() async throws -> CoupleSummary {
        try await apiClient.send(APIRequest(path: "/couples/current", method: .get))
    }

    func createCouple() async throws -> CoupleSummary {
        try await apiClient.send(APIRequest(path: "/couples", method: .post))
    }

    func createInvite(coupleId: UUID) async throws -> InviteLink {
        try await apiClient.send(
            APIRequest(path: "/couples/\(coupleId.uuidString)/invite", method: .post)
        )
    }

    func joinCouple(token: String) async throws -> CoupleSummary {
        try await apiClient.send(
            APIRequest(
                path: "/couples/join",
                method: .post,
                body: .json(["token": token])
            )
        )
    }
}

struct CoupleSummary: Decodable {
    let id: UUID
    let status: String
    let participantUserIds: [UUID]
}

struct InviteLink: Decodable {
    let token: String
    let expiresAt: String
    let joinUrl: String
}
