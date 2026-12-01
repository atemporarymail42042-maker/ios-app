import Foundation

enum PhoneCatalog {
    private static func androidUA(ver: String, modelBuild: String, chrome: String) -> String {
        "Mozilla/5.0 (Linux; Android \(ver); \(modelBuild)) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/\(chrome) Mobile Safari/537.36"
    }

    private static func iosUA(osUnderscore: String, safariVer: String) -> String {
        "Mozilla/5.0 (iPhone; CPU iPhone OS \(osUnderscore) like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/\(safariVer) Mobile/15E148 Safari/605.1.15"
    }

    static let profiles: [PhoneVersionProfile] = [
        // iPhone iOS 18 (Best WebKit match on iPhone)
        PhoneVersionProfile(
            id: "ios184_16pm", brand: .apple, osFamily: .ios18, osVersionLabel: "iOS 18.4",
            deviceName: "iPhone 16 Pro Max", modelCode: "iPhone17,2", browserVersion: "Safari 18.4",
            userAgent: iosUA(osUnderscore: "18_4", safariVer: "18.4")
        ),
        PhoneVersionProfile(
            id: "ios183_16p", brand: .apple, osFamily: .ios18, osVersionLabel: "iOS 18.3.2",
            deviceName: "iPhone 16 Pro", modelCode: "iPhone17,1", browserVersion: "Safari 18.3",
            userAgent: iosUA(osUnderscore: "18_3_2", safariVer: "18.3")
        ),
        PhoneVersionProfile(
            id: "ios182_16", brand: .apple, osFamily: .ios18, osVersionLabel: "iOS 18.2",
            deviceName: "iPhone 16", modelCode: "iPhone17,3", browserVersion: "Safari 18.2",
            userAgent: iosUA(osUnderscore: "18_2", safariVer: "18.2")
        ),
        PhoneVersionProfile(
            id: "ios181_15p", brand: .apple, osFamily: .ios18, osVersionLabel: "iOS 18.1",
            deviceName: "iPhone 15 Pro", modelCode: "iPhone16,1", browserVersion: "Safari 18.1",
            userAgent: iosUA(osUnderscore: "18_1", safariVer: "18.1")
        ),
        // iPhone iOS 17
        PhoneVersionProfile(
            id: "ios176_15pm", brand: .apple, osFamily: .ios17, osVersionLabel: "iOS 17.6.1",
            deviceName: "iPhone 15 Pro Max", modelCode: "iPhone16,2", browserVersion: "Safari 17.6",
            userAgent: iosUA(osUnderscore: "17_6_1", safariVer: "17.6")
        ),
        PhoneVersionProfile(
            id: "ios174_14p", brand: .apple, osFamily: .ios17, osVersionLabel: "iOS 17.4",
            deviceName: "iPhone 14 Pro", modelCode: "iPhone15,2", browserVersion: "Safari 17.4",
            userAgent: iosUA(osUnderscore: "17_4", safariVer: "17.4")
        ),
        // iPhone iOS 16
        PhoneVersionProfile(
            id: "ios167_13", brand: .apple, osFamily: .ios16, osVersionLabel: "iOS 16.7",
            deviceName: "iPhone 13 / 14", modelCode: "iPhone14,7", browserVersion: "Safari 16.6",
            userAgent: iosUA(osUnderscore: "16_7", safariVer: "16.6")
        ),
        // Android 16
        PhoneVersionProfile(
            id: "a16_pixel9pxl", brand: .googlePixel, osFamily: .android16, osVersionLabel: "Android 16",
            deviceName: "Google Pixel 9 Pro XL", modelCode: "Pixel 9 Pro XL", browserVersion: "Chrome 136",
            userAgent: androidUA(ver: "16", modelBuild: "Pixel 9 Pro XL Build/BP22.250325.006", chrome: "136.0.7103.60")
        ),
        PhoneVersionProfile(
            id: "a16_s25u", brand: .samsung, osFamily: .android16, osVersionLabel: "Android 16",
            deviceName: "Samsung Galaxy S25 Ultra", modelCode: "SM-S938B", browserVersion: "Chrome 136",
            userAgent: androidUA(ver: "16", modelBuild: "SM-S938B Build/AP3A.250405.002", chrome: "136.0.7103.60")
        ),
        PhoneVersionProfile(
            id: "a16_xiaomi15u", brand: .xiaomi, osFamily: .android16, osVersionLabel: "Android 16",
            deviceName: "Xiaomi 15 Ultra", modelCode: "25010PN30G", browserVersion: "Chrome 135",
            userAgent: androidUA(ver: "16", modelBuild: "25010PN30G Build/BP2A.250305.019", chrome: "135.0.7049.100")
        ),
        PhoneVersionProfile(
            id: "a16_op13", brand: .oneplus, osFamily: .android16, osVersionLabel: "Android 16",
            deviceName: "OnePlus 13", modelCode: "CPH2653", browserVersion: "Chrome 135",
            userAgent: androidUA(ver: "16", modelBuild: "CPH2653 Build/BP2A.250305.019", chrome: "135.0.7049.111")
        ),
        // Android 15
        PhoneVersionProfile(
            id: "a15_s25u", brand: .samsung, osFamily: .android15, osVersionLabel: "Android 15",
            deviceName: "Samsung Galaxy S25 Ultra", modelCode: "SM-S938B", browserVersion: "Chrome 134",
            userAgent: androidUA(ver: "15", modelBuild: "SM-S938B Build/AP3A.240905.015.A2", chrome: "134.0.6998.135")
        ),
        PhoneVersionProfile(
            id: "a15_s24u", brand: .samsung, osFamily: .android15, osVersionLabel: "Android 15",
            deviceName: "Samsung Galaxy S24 Ultra", modelCode: "SM-S928B", browserVersion: "Chrome 134",
            userAgent: androidUA(ver: "15", modelBuild: "SM-S928B Build/AP3A.240905.015", chrome: "134.0.6998.135")
        ),
        PhoneVersionProfile(
            id: "a15_a55", brand: .samsung, osFamily: .android15, osVersionLabel: "Android 15",
            deviceName: "Samsung Galaxy A55 5G", modelCode: "SM-A556B", browserVersion: "Chrome 133",
            userAgent: androidUA(ver: "15", modelBuild: "SM-A556B Build/AP3A.240905.015.A2", chrome: "133.0.6943.121")
        ),
        PhoneVersionProfile(
            id: "a15_pixel9", brand: .googlePixel, osFamily: .android15, osVersionLabel: "Android 15",
            deviceName: "Google Pixel 9", modelCode: "Pixel 9", browserVersion: "Chrome 134",
            userAgent: androidUA(ver: "15", modelBuild: "Pixel 9 Build/AP4A.250205.002", chrome: "134.0.6998.135")
        ),
        PhoneVersionProfile(
            id: "a15_xiaomi15", brand: .xiaomi, osFamily: .android15, osVersionLabel: "Android 15",
            deviceName: "Xiaomi 15", modelCode: "24129PN74G", browserVersion: "Chrome 134",
            userAgent: androidUA(ver: "15", modelBuild: "24129PN74G Build/AP3A.240905.015.A2", chrome: "134.0.6998.135")
        ),
        PhoneVersionProfile(
            id: "a15_rn14pp", brand: .xiaomi, osFamily: .android15, osVersionLabel: "Android 15",
            deviceName: "Redmi Note 14 Pro+", modelCode: "24115RA8EG", browserVersion: "Chrome 133",
            userAgent: androidUA(ver: "15", modelBuild: "24115RA8EG Build/AP3A.240905.015.A2", chrome: "133.0.6943.137")
        ),
        PhoneVersionProfile(
            id: "a15_op12", brand: .oneplus, osFamily: .android15, osVersionLabel: "Android 15",
            deviceName: "OnePlus 12", modelCode: "CPH2581", browserVersion: "Chrome 133",
            userAgent: androidUA(ver: "15", modelBuild: "CPH2581 Build/AP3A.240617.008", chrome: "133.0.6943.137")
        ),
        PhoneVersionProfile(
            id: "a15_findx8p", brand: .oppo, osFamily: .android15, osVersionLabel: "Android 15",
            deviceName: "OPPO Find X8 Pro", modelCode: "CPH2659", browserVersion: "Chrome 134",
            userAgent: androidUA(ver: "15", modelBuild: "CPH2659 Build/AP3A.240617.008", chrome: "134.0.6998.108")
        ),
        PhoneVersionProfile(
            id: "a15_x200p", brand: .vivo, osFamily: .android15, osVersionLabel: "Android 15",
            deviceName: "Vivo X200 Pro", modelCode: "V2413", browserVersion: "Chrome 134",
            userAgent: androidUA(ver: "15", modelBuild: "V2413 Build/AP3A.240905.015.A2", chrome: "134.0.6998.135")
        ),
        PhoneVersionProfile(
            id: "a15_nothing2ap", brand: .motorola, osFamily: .android15, osVersionLabel: "Android 15",
            deviceName: "Nothing Phone (2a) Plus", modelCode: "A142P", browserVersion: "Chrome 134",
            userAgent: androidUA(ver: "15", modelBuild: "A142P Build/AP3A.240905.015.A2", chrome: "134.0.6998.96")
        ),
        // Android 14 & 13
        PhoneVersionProfile(
            id: "a14_s23u", brand: .samsung, osFamily: .android14, osVersionLabel: "Android 14",
            deviceName: "Samsung Galaxy S23 Ultra", modelCode: "SM-S918B", browserVersion: "Chrome 131",
            userAgent: androidUA(ver: "14", modelBuild: "SM-S918B Build/UP1A.231005.007", chrome: "131.0.6778.200")
        ),
        PhoneVersionProfile(
            id: "a14_pixel8", brand: .googlePixel, osFamily: .android14, osVersionLabel: "Android 14",
            deviceName: "Google Pixel 8", modelCode: "Pixel 8", browserVersion: "Chrome 130",
            userAgent: androidUA(ver: "14", modelBuild: "Pixel 8 Build/AP2A.240905.003", chrome: "130.0.6723.102")
        ),
        PhoneVersionProfile(
            id: "a14_edge50u", brand: .motorola, osFamily: .android14, osVersionLabel: "Android 14",
            deviceName: "Motorola Edge 50 Ultra", modelCode: "XT2401-1", browserVersion: "Chrome 129",
            userAgent: androidUA(ver: "14", modelBuild: "XT2401-1 Build/U1UX34.56-77-1", chrome: "129.0.6668.100")
        ),
        PhoneVersionProfile(
            id: "a13_a54", brand: .samsung, osFamily: .android13, osVersionLabel: "Android 13",
            deviceName: "Samsung Galaxy A54 5G", modelCode: "SM-A546B", browserVersion: "Chrome 126",
            userAgent: androidUA(ver: "13", modelBuild: "SM-A546B Build/TP1A.220624.014", chrome: "126.0.6478.188")
        ),
        // Desktop
        PhoneVersionProfile(
            id: "mac15_safari", brand: .desktop, osFamily: .macos, osVersionLabel: "macOS 15",
            deviceName: "MacBook Pro (Safari)", modelCode: "Mac15,6", browserVersion: "Safari 18.3",
            userAgent: "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/18.3 Safari/605.1.15"
        ),
        PhoneVersionProfile(
            id: "win11_chrome", brand: .desktop, osFamily: .windows, osVersionLabel: "Windows 11",
            deviceName: "Windows 11 PC (Chrome)", modelCode: "x64", browserVersion: "Chrome 134",
            userAgent: "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/134.0.0.0 Safari/537.36"
        )
    ]

    static func pickRandomMobile(excludingId: String? = nil, preferModernIOSOrAndroid: Bool = true) -> PhoneVersionProfile {
        let pool = profiles.filter { !$0.osFamily.isDesktop }
        let filtered = excludingId != nil ? pool.filter { $0.id != excludingId } : pool
        return (filtered.isEmpty ? pool : filtered).randomElement() ?? profiles[0]
    }
}
