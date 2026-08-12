import SwiftUI

struct PartyLobbyView: View {
    let dependencies: AppDependencies
    let partyId: UUID?
    let showsSignOut: Bool
    @StateObject private var viewModel: PartyLobbyViewModel
    @State private var path = NavigationPath()

    init(dependencies: AppDependencies, partyId: UUID? = nil, showsSignOut: Bool = true) {
        self.dependencies = dependencies
        self.partyId = partyId
        self.showsSignOut = showsSignOut
        _viewModel = StateObject(wrappedValue: PartyLobbyViewModel(dependencies: dependencies, partyId: partyId))
    }

    var body: some View {
        NavigationStack(path: $path) {
            ZStack {
                AppColors.background.ignoresSafeArea()

                ScrollView {
                    VStack(alignment: .leading, spacing: AppSpacing.lg) {
                        if let party = viewModel.party {
                            Text(party.name)
                                .font(AppTypography.title)
                                .foregroundStyle(.white)

                            Text("Código: \(party.code)")
                                .font(AppTypography.body)
                                .foregroundStyle(AppColors.secondaryText)

                            Text(party.inviteLink)
                                .font(.caption)
                                .foregroundStyle(AppColors.secondaryText)
                                .textSelection(.enabled)

                            GameCard(title: "Participantes", subtitle: "\(party.participants.count) en la sala") {
                                ForEach(party.participants) { participant in
                                    HStack {
                                        Text(participant.displayName)
                                            .foregroundStyle(.white)
                                        Spacer()
                                        Text(participant.registered ? "Usuario" : "Invitado")
                                            .font(.caption)
                                            .foregroundStyle(AppColors.secondaryText)
                                    }
                                }
                            }

                            PrimaryButton(title: "Empezar partida") {
                                Haptics.selection()
                                path.append(
                                    AppRoute.packCatalog(
                                        contextType: "PARTY",
                                        contextId: party.id,
                                        participantUserIds: []
                                    )
                                )
                            }
                        } else if viewModel.isLoading {
                            ProgressView().tint(AppColors.primary)
                        }

                        if let errorMessage = viewModel.errorMessage {
                            Text(errorMessage).foregroundStyle(.red)
                        }

                        if showsSignOut {
                            Button("Salir") {
                                viewModel.signOut()
                            }
                            .foregroundStyle(AppColors.secondaryText)
                        }
                    }
                    .padding(AppSpacing.lg)
                }
            }
            .navigationDestination(for: AppRoute.self) { route in
                destination(for: route)
            }
            .task {
                await viewModel.load()
            }
        }
    }

    @ViewBuilder
    private func destination(for route: AppRoute) -> some View {
        switch route {
        case let .packCatalog(contextType, contextId, participantUserIds):
            PackPickerView(
                contextType: contextType,
                contextId: contextId,
                participantUserIds: participantUserIds,
                dependencies: dependencies,
                path: $path
            )
        case let .gamePlay(gameId):
            GamePlayView(
                gameId: gameId,
                dependencies: dependencies,
                path: $path
            )
        case let .partyLobby(partyId):
            PartyLobbyView(dependencies: dependencies, partyId: partyId, showsSignOut: false)
        }
    }
}
