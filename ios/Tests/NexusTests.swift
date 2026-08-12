import XCTest
@testable import Nexus

final class NexusTests: XCTestCase {
    func testKeychainStoreRoundTrip() throws {
        let store = KeychainStore(service: "com.nexus.app.tests.\(UUID().uuidString)")
        try store.save("token-value", forKey: "access_token")
        XCTAssertEqual(try store.read(forKey: "access_token"), "token-value")
        try store.delete(forKey: "access_token")
        XCTAssertNil(try store.read(forKey: "access_token"))
    }

    func testAPIRequestAddsAuthorizationHeader() throws {
        let baseURL = URL(string: "http://localhost:8080/api/v1")!
        let request = try APIRequest(path: "/me", method: .get, authToken: "abc123")
            .urlRequest(baseURL: baseURL)

        XCTAssertEqual(request.value(forHTTPHeaderField: "Authorization"), "Bearer abc123")
    }

    func testSecureTokenProviderReadsStoredAccessToken() throws {
        let service = "com.nexus.app.tests.\(UUID().uuidString)"
        let store = KeychainStore(service: service)
        try store.save("stored-access", forKey: SessionManager.TokenKey.access)

        let provider = SecureTokenProvider(store: KeychainStore(service: service))
        XCTAssertEqual(provider.currentToken(), "stored-access")

        try store.delete(forKey: SessionManager.TokenKey.access)
    }

    func testBetaStatusCanAccessWhenNotRequired() {
        let status = BetaStatus(closedBetaEnabled: true, requireEnrollment: false, enrolled: false)
        XCTAssertTrue(status.canAccessApp)
    }

    func testSessionManagerGuestPartyId() throws {
        let store = KeychainStore(service: "com.nexus.app.tests.\(UUID().uuidString)")
        let manager = SessionManager(secureStore: store)
        let partyId = UUID()

        try manager.storeGuestSession(token: "guest-token", partyId: partyId)

        XCTAssertTrue(manager.isGuestSession)
        XCTAssertEqual(manager.guestPartyId, partyId)
    }

    func testInviteLinkDecoding() throws {
        let json = """
        {"token":"abc","expiresAt":"2026-08-12T18:00:00Z","joinUrl":"https://nexus.app/join/abc"}
        """.data(using: .utf8)!

        let invite = try JSONDecoder().decode(InviteLink.self, from: json)
        XCTAssertEqual(invite.token, "abc")
        XCTAssertEqual(invite.joinUrl, "https://nexus.app/join/abc")
    }

    func testGroupSummaryParticipantUserIdsFallsBackToOwner() throws {
        let ownerId = UUID()
        let json = """
        {"id":"\(UUID().uuidString)","ownerId":"\(ownerId.uuidString)","name":"Amigos","avatarUrl":null,"status":"ACTIVE"}
        """.data(using: .utf8)!

        let group = try JSONDecoder().decode(GroupSummary.self, from: json)
        XCTAssertEqual(group.participantUserIds, [ownerId])
    }

    func testAppRoutePartyLobbyHashable() {
        let partyId = UUID()
        let route = AppRoute.partyLobby(partyId: partyId)
        XCTAssertEqual(route, .partyLobby(partyId: partyId))
    }
}
