import Foundation
import SwiftUI
import UIKit

@MainActor
final class BrowserViewModel: ObservableObject {
    @Published var browsers: [BrowserSession] = []
    @Published var activeBrowserId: UUID = UUID()
    @Published var pinnedLinksByBrowser: [UUID: [PinnedLink]] = [:]
    @Published var settings: AppSettings = AppSettings()
    @Published var toastMessage: String?
    @Published var toastIsError: Bool = false
    @Published var clearInProgress: Bool = false
    @Published var exportFileURL: URL?

    let webViewManager = WebViewManager()

    private let browsersKey = "smart_ios_browsers_v1"
    private let activeBrowserKey = "smart_ios_active_browser_v1"
    private let pinnedLinksKey = "smart_ios_pinned_links_v1"
    private let settingsKey = "smart_ios_settings_v1"

    init() {
        loadState()
    }

    var activeBrowser: BrowserSession? {
        browsers.first(where: { $0.id == activeBrowserId }) ?? browsers.first
    }

    var activeTab: TabSession? {
        activeBrowser?.activeTab
    }

    var currentPinnedLinks: [PinnedLink] {
        guard let id = activeBrowser?.id else { return Self.defaultPinnedLinks() }
        return pinnedLinksByBrowser[id] ?? Self.defaultPinnedLinks()
    }

    static func defaultPinnedLinks() -> [PinnedLink] {
        [
            PinnedLink(title: "Instagram", url: "https://www.instagram.com/accounts/emailsignup/"),
            PinnedLink(title: "Telegram Web", url: "https://web.telegram.org/k/"),
            PinnedLink(title: "Outlook", url: "https://outlook.live.com/"),
            PinnedLink(title: "Gmail", url: "https://mail.google.com/"),
            PinnedLink(title: "YouTube", url: "https://m.youtube.com/"),
            PinnedLink(title: "Google", url: "https://www.google.com/")
        ]
    }

    private func loadState() {
        let ud = UserDefaults.standard
        if let data = ud.data(forKey: settingsKey),
           let decoded = try? JSONDecoder().decode(AppSettings.self, from: data) {
            settings = decoded
        }

        if let data = ud.data(forKey: pinnedLinksKey),
           let decoded = try? JSONDecoder().decode([UUID: [PinnedLink]].self, from: data) {
            pinnedLinksByBrowser = decoded
        }

        if let data = ud.data(forKey: browsersKey),
           let decoded = try? JSONDecoder().decode([BrowserSession].self, from: data),
           !decoded.isEmpty {
            browsers = decoded
            if let idStr = ud.string(forKey: activeBrowserKey),
               let uuid = UUID(uuidString: idStr),
               decoded.contains(where: { $0.id == uuid }) {
                activeBrowserId = uuid
            } else {
                activeBrowserId = decoded[0].id
            }
        } else {
            let profile = PhoneCatalog.pickRandomMobile()
            let first = BrowserSession(
                id: UUID(),
                dataStoreId: UUID(),
                name: "Browser 1",
                tabs: [TabSession()],
                activeTabIndex: 0,
                customUserAgent: profile.userAgent,
                selectedProfileLabel: "\(profile.osVersionLabel) • \(profile.deviceName)",
                identitySeed: UInt64.random(in: 100_000...999_999_999)
            )
            browsers = [first]
            activeBrowserId = first.id
            pinnedLinksByBrowser[first.id] = Self.defaultPinnedLinks()
            saveState()
        }
    }

    private func saveState() {
        let ud = UserDefaults.standard
        if let data = try? JSONEncoder().encode(browsers) {
            ud.set(data, forKey: browsersKey)
        }
        ud.set(activeBrowserId.uuidString, forKey: activeBrowserKey)
        if let data = try? JSONEncoder().encode(pinnedLinksByBrowser) {
            ud.set(data, forKey: pinnedLinksKey)
        }
        if let data = try? JSONEncoder().encode(settings) {
            ud.set(data, forKey: settingsKey)
        }
    }

    func showToast(_ msg: String, isError: Bool = false) {
        toastMessage = msg
        toastIsError = isError
        Task {
            try? await Task.sleep(nanoseconds: 2_600_000_000)
            if toastMessage == msg {
                toastMessage = nil
            }
        }
    }

