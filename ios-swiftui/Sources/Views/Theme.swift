import SwiftUI

enum BlastPalette {
    static let emerald = Color(hex: 0x06976E)
    static let emeraldBright = Color(hex: 0x10B981)
    static let emeraldContainerDark = Color(hex: 0x0A382B)
    static let emeraldContainerLight = Color(hex: 0xD3F5E8)

    static let darkBg = Color(hex: 0x0B0F11)
    static let darkSurface = Color(hex: 0x12181B)
    static let darkSurfaceVariant = Color(hex: 0x1A2226)
    static let darkOutline = Color(hex: 0x2D3A40)
    static let darkText = Color(hex: 0xECF3F0)
    static let darkMuted = Color(hex: 0x9FB0AA)

    static let lightBg = Color(hex: 0xF4F8F6)
    static let lightSurface = Color(hex: 0xFFFFFF)
    static let lightSurfaceVariant = Color(hex: 0xE7F0EC)
    static let lightOutline = Color(hex: 0xC2D4CC)
    static let lightText = Color(hex: 0x0E1714)
    static let lightMuted = Color(hex: 0x4F635C)

    static let errorRed = Color(hex: 0xE5484D)
    static let warningAmber = Color(hex: 0xF5A623)
}

extension Color {
    init(hex: UInt, alpha: Double = 1.0) {
        self.init(
            .sRGB,
            red: Double((hex >> 16) & 0xFF) / 255.0,
            green: Double((hex >> 8) & 0xFF) / 255.0,
            blue: Double(hex & 0xFF) / 255.0,
            opacity: alpha
        )
    }
}
