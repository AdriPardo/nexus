import Foundation

enum AppRoute: Hashable {
    case packCatalog(contextType: String, contextId: UUID, participantUserIds: [UUID])
    case gamePlay(gameId: UUID)
    case partyLobby(partyId: UUID)
}
