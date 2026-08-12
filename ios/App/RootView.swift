import SwiftUI

struct RootView: View {
    @EnvironmentObject private var dependencies: AppDependencies

    var body: some View {
        Group {
            if dependencies.sessionManager.isAuthenticated {
                AuthenticatedRootView(dependencies: dependencies)
            } else {
                NavigationStack {
                    AuthenticationLandingView(dependencies: dependencies)
                }
            }
        }
        .tint(AppColors.primary)
        .animation(.easeInOut(duration: 0.25), value: dependencies.sessionManager.isAuthenticated)
    }
}

private struct AuthenticatedRootView: View {
    let dependencies: AppDependencies
    @StateObject private var betaViewModel: BetaViewModel

    init(dependencies: AppDependencies) {
        self.dependencies = dependencies
        _betaViewModel = StateObject(wrappedValue: BetaViewModel(dependencies: dependencies))
    }

    var body: some View {
        Group {
            if dependencies.sessionManager.isGuestSession {
                PartyLobbyView(dependencies: dependencies, partyId: dependencies.sessionManager.guestPartyId)
            } else if betaViewModel.status == nil && betaViewModel.isLoading {
                ZStack {
                    AppColors.background.ignoresSafeArea()
                    ProgressView()
                        .tint(AppColors.primary)
                }
            } else if betaViewModel.status?.canAccessApp == true {
                HomeView(dependencies: dependencies)
            } else {
                BetaEnrollmentView(viewModel: betaViewModel)
            }
        }
        .task {
            if !dependencies.sessionManager.isGuestSession {
                await betaViewModel.loadStatus()
            }
        }
    }
}

#Preview {
    RootView()
        .environmentObject(AppDependencies())
}
