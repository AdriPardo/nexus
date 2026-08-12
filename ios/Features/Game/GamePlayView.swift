import SwiftUI

struct GamePlayView: View {
    let gameId: UUID
    let dependencies: AppDependencies
    @Binding var path: NavigationPath

    @StateObject private var viewModel: GamePlayViewModel
    @State private var activeReveal: RevealPresentation?

    init(gameId: UUID, dependencies: AppDependencies, path: Binding<NavigationPath>) {
        self.gameId = gameId
        self.dependencies = dependencies
        _path = path
        _viewModel = StateObject(wrappedValue: GamePlayViewModel(gameId: gameId, dependencies: dependencies))
    }

    var body: some View {
        ZStack {
            AppColors.background.ignoresSafeArea()

            ScrollView {
                VStack(alignment: .leading, spacing: AppSpacing.lg) {
                    if let round = viewModel.round {
                        roundHeader(round)

                        GameCard(title: "Pregunta", subtitle: round.promptType) {
                            Text(round.promptText)
                                .font(AppTypography.subtitle)
                                .foregroundStyle(.white)
                        }

                        submissionsSection(round)

                        if viewModel.canSubmitAnswer {
                            answerSection
                        }

                        if viewModel.canReveal {
                            PrimaryButton(title: "Revelar", isLoading: viewModel.isLoading) {
                                Task {
                                    if let result = await viewModel.reveal() {
                                        activeReveal = RevealPresentation(result: result)
                                    }
                                }
                            }
                        }

                        if let reveal = round.reveal {
                            revealPreview(reveal)
                        }
                    } else if viewModel.isLoading {
                        ProgressView()
                            .tint(AppColors.primary)
                    }

                    if let errorMessage = viewModel.errorMessage {
                        Text(errorMessage)
                            .foregroundStyle(.red)
                    }
                }
                .padding(AppSpacing.lg)
            }
        }
        .navigationTitle("Ronda")
        .navigationBarTitleDisplayMode(.inline)
        .task {
            await viewModel.refresh()
        }
        .refreshable {
            await viewModel.refresh()
        }
        .fullScreenCover(item: $activeReveal) { presentation in
            RevealExperienceView(
                result: presentation.result,
                onContinue: {
                    activeReveal = nil
                    Task { await viewModel.refresh() }
                },
                analytics: dependencies.analytics,
                gameId: gameId
            )
        }
    }

    private func roundHeader(_ round: CurrentRound) -> some View {
        HStack {
            Text("Ronda \(round.roundNumber)")
                .font(AppTypography.title)
                .foregroundStyle(.white)
            Spacer()
            Text(round.status.replacingOccurrences(of: "_", with: " "))
                .font(.caption.weight(.bold))
                .padding(.horizontal, 10)
                .padding(.vertical, 6)
                .background(AppColors.surface)
                .foregroundStyle(AppColors.primary)
                .clipShape(Capsule())
        }
    }

    private func submissionsSection(_ round: CurrentRound) -> some View {
        GameCard(
            title: "Participantes",
            subtitle: "\(round.submittedCount)/\(round.participantCount) respondieron"
        ) {
            ForEach(round.submissions) { submission in
                HStack {
                    Text(submission.displayName)
                        .foregroundStyle(.white)
                    Spacer()
                    Image(systemName: submission.submitted ? "checkmark.circle.fill" : "circle")
                        .foregroundStyle(submission.submitted ? AppColors.primary : AppColors.secondaryText)
                }
            }
        }
    }

    private var answerSection: some View {
        GameCard(title: "Tu respuesta") {
            TextField("Escribe aquí...", text: $viewModel.answerText, axis: .vertical)
                .lineLimit(3...6)
                .textFieldStyle(.roundedBorder)

            PrimaryButton(
                title: "Enviar",
                isLoading: viewModel.isLoading,
                isEnabled: !viewModel.answerText.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty
            ) {
                Task { _ = await viewModel.submitAnswer() }
            }
        }
    }

    private func revealPreview(_ reveal: RevealResult) -> some View {
        GameCard(title: "Vista previa") {
            ForEach(Array(reveal.items.enumerated()), id: \.offset) { _, item in
                RevealCard(item: item)
            }
        }
    }
}
