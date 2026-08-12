import SwiftUI

struct RevealCard: View {
    let item: RevealItem
    @State private var isVisible = false

    var body: some View {
        VStack(alignment: .leading, spacing: AppSpacing.sm) {
            Text(item.type.replacingOccurrences(of: "_", with: " "))
                .font(.caption.weight(.bold))
                .foregroundStyle(AppColors.primary)
                .textCase(.uppercase)

            ForEach(item.displayLines, id: \.self) { line in
                Text(line)
                    .font(AppTypography.body)
                    .foregroundStyle(.white)
            }
        }
        .padding(AppSpacing.md)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(AppColors.surface)
        .clipShape(RoundedRectangle(cornerRadius: AppRadius.card, style: .continuous))
        .scaleEffect(isVisible ? 1 : 0.92)
        .opacity(isVisible ? 1 : 0)
        .onAppear {
            withAnimation(.spring(response: 0.45, dampingFraction: 0.78)) {
                isVisible = true
            }
            Haptics.impact(.light)
        }
    }
}
