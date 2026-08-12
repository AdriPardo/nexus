import SwiftUI

struct RevealExperienceView: View {
    let result: RevealResult
    let onContinue: () -> Void
    var analytics: AnalyticsTracking = NoopAnalyticsTracker()
    var gameId: UUID?

    @State private var revealedCount = 0
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        ZStack {
            AppColors.background.ignoresSafeArea()

            VStack(alignment: .leading, spacing: AppSpacing.lg) {
                Text("Revelación")
                    .font(AppTypography.title)
                    .foregroundStyle(.white)

                Text("Descubre lo que pasó en esta ronda")
                    .font(AppTypography.body)
                    .foregroundStyle(AppColors.secondaryText)

                ScrollView {
                    VStack(spacing: AppSpacing.md) {
                        ForEach(Array(result.items.prefix(revealedCount).enumerated()), id: \.offset) { index, item in
                            RevealCard(item: item)
                                .transition(.asymmetric(
                                    insertion: .scale.combined(with: .opacity),
                                    removal: .opacity
                                ))
                                .animation(
                                    .spring(response: 0.5, dampingFraction: 0.8).delay(Double(index) * 0.08),
                                    value: revealedCount
                                )
                        }
                    }
                }

                PrimaryButton(title: revealedCount < result.items.count ? "Siguiente" : "Continuar jugando") {
                    if revealedCount < result.items.count {
                        withAnimation {
                            revealedCount += 1
                        }
                        Haptics.impact(.medium)
                    } else {
                        Haptics.success()
                        onContinue()
                        dismiss()
                    }
                }
            }
            .padding(AppSpacing.lg)
        }
        .onAppear {
            if !result.items.isEmpty {
                revealedCount = 1
                Haptics.success()
            }
            if let gameId {
                analytics.track(event: AnalyticsEventName.revealViewed, properties: [
                    AnalyticsPropertyKey.gameId: gameId.uuidString
                ])
            }
        }
    }
}
