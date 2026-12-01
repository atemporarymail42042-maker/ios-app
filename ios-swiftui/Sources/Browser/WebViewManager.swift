import Foundation
import SwiftUI
import WebKit

@MainActor
final class WebViewHolder: NSObject, WKNavigationDelegate, WKUIDelegate {
    let browserId: UUID
    let tabId: UUID
    let dataStoreId: UUID
    let webView: WKWebView

    var lastLoadedUrl: String = ""
    var lastLoadedRequestId: UUID?
    var appliedUserAgent: String = ""
    var appliedSeed: UInt64 = 0
    var appliedShield: Bool = true

    var onUrlChanged: ((String, Bool, Bool) -> Void)?
    var onTitleChanged: ((String) -> Void)?
    var onProgressChanged: ((Double, Bool) -> Void)?
    var onOpenNewTab: ((String) -> Void)?

    private var progressObs: NSKeyValueObservation?
    private var titleObs: NSKeyValueObservation?
    private var backObs: NSKeyValueObservation?
    private var forwardObs: NSKeyValueObservation?
    private var urlObs: NSKeyValueObservation?

    init(
        browserId: UUID,
        tabId: UUID,
        dataStoreId: UUID,
        userAgent: String,
        identitySeed: UInt64,
        shieldEnabled: Bool
    ) {
        self.browserId = browserId
        self.tabId = tabId
        self.dataStoreId = dataStoreId

        let config = WKWebViewConfiguration()
        config.websiteDataStore = WKWebsiteDataStore(forIdentifier: dataStoreId)
        config.allowsInlineMediaPlayback = true
        config.defaultWebpagePreferences.allowsContentJavaScript = true

        if shieldEnabled {
            let scriptSource = FingerprintShield.buildDocumentStartScript(ua: userAgent, seed: identitySeed)
            let userScript = WKUserScript(source: scriptSource, injectionTime: .atDocumentStart, forMainFrameOnly: false)
            config.userContentController.addUserScript(userScript)
        }

        let wv = WKWebView(frame: .zero, configuration: config)
        wv.allowsBackForwardNavigationGestures = true
        if !userAgent.isEmpty {
            wv.customUserAgent = userAgent
        }
        self.webView = wv
        self.appliedUserAgent = userAgent
        self.appliedSeed = identitySeed
        self.appliedShield = shieldEnabled

        super.init()

        wv.navigationDelegate = self
        wv.uiDelegate = self
        attachObservers()
    }

    private func attachObservers() {
        progressObs = webView.observe(\.estimatedProgress, options: [.new]) { [weak self] wv, _ in
            Task { @MainActor in
                guard let self else { return }
                self.onProgressChanged?(wv.estimatedProgress, wv.isLoading)
            }
        }
        titleObs = webView.observe(\.title, options: [.new]) { [weak self] wv, _ in
            Task { @MainActor in
                guard let self, let title = wv.title, !title.isEmpty else { return }
                self.onTitleChanged?(title)
            }
        }
        backObs = webView.observe(\.canGoBack, options: [.new]) { [weak self] wv, _ in
            Task { @MainActor in
                guard let self else { return }
                self.onUrlChanged?(wv.url?.absoluteString ?? "", wv.canGoBack, wv.canGoForward)
            }
        }
        forwardObs = webView.observe(\.canGoForward, options: [.new]) { [weak self] wv, _ in
            Task { @MainActor in
                guard let self else { return }
                self.onUrlChanged?(wv.url?.absoluteString ?? "", wv.canGoBack, wv.canGoForward)
            }
        }
        urlObs = webView.observe(\.url, options: [.new]) { [weak self] wv, _ in
            Task { @MainActor in
                guard let self else { return }
                self.onUrlChanged?(wv.url?.absoluteString ?? "", wv.canGoBack, wv.canGoForward)
            }
        }
    }

    func updateIdentityIfNeeded(userAgent: String, seed: UInt64, shieldEnabled: Bool) {
        let changed = appliedUserAgent != userAgent || appliedSeed != seed || appliedShield != shieldEnabled
        guard changed else { return }
        appliedUserAgent = userAgent
        appliedSeed = seed
        appliedShield = shieldEnabled
        webView.customUserAgent = userAgent.isEmpty ? nil : userAgent
        webView.configuration.userContentController.removeAllUserScripts()
        if shieldEnabled {
            let source = FingerprintShield.buildDocumentStartScript(ua: userAgent, seed: seed)
            let script = WKUserScript(source: source, injectionTime: .atDocumentStart, forMainFrameOnly: false)
            webView.configuration.userContentController.addUserScript(script)
        }
    }

