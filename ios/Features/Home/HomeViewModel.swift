import Foundation

@MainActor
final class HomeViewModel: ObservableObject {
    @Published private(set) var profile: UserProfile?
    @Published private(set) var couple: CoupleSummary?
    @Published private(set) var groups: [GroupSummary] = []
    @Published private(set) var isLoading = false
    @Published var errorMessage: String?
    @Published var newGroupName = ""
    @Published var partyName = ""
    @Published var partyCode = ""
    @Published var guestDisplayName = ""
    @Published var coupleInviteToken = ""
    @Published var groupInviteToken = ""
    @Published var lastInviteToken: String?
    @Published var lastInviteURL: String?

    private let userService: UserProfileServicing
    private let coupleService: CoupleServicing
    private let groupService: GroupServicing
    private let partyService: PartyServicing
    private let sessionManager: SessionManager
    private let analytics: AnalyticsTracking

    init(dependencies: AppDependencies) {
        self.userService = dependencies.makeUserProfileService()
        self.coupleService = dependencies.makeCoupleService()
        self.groupService = dependencies.makeGroupService()
        self.partyService = dependencies.makePartyService()
        self.sessionManager = dependencies.sessionManager
        self.analytics = dependencies.analytics
    }

    func load() async {
        isLoading = true
        errorMessage = nil
        defer { isLoading = false }

        do {
            profile = try await userService.fetchProfile()
            couple = try? await coupleService.fetchCurrentCouple()
            groups = try await groupService.fetchGroups()
            analytics.track(event: AnalyticsEventName.homeView, properties: [:])
        } catch {
            errorMessage = "No se pudo cargar tu espacio."
        }
    }

    func createCouple() async {
        do {
            couple = try await coupleService.createCouple()
            Haptics.success()
        } catch {
            errorMessage = "No se pudo crear la pareja."
        }
    }

    func invitePartner() async {
        guard let coupleId = couple?.id else { return }
        do {
            let invite = try await coupleService.createInvite(coupleId: coupleId)
            lastInviteToken = invite.token
            lastInviteURL = invite.joinUrl
            Haptics.success()
        } catch {
            errorMessage = "No se pudo crear la invitación de pareja."
        }
    }

    func joinCouple() async {
        let token = coupleInviteToken.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !token.isEmpty else { return }

        do {
            couple = try await coupleService.joinCouple(token: token)
            coupleInviteToken = ""
            Haptics.success()
        } catch {
            errorMessage = "No se pudo unir a la pareja."
        }
    }

    func createGroup() async {
        let trimmed = newGroupName.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty else { return }

        do {
            let group = try await groupService.createGroup(name: trimmed)
            groups.insert(group, at: 0)
            newGroupName = ""
            Haptics.success()
        } catch {
            errorMessage = "No se pudo crear el grupo."
        }
    }

    func inviteToGroup(_ group: GroupSummary) async {
        do {
            let invite = try await groupService.createInvite(groupId: group.id)
            lastInviteToken = invite.token
            lastInviteURL = invite.joinUrl
            Haptics.success()
        } catch {
            errorMessage = "No se pudo crear la invitación del grupo."
        }
    }

    func joinGroup() async {
        let token = groupInviteToken.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !token.isEmpty else { return }

        do {
            let group = try await groupService.joinGroup(token: token)
            if !groups.contains(where: { $0.id == group.id }) {
                groups.insert(group, at: 0)
            }
            groupInviteToken = ""
            Haptics.success()
        } catch {
            errorMessage = "No se pudo unir al grupo."
        }
    }

    func createParty() async -> UUID? {
        let trimmed = partyName.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty else { return nil }

        do {
            let party = try await partyService.createParty(name: trimmed)
            partyName = ""
            Haptics.success()
            return party.id
        } catch {
            errorMessage = "No se pudo crear la party."
            return nil
        }
    }

    func joinParty() async -> UUID? {
        let code = partyCode.trimmingCharacters(in: .whitespacesAndNewlines)
        let name = guestDisplayName.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !code.isEmpty, !name.isEmpty else { return nil }

        do {
            let result = try await partyService.joinParty(code: code, displayName: name)
            if let token = result.guestSessionToken {
                try sessionManager.storeGuestSession(token: token, partyId: result.party.id)
            }
            partyCode = ""
            guestDisplayName = ""
            Haptics.success()
            return result.party.id
        } catch {
            errorMessage = "No se pudo unir a la party."
            return nil
        }
    }

    func signOut() {
        do {
            try sessionManager.signOut()
            Haptics.selection()
        } catch {
            errorMessage = "No se pudo cerrar sesión."
        }
    }

    var currentUserId: UUID? {
        profile?.id
    }
}
