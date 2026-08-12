import Foundation

protocol APIClient {
    func send<T: Decodable>(_ request: APIRequest) async throws -> T
}

struct URLSessionAPIClient: APIClient {
    private let session: URLSession
    private let baseURL: URL

    init(
        session: URLSession = .shared,
        baseURL: URL = URL(string: "http://localhost:8080/api/v1")!
    ) {
        self.session = session
        self.baseURL = baseURL
    }

    func send<T: Decodable>(_ request: APIRequest) async throws -> T {
        let urlRequest = try request.urlRequest(baseURL: baseURL)
        let (data, response) = try await session.data(for: urlRequest)

        guard let httpResponse = response as? HTTPURLResponse else {
            throw APIClientError.invalidResponse
        }

        guard (200...299).contains(httpResponse.statusCode) else {
            throw APIClientError.httpError(httpResponse.statusCode)
        }

        if data.isEmpty {
            if T.self == EmptyResponse.self {
                return EmptyResponse() as! T
            }
        }

        return try JSONDecoder().decode(T.self, from: data)
    }
}

struct EmptyResponse: Decodable, Sendable {}

enum APIClientError: Error {
    case invalidResponse
    case httpError(Int)
}