    func loadIfNeeded(_ urlString: String, requestId: UUID) {
        guard !urlString.isEmpty else { return }
        if lastLoadedRequestId == requestId && !lastLoadedUrl.isEmpty { return }
        guard let url = URL(string: urlString) else { return }
        lastLoadedRequestId = requestId
        lastLoadedUrl = urlString
        webView.load(URLRequest(url: url))
    }

    func webView(_ webView: WKWebView, didStartProvisionalNavigation navigation: WKNavigation!) {
        onProgressChanged?(0.1, true)
        onUrlChanged?(webView.url?.absoluteString ?? "", webView.canGoBack, webView.canGoForward)
    }

    func webView(_ webView: WKWebView, didFinish navigation: WKNavigation!) {
        let currentUrl = webView.url?.absoluteString ?? ""
        lastLoadedUrl = currentUrl
        onProgressChanged?(1.0, false)
        onUrlChanged?(currentUrl, webView.canGoBack, webView.canGoForward)
        if let title = webView.title, !title.isEmpty {
            onTitleChanged?(title)
        }
    }

    func webView(_ webView: WKWebView, didFail navigation: WKNavigation!, withError error: Error) {
        onProgressChanged?(1.0, false)
    }

    func webView(
        _ webView: WKWebView,
        createWebViewWith configuration: WKWebViewConfiguration,
        for navigationAction: WKNavigationAction,
        windowFeatures: WKWindowFeatures
    ) -> WKWebView? {
        if navigationAction.targetFrame == nil, let url = navigationAction.request.url?.absoluteString {
            onOpenNewTab?(url)
        }
        return nil
    }
}

@MainActor
final class WebViewManager: ObservableObject {
    private var holders: [String: WebViewHolder] = [:]

    private func key(browserId: UUID, tabId: UUID) -> String {
        "\(browserId.uuidString):\(tabId.uuidString)"
    }

    func holder(
        for browser: BrowserSession,
        tab: TabSession,
        shieldEnabled: Bool,
        onUrlChanged: @escaping (String, Bool, Bool) -> Void,
        onTitleChanged: @escaping (String) -> Void,
        onProgressChanged: @escaping (Double, Bool) -> Void,
        onOpenNewTab: @escaping (String) -> Void
    ) -> WebViewHolder {
        let k = key(browserId: browser.id, tabId: tab.id)
        if let existing = holders[k] {
            existing.onUrlChanged = onUrlChanged
            existing.onTitleChanged = onTitleChanged
            existing.onProgressChanged = onProgressChanged
            existing.onOpenNewTab = onOpenNewTab
            existing.updateIdentityIfNeeded(
                userAgent: browser.customUserAgent,
                seed: browser.identitySeed,
                shieldEnabled: shieldEnabled
            )
            existing.loadIfNeeded(tab.url, requestId: tab.loadRequestId)
            return existing
        }

        let created = WebViewHolder(
            browserId: browser.id,
            tabId: tab.id,
            dataStoreId: browser.dataStoreId,
            userAgent: browser.customUserAgent,
            identitySeed: browser.identitySeed,
            shieldEnabled: shieldEnabled
        )
        created.onUrlChanged = onUrlChanged
        created.onTitleChanged = onTitleChanged
        created.onProgressChanged = onProgressChanged
        created.onOpenNewTab = onOpenNewTab
        created.loadIfNeeded(tab.url, requestId: tab.loadRequestId)
        holders[k] = created
        return created
    }

    func reload(browserId: UUID, tabId: UUID, urlString: String) {
        guard let h = holders[key(browserId: browserId, tabId: tabId)] else { return }
        if h.webView.url != nil {
            h.webView.reload()
        } else {
            h.lastLoadedUrl = ""
            h.lastLoadedRequestId = nil
            h.loadIfNeeded(urlString, requestId: UUID())
        }
    }