    func selectBrowser(_ id: UUID) {
        guard browsers.contains(where: { $0.id == id }) else { return }
        activeBrowserId = id
        saveState()
    }

    func addBrowser(customName: String) {
        let profile = PhoneCatalog.pickRandomMobile()
        let nextNumber = browsers.count + 1
        let cleanName = customName.trimmingCharacters(in: .whitespacesAndNewlines)
        let session = BrowserSession(
            id: UUID(),
            dataStoreId: UUID(),
            name: cleanName.isEmpty ? "Browser \(nextNumber)" : cleanName,
            tabs: [TabSession()],
            activeTabIndex: 0,
            customUserAgent: profile.userAgent,
            selectedProfileLabel: "\(profile.osVersionLabel) • \(profile.deviceName)",
            identitySeed: UInt64.random(in: 100_000...999_999_999)
        )
        browsers.append(session)
        pinnedLinksByBrowser[session.id] = Self.defaultPinnedLinks()
        activeBrowserId = session.id
        saveState()
        showToast("Created \(session.name)")
    }

    func closeBrowser(_ id: UUID) {
        guard browsers.count > 1, let idx = browsers.firstIndex(where: { $0.id == id }) else {
            showToast("At least one browser is required")
            return
        }
        let removed = browsers.remove(at: idx)
        pinnedLinksByBrowser.removeValue(forKey: id)
        if activeBrowserId == id {
            activeBrowserId = browsers[max(0, idx - 1)].id
        }
        saveState()
        Task {
            await webViewManager.removeBrowser(removed.id, dataStoreId: removed.dataStoreId)
        }
    }

    func addTab(urlString: String = "") {
        guard let bIdx = browsers.firstIndex(where: { $0.id == activeBrowserId }) else { return }
        let normalized = UrlHelper.normalize(urlString)
        let newTab = TabSession(
            url: normalized,
            title: normalized.isEmpty ? "Home" : UrlHelper.displayTitle(for: normalized)
        )
        browsers[bIdx].tabs.append(newTab)
        browsers[bIdx].activeTabIndex = browsers[bIdx].tabs.count - 1
        saveState()
    }

    func selectTab(index: Int) {
        guard let bIdx = browsers.firstIndex(where: { $0.id == activeBrowserId }),
              browsers[bIdx].tabs.indices.contains(index) else { return }
        browsers[bIdx].activeTabIndex = index
        saveState()
    }

    func closeTab(index: Int) {
        guard let bIdx = browsers.firstIndex(where: { $0.id == activeBrowserId }),
              browsers[bIdx].tabs.indices.contains(index) else { return }
        let browser = browsers[bIdx]
        let removedTab = browser.tabs[index]
        webViewManager.removeTab(browserId: browser.id, tabId: removedTab.id)
        if browser.tabs.count == 1 {
            browsers[bIdx].tabs[0] = TabSession()
            browsers[bIdx].activeTabIndex = 0
        } else {
            browsers[bIdx].tabs.remove(at: index)
            browsers[bIdx].activeTabIndex = min(browsers[bIdx].activeTabIndex, browsers[bIdx].tabs.count - 1)
        }
        saveState()
    }

    func navigateTo(_ rawInput: String) {
        let normalized = UrlHelper.normalize(rawInput)
        guard !normalized.isEmpty,
              let bIdx = browsers.firstIndex(where: { $0.id == activeBrowserId }) else { return }
        let tIdx = browsers[bIdx].activeTabIndex
        guard browsers[bIdx].tabs.indices.contains(tIdx) else { return }
        browsers[bIdx].tabs[tIdx].url = normalized
        browsers[bIdx].tabs[tIdx].title = UrlHelper.displayTitle(for: normalized)
        browsers[bIdx].tabs[tIdx].loadRequestId = UUID()
        saveState()
    }

    func goHome() {
        guard let bIdx = browsers.firstIndex(where: { $0.id == activeBrowserId }) else { return }
        let tIdx = browsers[bIdx].activeTabIndex
        guard browsers[bIdx].tabs.indices.contains(tIdx) else { return }
        let tabId = browsers[bIdx].tabs[tIdx].id
        webViewManager.removeTab(browserId: browsers[bIdx].id, tabId: tabId)
        browsers[bIdx].tabs[tIdx] = TabSession(id: UUID(), url: "", title: "Home")
        saveState()
    }

