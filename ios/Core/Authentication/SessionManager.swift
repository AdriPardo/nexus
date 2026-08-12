import Foundation

@MainActor
final class SessionManager: ObservableObject {
    enum TokenKey {
        static let access = "access_token"
        static let refresh = "refresh_token"
        static let guest = "guest_session_token"
        static let guestPartyId = "guest_party_id"
    }

    @Published private(set) var isAuthenticated = false

    private let secureStore: SecureStore

    init(secureStore: SecureStore = KeychainStore()) {
        self.secureStore = secureStore
        isAuthenticated = (try? secureStore.read(forKey: TokenKey.access)) != nil
            || (try? secureStore.read(forKey: TokenKey.guest)) != nil
    }

    var isGuestSession: Bool {
        (try? secureStore.read(forKey: TokenKey.guest)).flatMap { $0?.isEmpty == false } ?? false
    }

    var guestPartyId: UUID? {
        guard let value = try? secureStore.read(forKey: TokenKey.guestPartyId), let value, !value.isEmpty else {
            return nil
        }
        return UUID(uuidString: value)
    }

    var bearerToken: String? {
        if let access = try? secureStore.read(forKey: TokenKey.access), let access, !access.isEmpty {
            return access
        }
        if let guest = try? secureStore.read(forKey: TokenKey.guest), let guest, !guest.isEmpty {
            return guest
        }
        return nil
    }

    func storeAuthTokens(accessToken: String, refreshToken: String) throws {
        try secureStore.save(accessToken, forKey: TokenKey.access)
        try secureStore.save(refreshToken, forKey: TokenKey.refresh)
        try secureStore.delete(forKey: TokenKey.guest)
        try secureStore.delete(forKey: TokenKey.guestPartyId)
        isAuthenticated = true
    }

    func storeGuestSession(token: String, partyId: UUID) throws {
        try secureStore.save(token, forKey: TokenKey.guest)
        try secureStore.save(partyId.uuidString, forKey: TokenKey.guestPartyId)
        try secureStore.delete(forKey: TokenKey.access)
        try secureStore.delete(forKey: TokenKey.refresh)
        isAuthenticated = true
    }

    func signOut() throws {
        try secureStore.delete(forKey: TokenKey.access)
        try secureStore.delete(forKey: TokenKey.refresh)
        try secureStore.delete(forKey: TokenKey.guest)
        try secureStore.delete(forKey: TokenKey.guestPartyId)
        isAuthenticated = false
    }
}