    func stop(browserId: UUID, tabId: UUID) {
        holders[key(browserId: browserId, tabId: tabId)]?.webView.stopLoading()
    }

    func goBack(browserId: UUID, tabId: UUID) -> Bool {
        guard let wv = holders[key(browserId: browserId, tabId: tabId)]?.webView, wv.canGoBack else {
            return false
        }
        wv.goBack()
        return true
    }

    func goForward(browserId: UUID, tabId: UUID) {
        holders[key(browserId: browserId, tabId: tabId)]?.webView.goForward()
    }

    func updateIdentityForBrowser(_ browser: BrowserSession, shieldEnabled: Bool) {
        for holder in holders.values where holder.browserId == browser.id {
            holder.updateIdentityIfNeeded(
                userAgent: browser.customUserAgent,
                seed: browser.identitySeed,
                shieldEnabled: shieldEnabled
            )
            if holder.webView.url != nil {
                holder.webView.reload()
            }
        }
    }

    func updateShieldForAll(browsers: [BrowserSession], shieldEnabled: Bool) {
        let map = Dictionary(uniqueKeysWithValues: browsers.map { ($0.id, $0) })
        for holder in holders.values {
            if let browser = map[holder.browserId] {
                holder.updateIdentityIfNeeded(
                    userAgent: browser.customUserAgent,
                    seed: browser.identitySeed,
                    shieldEnabled: shieldEnabled
                )
                if holder.webView.url != nil {
                    holder.webView.reload()
                }
            }
        }
    }

    func removeTab(browserId: UUID, tabId: UUID) {
        holders.removeValue(forKey: key(browserId: browserId, tabId: tabId))
    }

    func removeBrowser(_ browserId: UUID, dataStoreId: UUID) async {
        for (k, h) in holders where h.browserId == browserId {
            h.webView.stopLoading()
            holders.removeValue(forKey: k)
        }
        let store = WKWebsiteDataStore(forIdentifier: dataStoreId)
        await store.removeData(ofTypes: WKWebsiteDataStore.allWebsiteDataTypes(), modifiedSince: .distantPast)
        try? await WKWebsiteDataStore.remove(forIdentifier: dataStoreId)
    }

    func clearBrowserData(_ browser: BrowserSession) async {
        for (k, h) in holders where h.browserId == browser.id {
            h.webView.stopLoading()
            holders.removeValue(forKey: k)
        }
        let store = WKWebsiteDataStore(forIdentifier: browser.dataStoreId)
        await store.removeData(ofTypes: WKWebsiteDataStore.allWebsiteDataTypes(), modifiedSince: .distantPast)
    }

    func readCookiesString(dataStoreId: UUID, urlString: String) async -> String {
        let store = WKWebsiteDataStore(forIdentifier: dataStoreId)
        let cookies = await store.httpCookieStore.allCookies()
        let host = URL(string: urlString)?.host?.lowercased() ?? ""
        let matching = cookies.filter { cookie in
            guard !host.isEmpty else { return true }
            let domain = cookie.domain.lowercased().trimmingCharacters(in: CharacterSet(charactersIn: "."))
            return host == domain || host.hasSuffix(".\(domain)")
        }
        let list = matching.isEmpty ? cookies : matching
        return list.map { "\($0.name)=\($0.value)" }.joined(separator: "; ")
    }

    func extractCookieValue(dataStoreId: UUID, urlString: String, keyName: String) async -> String? {
        let store = WKWebsiteDataStore(forIdentifier: dataStoreId)
        let cookies = await store.httpCookieStore.allCookies()
        let host = URL(string: urlString)?.host?.lowercased() ?? ""
        let matching = cookies.filter { cookie in
            guard !host.isEmpty else { return true }
            let domain = cookie.domain.lowercased().trimmingCharacters(in: CharacterSet(charactersIn: "."))
            return host == domain || host.hasSuffix(".\(domain)")
        }
        return (matching.isEmpty ? cookies : matching).first { $0.name == keyName }?.value
    }
}

struct WebViewContainer: UIViewRepresentable {
    let holder: WebViewHolder

    func makeUIView(context: Context) -> WKWebView {
        holder.webView
    }

    func updateUIView(_ uiView: WKWebView, context: Context) {}
}