    func goBack() {
        guard let browser = activeBrowser, let tab = browser.activeTab else { return }
        if !webViewManager.goBack(browserId: browser.id, tabId: tab.id) && !tab.url.isEmpty {
            goHome()
        }
    }

    func goForward() {
        guard let browser = activeBrowser, let tab = browser.activeTab else { return }
        webViewManager.goForward(browserId: browser.id, tabId: tab.id)
    }

    func reloadOrStop() {
        guard let browser = activeBrowser, let tab = browser.activeTab, !tab.url.isEmpty else { return }
        if tab.isLoading {
            webViewManager.stop(browserId: browser.id, tabId: tab.id)
        } else {
            webViewManager.reload(browserId: browser.id, tabId: tab.id, urlString: tab.url)
        }
    }

    func updateTabState(browserId: UUID, tabId: UUID, url: String? = nil, title: String? = nil, progress: Double? = nil, isLoading: Bool? = nil, canBack: Bool? = nil, canForward: Bool? = nil) {
        guard let bIdx = browsers.firstIndex(where: { $0.id == browserId }),
              let tIdx = browsers[bIdx].tabs.firstIndex(where: { $0.id == tabId }) else { return }
        var tab = browsers[bIdx].tabs[tIdx]
        if let url, !url.isEmpty, url != "about:blank" { tab.url = url }
        if let title, !title.isEmpty { tab.title = title }
        if let progress { tab.progress = progress }
        if let isLoading { tab.isLoading = isLoading }
        if let canBack { tab.canGoBack = canBack }
        if let canForward { tab.canGoForward = canForward }
        browsers[bIdx].tabs[tIdx] = tab
    }

    func randomizeDeviceIdentity() {
        guard let bIdx = browsers.firstIndex(where: { $0.id == activeBrowserId }) else { return }
        let currentUa = browsers[bIdx].customUserAgent
        let currentProfileId = PhoneCatalog.profiles.first(where: { $0.userAgent == currentUa })?.id
        let next = PhoneCatalog.pickRandomMobile(excludingId: currentProfileId)
        applyProfile(next)
    }

    func applyProfile(_ profile: PhoneVersionProfile) {
        guard let bIdx = browsers.firstIndex(where: { $0.id == activeBrowserId }) else { return }
        let newSeed = UInt64.random(in: 100_000...999_999_999)
        browsers[bIdx].customUserAgent = profile.userAgent
        browsers[bIdx].selectedProfileLabel = "\(profile.osVersionLabel) • \(profile.deviceName)"
        browsers[bIdx].identitySeed = newSeed
        if !settings.privacyShieldEnabled {
            settings.privacyShieldEnabled = true
        }
        saveState()
        webViewManager.updateIdentityForBrowser(browsers[bIdx], shieldEnabled: settings.privacyShieldEnabled)
        let summary = FingerprintShield.summary(for: profile.userAgent, seed: newSeed)
        showToast("Device: \(browsers[bIdx].selectedProfileLabel) (\(summary))")
    }

    func applyCustomUA(_ rawUA: String) {
        let cleaned = rawUA.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !cleaned.isEmpty, let bIdx = browsers.firstIndex(where: { $0.id == activeBrowserId }) else { return }
        let newSeed = UInt64.random(in: 100_000...999_999_999)
        browsers[bIdx].customUserAgent = cleaned
        browsers[bIdx].selectedProfileLabel = "Custom UA"
        browsers[bIdx].identitySeed = newSeed
        saveState()
        webViewManager.updateIdentityForBrowser(browsers[bIdx], shieldEnabled: settings.privacyShieldEnabled)
        showToast("Custom User-Agent applied")
    }

    func toggleShield() {
        settings.privacyShieldEnabled.toggle()
        saveState()
        webViewManager.updateShieldForAll(browsers: browsers, shieldEnabled: settings.privacyShieldEnabled)
        showToast(settings.privacyShieldEnabled ? "Privacy Shield ON" : "Privacy Shield OFF")
    }

    func toggleTheme() {
        settings.darkMode.toggle()
        saveState()
    }

