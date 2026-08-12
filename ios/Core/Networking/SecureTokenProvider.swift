import Foundation

struct SecureTokenProvider: Sendable {
    private let store: KeychainStore

    init(store: KeychainStore = KeychainStore()) {
        self.store = store
    }

    func currentToken() -> String? {
        if let access = try? store.read(forKey: SessionManager.TokenKey.access), let access, !access.isEmpty {
            return access
        }
        if let guest = try? store.read(forKey: SessionManager.TokenKey.guest), let guest, !guest.isEmpty {
            return guest
        }
        return nil
    }
}
