import Foundation

@MainActor
final class BetaViewModel: ObservableObject {
    @Published private(set) var status: BetaStatus?
    @Published private(set) var isLoading = false
    @Published var inviteCode = ""
    @Published var errorMessage: String?

    private let betaService: BetaServicing
    private let analytics: AnalyticsTracking

    init(dependencies: AppDependencies) {
        self.betaService = dependencies.makeBetaService()
        self.analytics = dependencies.analytics
    }

    func loadStatus() async {
        isLoading = true
        errorMessage = nil
        defer { isLoading = false }

        do {
            status = try await betaService.fetchStatus()
        } catch {
            errorMessage = "No se pudo verificar el acceso beta."
        }
    }

    func redeem() async -> Bool {
        let code = inviteCode.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !code.isEmpty else { return false }

        isLoading = true
        errorMessage = nil
        defer { isLoading = false }

        do {
            status = try await betaService.redeem(code: code)
            analytics.track(event: AnalyticsEventName.betaRedeemed, properties: [:])
            Haptics.success()
            return status?.canAccessApp == true
        } catch {
            errorMessage = "Código inválido o agotado."
            return false
        }
    }
}