    func clearActiveBrowserData() {
        guard let bIdx = browsers.firstIndex(where: { $0.id == activeBrowserId }), !clearInProgress else { return }
        clearInProgress = true
        let browser = browsers[bIdx]
        Task {
            await webViewManager.clearBrowserData(browser)
            if let currentIdx = browsers.firstIndex(where: { $0.id == browser.id }) {
                browsers[currentIdx].tabs = [TabSession()]
                browsers[currentIdx].activeTabIndex = 0
                saveState()
            }
            clearInProgress = false
            showToast("\(browser.name) cookies & cache cleared")
        }
    }

    func copyAllCookies() {
        guard let browser = activeBrowser, let tab = browser.activeTab else { return }
        Task {
            let cookies = await webViewManager.readCookiesString(dataStoreId: browser.dataStoreId, urlString: tab.url)
            if cookies.isEmpty {
                showToast("No cookies found for this browser", isError: true)
            } else {
                UIPasteboard.general.string = cookies
                showToast("All cookies copied")
            }
        }
    }

    func copyCookieKey() {
        guard let browser = activeBrowser, let tab = browser.activeTab else { return }
        let keyName = settings.cookieKey.isEmpty ? "sessionid" : settings.cookieKey
        Task {
            if let value = await webViewManager.extractCookieValue(dataStoreId: browser.dataStoreId, urlString: tab.url, keyName: keyName), !value.isEmpty {
                UIPasteboard.general.string = value
                showToast("Copied \(keyName)")
            } else {
                showToast("Cookie '\(keyName)' not found", isError: true)
            }
        }
    }

    func setCookieKey(_ newKey: String) {
        let cleaned = newKey.trimmingCharacters(in: .whitespacesAndNewlines)
        settings.cookieKey = cleaned.isEmpty ? "sessionid" : cleaned
        saveState()
        showToast("Cookie key set to '\(settings.cookieKey)'")
    }

    func exportCookiesFile() {
        guard let browser = activeBrowser, let tab = browser.activeTab else { return }
        Task {
            let cookies = await webViewManager.readCookiesString(dataStoreId: browser.dataStoreId, urlString: tab.url)
            guard !cookies.isEmpty else {
                showToast("No cookies to save", isError: true)
                return
            }
            let keyName = settings.cookieKey.isEmpty ? "sessionid" : settings.cookieKey
            let keyVal = await webViewManager.extractCookieValue(dataStoreId: browser.dataStoreId, urlString: tab.url, keyName: keyName) ?? ""
            let content = "Browser: \(browser.name)\nProfile: \(browser.selectedProfileLabel)\nURL: \(tab.url)\n\(keyName): \(keyVal)\nCookies: \(cookies)\n"
            let fileURL = FileManager.default.temporaryDirectory.appendingPathComponent("smart_app_\(browser.name.replacingOccurrences(of: " ", with: "_")).txt")
            do {
                try content.write(to: fileURL, atomically: true, encoding: .utf8)
                exportFileURL = fileURL
            } catch {
                showToast("Failed to create export file", isError: true)
            }
        }
    }

    func upsertPinnedLink(existingId: UUID?, title: String, url: String) {
        guard let bId = activeBrowser?.id else { return }
        let cleanTitle = title.trimmingCharacters(in: .whitespacesAndNewlines)
        let cleanUrl = UrlHelper.normalize(url)
        guard !cleanTitle.isEmpty, !cleanUrl.isEmpty else { return }
        var list = pinnedLinksByBrowser[bId] ?? Self.defaultPinnedLinks()
        if let existingId, let idx = list.firstIndex(where: { $0.id == existingId }) {
            list[idx].title = cleanTitle
            list[idx].url = cleanUrl
        } else {
            list.append(PinnedLink(title: cleanTitle, url: cleanUrl))
        }
        pinnedLinksByBrowser[bId] = list
        saveState()
    }

    func deletePinnedLink(_ id: UUID) {
        guard let bId = activeBrowser?.id else { return }
        var list = pinnedLinksByBrowser[bId] ?? Self.defaultPinnedLinks()
        list.removeAll { $0.id == id }
        pinnedLinksByBrowser[bId] = list
        saveState()
    }
}
