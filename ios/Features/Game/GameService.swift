import Foundation

protocol GameServicing {
    func createGame(request: CreateGameRequest) async throws -> GameSummary
    func startGame(gameId: UUID) async throws -> GameSummary
    func fetchCurrentRound(gameId: UUID) async throws -> CurrentRound
    func submitAnswer(gameId: UUID, responseType: String, responseData: String) async throws
    func revealRound(gameId: UUID) async throws -> RevealResult
}

struct GameService: GameServicing {
    private let apiClient: APIClient

    init(apiClient: APIClient) {
        self.apiClient = apiClient
    }

    func createGame(request: CreateGameRequest) async throws -> GameSummary {
        try await apiClient.send(
            APIRequest(
                path: "/games",
                method: .post,
                body: .json([
                    "contextType": request.contextType,
                    "contextId": request.contextId.uuidString,
                    "gameMode": request.gameMode,
                    "packId": request.packId.uuidString,
                    "participantUserIds": request.participantUserIds.map(\.uuidString)
                ])
            )
        )
    }

    func startGame(gameId: UUID) async throws -> GameSummary {
        try await apiClient.send(
            APIRequest(path: "/games/\(gameId.uuidString)/start", method: .post)
        )
    }

    func fetchCurrentRound(gameId: UUID) async throws -> CurrentRound {
        try await apiClient.send(
            APIRequest(path: "/games/\(gameId.uuidString)/round/current", method: .get)
        )
    }

    func submitAnswer(gameId: UUID, responseType: String, responseData: String) async throws {
        let _: EmptyResponse = try await apiClient.send(
            APIRequest(
                path: "/games/\(gameId.uuidString)/round/current/answers",
                method: .post,
                body: .json([
                    "responseType": responseType,
                    "responseData": responseData
                ])
            )
        )
    }

    func revealRound(gameId: UUID) async throws -> RevealResult {
        try await apiClient.send(
            APIRequest(path: "/games/\(gameId.uuidString)/round/current/reveal", method: .post)
        )
    }
}

struct CreateGameRequest {
    let contextType: String
    let contextId: UUID
    let gameMode: String
    let packId: UUID
    let participantUserIds: [UUID]
}

struct GameSummary: Decodable, Identifiable, Hashable {
    let id: UUID
    let contextType: String
    let contextId: UUID
    let gameMode: String
    let packId: UUID
    let status: String
}

struct CurrentRound: Decodable {
    let roundId: UUID
    let roundNumber: Int
    let status: String
    let promptId: UUID
    let promptText: String
    let promptType: String
    let submittedCount: Int
    let participantCount: Int
    let submissions: [RoundSubmission]
    let reveal: RevealResult?
}

struct RoundSubmission: Decodable, Identifiable {
    var id: UUID { participantId }
    let participantId: UUID
    let displayName: String
    let submitted: Bool
}

struct RevealResult: Decodable {
    let items: [RevealItem]
}

struct RevealItem: Decodable {
    let type: String
    let data: [String: JSONValue]

    var displayLines: [String] {
        data.map { key, value in
            "\(key.replacingOccurrences(of: "_", with: " ").capitalized): \(value.displayString)"
        }.sorted()
    }
}

enum JSONValue: Decodable {
    case string(String)
    case number(Double)
    case bool(Bool)
    case object([String: JSONValue])
    case array([JSONValue])
    case null

    init(from decoder: Decoder) throws {
        let container = try decoder.singleValueContainer()
        if container.decodeNil() {
            self = .null
        } else if let value = try? container.decode(Bool.self) {
            self = .bool(value)
        } else if let value = try? container.decode(Double.self) {
            self = .number(value)
        } else if let value = try? container.decode(String.self) {
            self = .string(value)
        } else if let value = try? container.decode([String: JSONValue].self) {
            self = .object(value)
        } else if let value = try? container.decode([JSONValue].self) {
            self = .array(value)
        } else {
            self = .null
        }
    }

    var displayString: String {
        switch self {
        case let .string(value):
            return value
        case let .number(value):
            if value.rounded() == value {
                return String(Int(value))
            }
            return String(value)
        case let .bool(value):
            return value ? "Sí" : "No"
        case let .object(value):
            return value.map { "\($0.key): \($0.value.displayString)" }.joined(separator: ", ")
        case let .array(value):
            return value.map(\.displayString).joined(separator: ", ")
        case .null:
            return "—"
        }
    }
}

