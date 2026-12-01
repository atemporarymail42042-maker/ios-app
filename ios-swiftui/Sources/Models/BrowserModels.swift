import Foundation

enum PhoneOsFamily: String, CaseIterable, Identifiable, Codable {
    case all = "All Versions"
    case ios18 = "iOS 18"
    case ios17 = "iOS 17"
    case ios16 = "iOS 16"
    case android16 = "Android 16"
    case android15 = "Android 15"
    case android14 = "Android 14"
    case android13 = "Android 13"
    case windows = "Windows"
    case macos = "macOS"

    var id: String { rawValue }
    var isDesktop: Bool { self == .windows || self == .macos }
    var isIOS: Bool { self == .ios18 || self == .ios17 || self == .ios16 }
}

enum PhoneBrand: String, CaseIterable, Identifiable, Codable {
    case all = "All Brands"
    case apple = "Apple iPhone"
    case samsung = "Samsung"
    case googlePixel = "Google Pixel"
    case xiaomi = "Xiaomi / Redmi"
    case oneplus = "OnePlus"
    case oppo = "OPPO / Realme"
    case vivo = "Vivo / iQOO"
    case motorola = "Motorola / Nothing"
    case desktop = "Windows / Mac"

    var id: String { rawValue }
}

struct PhoneVersionProfile: Identifiable, Hashable, Codable {
    let id: String
    let brand: PhoneBrand
    let osFamily: PhoneOsFamily
    let osVersionLabel: String
    let deviceName: String
    let modelCode: String
    let browserVersion: String
    let userAgent: String
}

struct TabSession: Identifiable, Codable, Equatable {
    let id: UUID
    var url: String
    var title: String
    var loadRequestId: UUID = UUID()
    var progress: Double = 0
    var isLoading: Bool = false
    var canGoBack: Bool = false
    var canGoForward: Bool = false

    init(id: UUID = UUID(), url: String = "", title: String = "Home", loadRequestId: UUID = UUID()) {
        self.id = id
        self.url = url
        self.title = title
        self.loadRequestId = loadRequestId
    }
}

struct BrowserSession: Identifiable, Codable, Equatable {
    let id: UUID
    var dataStoreId: UUID
    var name: String
    var tabs: [TabSession]
    var activeTabIndex: Int
    var customUserAgent: String
    var selectedProfileLabel: String
    var identitySeed: UInt64

    var activeTab: TabSession? {
        guard tabs.indices.contains(activeTabIndex) else { return tabs.first }
        return tabs[activeTabIndex]
    }
}

struct PinnedLink: Identifiable, Codable, Equatable {
    let id: UUID
    var title: String
    var url: String

    init(id: UUID = UUID(), title: String, url: String) {
        self.id = id
        self.title = title
        self.url = url
    }
}

struct AppSettings: Codable, Equatable {
    var privacyShieldEnabled: Bool = true
    var cookieKey: String = "sessionid"
    var darkMode: Bool = true
}

enum UrlHelper {
    static func normalize(_ raw: String) -> String {
        let trimmed = raw.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty else { return "" }
        if trimmed.contains("://") {
            return trimmed
        }
        if trimmed.contains(".") && !trimmed.contains(" ") {
            return "https://\(trimmed)"
        }
        let encoded = trimmed.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? trimmed
        return "https://www.google.com/search?q=\(encoded)"
    }

    static func isSecure(_ url: String) -> Bool {
        url.lowercased().hasPrefix("https://")
    }

    static func displayTitle(for url: String) -> String {
        guard let host = URL(string: url)?.host, !host.isEmpty else {
            return url.isEmpty ? "Home" : url
        }
        return host.replacingOccurrences(of: "www.", with: "")
    }
}
