import SwiftUI

struct HomeView: View {
    @EnvironmentObject private var dependencies: AppDependencies
    @StateObject private var viewModel: HomeViewModel
    @State private var path = NavigationPath()

    init(dependencies: AppDependencies) {
        _viewModel = StateObject(wrappedValue: HomeViewModel(dependencies: dependencies))
    }

    var body: some View {
        NavigationStack(path: $path) {
            ZStack {
                AppColors.background.ignoresSafeArea()

                ScrollView {
                    VStack(alignment: .leading, spacing: AppSpacing.lg) {
                        header

                        coupleSection
                        groupsSection
                        partySection
                        inviteBanner

                        if let errorMessage = viewModel.errorMessage {
                            Text(errorMessage)
                                .font(AppTypography.body)
                                .foregroundStyle(.red)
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

    private var header: some View {
        HStack {
            VStack(alignment: .leading, spacing: AppSpacing.xs) {
                Text("NEXUS")
                    .font(AppTypography.title)
                    .foregroundStyle(.white)

                if let profile = viewModel.profile {
                    Text("Hola, \(profile.displayName)")
                        .font(AppTypography.body)
                        .foregroundStyle(AppColors.secondaryText)
                }
            }

            Spacer()

            Button("Salir") {
                viewModel.signOut()
            }
            .font(AppTypography.body)
            .foregroundStyle(AppColors.secondaryText)
        }
    }

    private var coupleSection: some View {
        GameCard(title: "Couple", subtitle: "Juega en privado con tu pareja") {
            if let couple = viewModel.couple, let userId = viewModel.currentUserId {
                PrimaryButton(title: "Empezar partida") {
                    Haptics.selection()
                    path.append(
                        AppRoute.packCatalog(
                            contextType: "COUPLE",
                            contextId: couple.id,
                            participantUserIds: couple.participantUserIds.isEmpty ? [userId] : couple.participantUserIds
                        )
                    )
                }

                PrimaryButton(title: "Invitar pareja") {
                    Task { await viewModel.invitePartner() }
                }
            } else {
                PrimaryButton(title: "Crear pareja", isLoading: viewModel.isLoading) {
                    Task { await viewModel.createCouple() }
                }

                HStack {
                    TextField("Token de invitación", text: $viewModel.coupleInviteToken)
                        .textFieldStyle(.roundedBorder)

                    PrimaryButton(title: "Unirme") {
                        Task { await viewModel.joinCouple() }
                    }
                    .frame(width: 100)
                }
            }
        }
    }

    private var groupsSection: some View {
        GameCard(title: "Groups", subtitle: "Retos con tu círculo cercano") {
            VStack(alignment: .leading, spacing: AppSpacing.sm) {
                ForEach(viewModel.groups) { group in
                    HStack {
                        Button {
                            Haptics.selection()
                            path.append(
                                AppRoute.packCatalog(
                                    contextType: "GROUP",
                                    contextId: group.id,
                                    participantUserIds: group.participantUserIds
                                )
                            )
                        } label: {
                            HStack {
                                Text(group.name)
                                    .font(AppTypography.subtitle)
                                    .foregroundStyle(.white)
                                Spacer()
                                Image(systemName: "chevron.right")
                                    .foregroundStyle(AppColors.secondaryText)
                            }
                            .padding(.vertical, AppSpacing.xs)
                        }

                        Button("Invitar") {
                            Task { await viewModel.inviteToGroup(group) }
                        }
                        .font(.caption)
                        .foregroundStyle(AppColors.primary)
                    }
                }

                HStack {
                    TextField("Nombre del grupo", text: $viewModel.newGroupName)
                        .textFieldStyle(.roundedBorder)

                    PrimaryButton(title: "Crear") {
                        Task { await viewModel.createGroup() }
                    }
                    .frame(width: 100)
                }

                HStack {
                    TextField("Token de grupo", text: $viewModel.groupInviteToken)
                        .textFieldStyle(.roundedBorder)

                    PrimaryButton(title: "Unirme") {
                        Task { await viewModel.joinGroup() }
                    }
                    .frame(width: 100)
                }
            }
        }
    }

    private var partySection: some View {
        GameCard(title: "Party", subtitle: "Crea una sala o únete con código") {
            VStack(spacing: AppSpacing.sm) {
                TextField("Nombre de la party", text: $viewModel.partyName)
                    .textFieldStyle(.roundedBorder)

                PrimaryButton(title: "Crear party") {
                    Task {
                        if let partyId = await viewModel.createParty() {
                            path.append(AppRoute.partyLobby(partyId: partyId))
                        }
                    }
                }

                Divider().overlay(AppColors.secondaryText.opacity(0.3))

                TextField("Código", text: $viewModel.partyCode)
                    .textFieldStyle(.roundedBorder)
                    .textInputAutocapitalization(.characters)

                TextField("Tu nombre", text: $viewModel.guestDisplayName)
                    .textFieldStyle(.roundedBorder)

                PrimaryButton(title: "Unirme") {
                    Task {
                        if let partyId = await viewModel.joinParty() {
                            if !dependencies.sessionManager.isGuestSession {
                                path.append(AppRoute.partyLobby(partyId: partyId))
                            }
                        }
                    }
                }
            }
        }
    }

    @ViewBuilder
    private var inviteBanner: some View {
        if let token = viewModel.lastInviteToken {
            GameCard(title: "Invitación lista", subtitle: "Comparte este token") {
                VStack(alignment: .leading, spacing: AppSpacing.xs) {
                    Text(token)
                        .font(AppTypography.body)
                        .foregroundStyle(.white)
                        .textSelection(.enabled)

                    if let url = viewModel.lastInviteURL {
                        Text(url)
                            .font(.caption)
                            .foregroundStyle(AppColors.secondaryText)
                            .textSelection(.enabled)
                    }
                }
            }
        }
    }
}

#Preview {
    HomeView(dependencies: AppDependencies())
        .environmentObject(AppDependencies())
}
