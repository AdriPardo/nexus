import Foundation

protocol PackCatalogServicing {
    func fetchPacks() async throws -> [PackSummary]
}

struct PackCatalogService: PackCatalogServicing {
    private let apiClient: APIClient

    init(apiClient: APIClient = URLSessionAPIClient()) {
        self.apiClient = apiClient
    }

    func fetchPacks() async throws -> [PackSummary] {
        try await apiClient.send(APIRequest(path: "/packs", method: .get))
    }
}

struct PackSummary: Decodable, Identifiable {
    let id: UUID
    let slug: String
    let name: String
    let description: String
    let contextTypes: [String]
    let contentRating: String
    let premium: Bool
    let status: String
}
