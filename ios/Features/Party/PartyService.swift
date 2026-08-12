import Foundation

protocol PartyServicing {
    func createParty(name: String) async throws -> PartySummary
    func joinParty(code: String, displayName: String) async throws -> JoinPartyResult
    func fetchParty(partyId: UUID) async throws -> PartyDetail
}

struct PartyService: PartyServicing {
    private let apiClient: APIClient

    init(apiClient: APIClient) {
        self.apiClient = apiClient
    }

    func createParty(name: String) async throws -> PartySummary {
        try await apiClient.send(
            APIRequest(
                path: "/parties",
                method: .post,
                body: .json(["name": name])
            )
        )
    }

    func joinParty(code: String, displayName: String) async throws -> JoinPartyResult {
        try await apiClient.send(
            APIRequest(
                path: "/parties/join",
                method: .post,
                body: .json([
                    "code": code,
                    "displayName": displayName
                ])
            )
        )
    }

    func fetchParty(partyId: UUID) async throws -> PartyDetail {
        try await apiClient.send(APIRequest(path: "/parties/\(partyId.uuidString)", method: .get))
    }
}

struct PartySummary: Decodable, Identifiable {
    let id: UUID
    let hostUserId: UUID
    let name: String
    let code: String
    let status: String
    let inviteLink: String
}

struct PartyDetail: Decodable, Identifiable {
    let id: UUID
    let hostUserId: UUID
    let name: String
    let code: String
    let status: String
    let inviteLink: String
    let participants: [PartyParticipantSummary]
}

struct PartyParticipantSummary: Decodable, Identifiable {
    let id: UUID
    let displayName: String
    let registered: Bool
}

struct JoinPartyResult: Decodable {
    let party: PartySummary
    let guestSessionToken: String?
}
