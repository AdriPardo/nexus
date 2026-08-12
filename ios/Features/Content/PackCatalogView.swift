import SwiftUI

struct PackCatalogView: View {
    @StateObject private var viewModel = PackCatalogViewModel()

    var body: some View {
        List(viewModel.packs) { pack in
            VStack(alignment: .leading, spacing: AppSpacing.xs) {
                HStack {
                    Text(pack.name)
                        .font(AppTypography.subtitle)
                    if pack.premium {
                        Text("PLUS")
                            .font(.caption.weight(.bold))
                            .padding(.horizontal, 8)
                            .padding(.vertical, 4)
                            .background(AppColors.primary)
                            .foregroundStyle(.white)
                            .clipShape(Capsule())
                    }
                }

                Text(pack.description)
                    .font(AppTypography.body)
                    .foregroundStyle(AppColors.secondaryText)

                Text("\(pack.contentRating) · \(pack.contextTypes.joined(separator: ", "))")
                    .font(.caption)
                    .foregroundStyle(AppColors.secondaryText)
            }
            .listRowBackground(AppColors.surface)
        }
        .scrollContentBackground(.hidden)
        .background(AppColors.background)
        .task {
            await viewModel.load()
        }
    }
}

#Preview {
    PackCatalogView()
}
