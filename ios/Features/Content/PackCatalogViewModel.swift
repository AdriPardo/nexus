import Foundation

@MainActor
final class PackCatalogViewModel: ObservableObject {
    @Published private(set) var packs: [PackSummary] = []
    @Published private(set) var isLoading = false
    @Published var errorMessage: String?

    private let service: PackCatalogServicing

    init(service: PackCatalogServicing = PackCatalogService()) {
        self.service = service
    }

    func load() async {
        isLoading = true
        errorMessage = nil
        defer { isLoading = false }

        do {
            packs = try await service.fetchPacks()
        } catch {
            errorMessage = "No se pudieron cargar los packs."
        }
    }
}
