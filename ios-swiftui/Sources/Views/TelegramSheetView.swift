import SwiftUI
import WebKit

private enum TelegramStore {
    static let dataStoreId = UUID(uuidString: "00000000-0000-0000-0000-000000000076")!
    static let telegramURL = "https://web.telegram.org/k/"
}

@MainActor
private final class TelegramWebHolder: NSObject, ObservableObject, WKNavigationDelegate {
    @Published var isLoading: Bool = true
    @Published var canGoBack: Bool = false
    let webView: WKWebView

    override init() {
        let config = WKWebViewConfiguration()
        config.websiteDataStore = WKWebsiteDataStore(forIdentifier: TelegramStore.dataStoreId)
        config.allowsInlineMediaPlayback = true
        config.defaultWebpagePreferences.allowsContentJavaScript = true

        let wv = WKWebView(frame: .zero, configuration: config)
        wv.allowsBackForwardNavigationGestures = true
        self.webView = wv
        super.init()
        wv.navigationDelegate = self
        if let url = URL(string: TelegramStore.telegramURL) {
            wv.load(URLRequest(url: url))
        }
    }

    func reload() {
        if webView.url != nil {
            webView.reload()
        } else if let url = URL(string: TelegramStore.telegramURL) {
            webView.load(URLRequest(url: url))
        }
    }

    func goBack() {
        if webView.canGoBack {
            webView.goBack()
        }
    }

    func clearSession() async {
        let store = WKWebsiteDataStore(forIdentifier: TelegramStore.dataStoreId)
        await store.removeData(ofTypes: WKWebsiteDataStore.allWebsiteDataTypes(), modifiedSince: .distantPast)
        if let url = URL(string: TelegramStore.telegramURL) {
            webView.load(URLRequest(url: url))
        }
    }

    func webView(_ webView: WKWebView, didStartProvisionalNavigation navigation: WKNavigation!) {
        isLoading = true
        canGoBack = webView.canGoBack
    }

    func webView(_ webView: WKWebView, didFinish navigation: WKNavigation!) {
        isLoading = false
        canGoBack = webView.canGoBack
    }

    func webView(_ webView: WKWebView, didFail navigation: WKNavigation!, withError error: Error) {
        isLoading = false
    }
}

private struct TelegramWKRepresentable: UIViewRepresentable {
    let webView: WKWebView
    func makeUIView(context: Context) -> WKWebView { webView }
    func updateUIView(_ uiView: WKWebView, context: Context) {}
}

struct TelegramSheetView: View {
    @Environment(\.dismiss) private var dismiss
    @Environment(\.colorScheme) private var colorScheme
    @StateObject private var holder = TelegramWebHolder()
    @State private var showClearConfirm: Bool = false

    private var surface: Color { colorScheme == .dark ? BlastPalette.darkSurface : BlastPalette.lightSurface }
    private var outline: Color { colorScheme == .dark ? BlastPalette.darkOutline : BlastPalette.lightOutline }
    private var primaryText: Color { colorScheme == .dark ? BlastPalette.darkText : BlastPalette.lightText }

    var body: some View {
        VStack(spacing: 0) {
            HStack(spacing: 12) {
                Button {
                    holder.goBack()
                } label: {
                    Image(systemName: "chevron.left")
                        .frame(width: 36, height: 36)
                }
                .disabled(!holder.canGoBack)

                VStack(alignment: .leading, spacing: 1) {
                    Text("Telegram Web")
                        .font(.system(size: 15, weight: .bold))
                        .foregroundStyle(primaryText)
                    Text("Isolated TG Session")
                        .font(.system(size: 11))
                        .foregroundStyle(BlastPalette.emeraldBright)
                }

                Spacer()

                if holder.isLoading {
                    ProgressView()
                        .scaleEffect(0.8)
                }

                Button {
                    holder.reload()
                } label: {
                    Image(systemName: "arrow.clockwise")
                        .frame(width: 36, height: 36)
                }

                Button {
                    showClearConfirm = true
                } label: {
                    Image(systemName: "trash")
                        .foregroundStyle(BlastPalette.errorRed)
                        .frame(width: 36, height: 36)
                }

                Button("Close") {
                    dismiss()
                }
                .font(.system(size: 14, weight: .bold))
                .foregroundStyle(BlastPalette.emeraldBright)
            }
            .padding(.horizontal, 14)
            .padding(.vertical, 10)
            .background(surface)

            Divider().background(outline)

            TelegramWKRepresentable(webView: holder.webView)
                .ignoresSafeArea(.container, edges: .bottom)
        }
        .alert("Clear Telegram Session?", isPresented: $showClearConfirm) {
            Button("Clear & Reload", role: .destructive) {
                Task {
                    await holder.clearSession()
                }
            }
            Button("Cancel", role: .cancel) {}
        } message: {
            Text("This signs out of your isolated Telegram Web session.")
        }
    }
}
