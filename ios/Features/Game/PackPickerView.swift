import SwiftUI

struct PackPickerView: View {
    let contextType: String
    let contextId: UUID
    let participantUserIds: [UUID]
    let dependencies: AppDependencies
    @Binding var path: NavigationPath

    @StateObject private var viewModel: PackPickerViewModel

    init(
        contextType: String,
        contextId: UUID,
        participantUserIds: [UUID],
        dependencies: AppDependencies,
        path: Binding<NavigationPath>
    ) {
        self.contextType = contextType
        self.contextId = contextId
        self.participantUserIds = participantUserIds
        self.dependencies = dependencies
        _path = path
        _viewModel = StateObject(
            wrappedValue: PackPickerViewModel(
                contextType: contextType,
                contextId: contextId,
                participantUserIds: participantUserIds,
                dependencies: dependencies
            )
        )
    }

    var body: some View {
        ZStack {
            AppColors.background.ignoresSafeArea()

            ScrollView {
                VStack(alignment: .leading, spacing: AppSpacing.lg) {
                    Text("Elige un pack")
                        .font(AppTypography.title)
                        .foregroundStyle(.white)

                    Picker("Modo de juego", selection: $viewModel.selectedGameMode) {
                        ForEach(viewModel.gameModes, id: \.0) { mode in
                            Text(mode.1).tag(mode.0)
                        }
                    }
                    .pickerStyle(.segmented)

                    ForEach(viewModel.packs) { pack in
                        Button {
                            Haptics.selection()
                            viewModel.selectedPackId = pack.id
                        } label: {
                            VStack(alignment: .leading, spacing: AppSpacing.xs) {
                                HStack {
                                    Text(pack.name)
                                        .font(AppTypography.subtitle)
                                        .foregroundStyle(.white)
                                    Spacer()
                                    if viewModel.selectedPackId == pack.id {
                                        Image(systemName: "checkmark.circle.fill")
                                            .foregroundStyle(AppColors.primary)
                                    }
                                }
                                Text(pack.description)
                                    .font(AppTypography.body)
                                    .foregroundStyle(AppColors.secondaryText)
                            }
                            .padding(AppSpacing.md)
                            .background(
                                viewModel.selectedPackId == pack.id
                                    ? AppColors.primary.opacity(0.15)
                                    : AppColors.surface
                            )
                            .clipShape(RoundedRectangle(cornerRadius: AppRadius.card, style: .continuous))
                        }
                    }

                    if let errorMessage = viewModel.errorMessage {
                        Text(errorMessage)
                            .foregroundStyle(.red)
                    }

                    PrimaryButton(
                        title: "Empezar",
                        isLoading: viewModel.isLoading,
                        isEnabled: viewModel.selectedPackId != nil
                    ) {
                        Task {
                            if let gameId = await viewModel.startGame() {
                                path.append(AppRoute.gamePlay(gameId: gameId))
                            }
                        }
                    }
                }
                .padding(AppSpacing.lg)
            }
        }
        .navigationTitle("Packs")
        .navigationBarTitleDisplayMode(.inline)
        .task {
            await viewModel.load()
        }
    }
}
