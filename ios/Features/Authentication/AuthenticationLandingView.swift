import AuthenticationServices
import SwiftUI

struct AuthenticationLandingView: View {
    @EnvironmentObject private var dependencies: AppDependencies
    @StateObject private var viewModel: AuthenticationViewModel

    init(dependencies: AppDependencies) {
        _viewModel = StateObject(wrappedValue: AuthenticationViewModel(dependencies: dependencies))
    }

    var body: some View {
        ZStack {
            AppColors.background.ignoresSafeArea()

            ScrollView {
                VStack(alignment: .leading, spacing: AppSpacing.lg) {
                    Text("Know your people better")
                        .font(AppTypography.title)
                        .foregroundStyle(.white)

                    Text("Juegos privados para pareja, grupos y parties. Inicia sesión para empezar.")
                        .font(AppTypography.body)
                        .foregroundStyle(AppColors.secondaryText)

                    SignInWithAppleButton(.signIn) { request in
                        request.requestedScopes = [.email]
                    } onCompletion: { result in
                        Task {
                            await handle(result: result)
                        }
                    }
                    .signInWithAppleButtonStyle(.white)
                    .frame(height: 52)
                    .clipShape(RoundedRectangle(cornerRadius: AppRadius.button, style: .continuous))
                    .disabled(viewModel.isLoading)

                    GameCard(title: "Party como invitado", subtitle: "Entra con código sin crear cuenta") {
                        VStack(spacing: AppSpacing.sm) {
                            TextField("Código", text: $viewModel.partyCode)
                                .textFieldStyle(.roundedBorder)
                                .textInputAutocapitalization(.characters)

                            TextField("Tu nombre", text: $viewModel.guestDisplayName)
                                .textFieldStyle(.roundedBorder)

                            PrimaryButton(title: "Unirme a la party", isLoading: viewModel.isLoading) {
                                Task { await viewModel.joinPartyAsGuest() }
                            }
                        }
                    }

                    if viewModel.isLoading {
                        ProgressView()
                            .tint(AppColors.primary)
                    }

                    if let errorMessage = viewModel.errorMessage {
                        Text(errorMessage)
                            .font(AppTypography.body)
                            .foregroundStyle(.red)
                    }
                }
                .padding(AppSpacing.lg)
            }
        }
    }

    private func handle(result: Result<ASAuthorization, Error>) async {
        guard case let .success(authorization) = result,
              let credential = authorization.credential as? ASAuthorizationAppleIDCredential,
              let tokenData = credential.identityToken,
              let identityToken = String(data: tokenData, encoding: .utf8) else {
            await MainActor.run {
                viewModel.errorMessage = "No se pudo obtener el token de Apple."
            }
            return
        }

        await viewModel.signInWithApple(identityToken: identityToken)
    }
}

#Preview {
    AuthenticationLandingView(dependencies: AppDependencies())
        .environmentObject(AppDependencies())
}
