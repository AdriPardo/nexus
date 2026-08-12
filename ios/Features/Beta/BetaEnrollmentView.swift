import SwiftUI

struct BetaEnrollmentView: View {
    @ObservedObject var viewModel: BetaViewModel

    var body: some View {
        ZStack {
            AppColors.background.ignoresSafeArea()

            VStack(alignment: .leading, spacing: AppSpacing.lg) {
                Text("Closed Beta")
                    .font(AppTypography.title)
                    .foregroundStyle(.white)

                Text("NEXUS está en beta cerrada. Introduce tu código de invitación para continuar.")
                    .font(AppTypography.body)
                    .foregroundStyle(AppColors.secondaryText)

                TextField("Código de invitación", text: $viewModel.inviteCode)
                    .textFieldStyle(.roundedBorder)
                    .textInputAutocapitalization(.characters)

                PrimaryButton(
                    title: "Activar acceso",
                    isLoading: viewModel.isLoading,
                    isEnabled: !viewModel.inviteCode.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty
                ) {
                    Task { _ = await viewModel.redeem() }
                }

                if let errorMessage = viewModel.errorMessage {
                    Text(errorMessage)
                        .font(AppTypography.body)
                        .foregroundStyle(.red)
                }

                Spacer()
            }
            .padding(AppSpacing.lg)
        }
    }
}

#Preview {
    BetaEnrollmentView(viewModel: BetaViewModel(dependencies: AppDependencies()))
}
