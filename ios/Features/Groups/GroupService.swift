import Foundation

protocol GroupServicing {
    func fetchGroups() async throws -> [GroupSummary]
    func createGroup(name: String) async throws -> GroupSummary
    func createInvite(groupId: UUID) async throws -> InviteLink
    func joinGroup(token: String) async throws -> GroupSummary
}

struct GroupService: GroupServicing {
    private let apiClient: APIClient

    init(apiClient: APIClient) {
        self.apiClient = apiClient
    }

    func fetchGroups() async throws -> [GroupSummary] {
        try await apiClient.send(APIRequest(path: "/groups", method: .get))
    }

    func createGroup(name: String) async throws -> GroupSummary {
        try await apiClient.send(
            APIRequest(
                path: "/groups",
                method: .post,
                body: .json(["name": name])
            )
        )
    }

    func createInvite(groupId: UUID) async throws -> InviteLink {
        try await apiClient.send(
            APIRequest(path: "/groups/\(groupId.uuidString)/invites", method: .post)
        )
    }

    func joinGroup(token: String) async throws -> GroupSummary {
        try await apiClient.send(
            APIRequest(
                path: "/groups/join",
                method: .post,
                body: .json(["token": token])
            )
        )
    }
}

struct GroupSummary: Decodable, Identifiable {
    let id: UUID
    let ownerId: UUID
    let name: String
    let avatarUrl: String?
    let status: String
    let members: [GroupMemberSummary]?

    var participantUserIds: [UUID] {
        members?.map(\.userId) ?? [ownerId]
    }
}

struct GroupMemberSummary: Decodable {
    let userId: UUID
    let role: String
}
