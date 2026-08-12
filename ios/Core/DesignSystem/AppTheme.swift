import SwiftUI

enum AppColors {
    static let background = Color(red: 0.07, green: 0.06, blue: 0.11)
    static let surface = Color(red: 0.13, green: 0.11, blue: 0.18)
    static let primary = Color(red: 0.95, green: 0.29, blue: 0.54)
    static let secondaryText = Color.white.opacity(0.72)
}

enum AppSpacing {
    static let xs: CGFloat = 8
    static let sm: CGFloat = 12
    static let md: CGFloat = 16
    static let lg: CGFloat = 24
}

enum AppRadius {
    static let card: CGFloat = 20
    static let button: CGFloat = 14
}

enum AppTypography {
    static let title = Font.system(.largeTitle, design: .rounded).weight(.bold)
    static let subtitle = Font.system(.headline, design: .rounded)
    static let body = Font.system(.body, design: .rounded)
}
