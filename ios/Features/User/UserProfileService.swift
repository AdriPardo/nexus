import Foundation

protocol UserProfileServicing {
    func fetchProfile() async throws -> UserProfile
}

struct UserProfileService: UserProfileServicing {
    private let apiClient: APIClient

    init(apiClient: APIClient) {
        self.apiClient = apiClient
    }

    func fetchProfile() async throws -> UserProfile {
        try await apiClient.send(APIRequest(path: "/me", method: .get))
    }
}

struct UserProfile: Decodable {
    let id: UUID
    let displayName: String
    let username: String
}
