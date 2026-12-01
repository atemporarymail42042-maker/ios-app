import SwiftUI

struct MainBrowserView: View {
    @ObservedObject var viewModel: BrowserViewModel
    @Environment(\.colorScheme) private var colorScheme

    @State private var urlText: String = ""
    @FocusState private var isUrlFieldFocused: Bool

    @State private var showProfilePicker: Bool = false
    @State private var showMenuSheet: Bool = false
    @State private var showTelegramSheet: Bool = false
    @State private var showAddBrowserAlert: Bool = false
    @State private var newBrowserName: String = ""
    @State private var showCookieKeyAlert: Bool = false
    @State private var cookieKeyDraft: String = ""
    @State private var editingPinnedLink: PinnedLink?
    @State private var showNewLinkEditor: Bool = false

    private var bg: Color { colorScheme == .dark ? BlastPalette.darkBg : BlastPalette.lightBg }
    private var surface: Color { colorScheme == .dark ? BlastPalette.darkSurface : BlastPalette.lightSurface }
    private var surfaceVariant: Color { colorScheme == .dark ? BlastPalette.darkSurfaceVariant : BlastPalette.lightSurfaceVariant }
    private var outline: Color { colorScheme == .dark ? BlastPalette.darkOutline : BlastPalette.lightOutline }
    private var primaryText: Color { colorScheme == .dark ? BlastPalette.darkText : BlastPalette.lightText }
    private var mutedText: Color { colorScheme == .dark ? BlastPalette.darkMuted : BlastPalette.lightMuted }
    private var emeraldContainer: Color { colorScheme == .dark ? BlastPalette.emeraldContainerDark : BlastPalette.emeraldContainerLight }

    var body: some View {
        ZStack(alignment: .bottom) {
            VStack(spacing: 0) {
                browserChipRail
                tabChipStrip
                addressBar
                loadingProgressBar
                contentArea
                bottomActionBar
            }
            .background(bg)

            if let toast = viewModel.toastMessage {
                toastBanner(message: toast, isError: viewModel.toastIsError)
                    .padding(.bottom, 68)
                    .transition(.move(edge: .bottom).combined(with: .opacity))
            }
        }
        .animation(.easeInOut(duration: 0.2), value: viewModel.toastMessage)
        .onAppear {
            urlText = viewModel.activeTab?.url ?? ""
        }
        .onChange(of: viewModel.activeBrowserId) { _, _ in
            if !isUrlFieldFocused {
                urlText = viewModel.activeTab?.url ?? ""
            }
        }
        .onChange(of: viewModel.activeTab?.url) { _, newUrl in
            if !isUrlFieldFocused {
                urlText = newUrl ?? ""
            }
        }
        .sheet(isPresented: $showProfilePicker) {
            PhoneProfilePickerSheet(viewModel: viewModel)
        }
        .sheet(isPresented: $showMenuSheet) {
            MenuDrawerSheet(
                viewModel: viewModel,
                onOpenProfiles: { showProfilePicker = true },
                onOpenTelegram: { showTelegramSheet = true },
                onEditCookieKey: {
                    cookieKeyDraft = viewModel.settings.cookieKey
                    showCookieKeyAlert = true
                }
            )
        }
        .sheet(isPresented: $showTelegramSheet) {
            TelegramSheetView()
        }
        .sheet(item: $editingPinnedLink) { link in
            PinnedLinkEditorSheet(
                existingLink: link,
                onSave: { title, url in
                    viewModel.upsertPinnedLink(existingId: link.id, title: title, url: url)
                },
                onDelete: {
                    viewModel.deletePinnedLink(link.id)
                }
            )
        }
        .sheet(isPresented: $showNewLinkEditor) {
            PinnedLinkEditorSheet(
                existingLink: nil,
                onSave: { title, url in
                    viewModel.upsertPinnedLink(existingId: nil, title: title, url: url)
                },
                onDelete: nil
            )
        }
        .sheet(isPresented: Binding(
            get: { viewModel.exportFileURL != nil },
            set: { if !$0 { viewModel.exportFileURL = nil } }
        )) {
            if let fileURL = viewModel.exportFileURL {
                ActivityShareSheet(activityItems: [fileURL])
            }
        }
        .alert("New Isolated Browser", isPresented: $showAddBrowserAlert) {
            TextField("Browser name (optional)", text: $newBrowserName)
            Button("Create") {
                viewModel.addBrowser(customName: newBrowserName)
                newBrowserName = ""
            }
            Button("Cancel", role: .cancel) {
                newBrowserName = ""
            }
        } message: {
            Text("Each browser keeps separate cookies, logins, and device identity.")
        }
        .alert("Target Cookie Key", isPresented: $showCookieKeyAlert) {
            TextField("Cookie key (e.g. sessionid)", text: $cookieKeyDraft)
                .textInputAutocapitalization(.never)
                .autocorrectionDisabled()
            Button("Save") {
                viewModel.setCookieKey(cookieKeyDraft)
            }
            Button("Cancel", role: .cancel) {}
        } message: {
            Text("Tap the cookie key button anytime to copy this cookie value.")
        }
    }

    private var browserChipRail: some View {
        HStack(spacing: 8) {
            Button {
                showMenuSheet = true
            } label: {
                Image(systemName: "line.3.horizontal")
                    .font(.system(size: 17, weight: .semibold))
                    .foregroundStyle(primaryText)
                    .frame(width: 40, height: 40)
            }

            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 8) {
                    ForEach(viewModel.browsers) { browser in
                        let isSelected = browser.id == viewModel.activeBrowser?.id
                        HStack(spacing: 6) {
                            Image(systemName: "globe")
                                .font(.system(size: 13))
                            Text(browser.name)
                                .font(.system(size: 13, weight: isSelected ? .bold : .medium))
                            if viewModel.browsers.count > 1 {
                                Button {
                                    viewModel.closeBrowser(browser.id)
                                } label: {
                                    Image(systemName: "xmark")
                                        .font(.system(size: 10, weight: .bold))
                                        .padding(4)
                                }
                            }
                        }
                        .padding(.horizontal, 12)
                        .frame(height: 36)
                        .background(isSelected ? emeraldContainer : surfaceVariant)
                        .foregroundStyle(isSelected ? BlastPalette.emeraldBright : primaryText)
                        .overlay(Capsule().stroke(isSelected ? BlastPalette.emerald : outline, lineWidth: 1))
                        .clipShape(Capsule())
                        .onTapGesture {
                            isUrlFieldFocused = false
                            viewModel.selectBrowser(browser.id)
                        }
                    }

                    Button {
                        newBrowserName = ""
                        showAddBrowserAlert = true
                    } label: {
                        HStack(spacing: 4) {
                            Image(systemName: "plus")
                                .font(.system(size: 12, weight: .bold))
                            Text("New browser")
                                .font(.system(size: 12.5, weight: .semibold))
                        }
                        .padding(.horizontal, 12)
                        .frame(height: 36)
                        .background(surface)
                        .foregroundStyle(BlastPalette.emeraldBright)
                        .overlay(Capsule().stroke(BlastPalette.emerald.opacity(0.65), lineWidth: 1))
                        .clipShape(Capsule())
                    }
                }
            }

            Button {
                showTelegramSheet = true
            } label: {
                HStack(spacing: 5) {
                    Image(systemName: "paperplane.fill")
                        .font(.system(size: 12))
                    Text("TG")
                        .font(.system(size: 12.5, weight: .bold))
                }
                .padding(.horizontal, 11)
                .frame(height: 36)
                .background(surfaceVariant)
                .foregroundStyle(primaryText)
                .overlay(Capsule().stroke(outline, lineWidth: 1))
                .clipShape(Capsule())
            }
        }
        .padding(.horizontal, 10)
        .padding(.vertical, 6)
        .background(surface)
    }

    private var tabChipStrip: some View {
        HStack(spacing: 8) {
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 6) {
                    if let browser = viewModel.activeBrowser {
                        ForEach(Array(browser.tabs.enumerated()), id: \.element.id) { index, tab in
                            let isSelected = index == browser.activeTabIndex
                            HStack(spacing: 6) {
                                Text(tab.title.isEmpty ? "Home" : tab.title)
                                    .font(.system(size: 12, weight: isSelected ? .bold : .medium))
                                    .lineLimit(1)
                                    .frame(maxWidth: 110, alignment: .leading)
                                Button {
                                    viewModel.closeTab(index: index)
                                } label: {
                                    Image(systemName: "xmark")
                                        .font(.system(size: 9.5, weight: .bold))
                                        .padding(3)
                                }
                            }
                            .padding(.horizontal, 10)
                            .frame(height: 30)
                            .background(isSelected ? surfaceVariant : surface)
                            .foregroundStyle(isSelected ? primaryText : mutedText)
                            .overlay(Capsule().stroke(isSelected ? BlastPalette.emerald.opacity(0.75) : outline, lineWidth: 1))
                            .clipShape(Capsule())
                            .onTapGesture {
                                isUrlFieldFocused = false
                                viewModel.selectTab(index: index)
                            }
                        }

                        Button {
                            viewModel.addTab()
                        } label: {
                            HStack(spacing: 3) {
                                Image(systemName: "plus")
                                    .font(.system(size: 11, weight: .bold))
                                Text("New tab")
                                    .font(.system(size: 11.5, weight: .medium))
                            }
                            .padding(.horizontal, 10)
                            .frame(height: 30)
                            .background(surface)
                            .foregroundStyle(mutedText)
                            .overlay(Capsule().stroke(outline, lineWidth: 1))
                            .clipShape(Capsule())
                        }
                    }
                }
            }

            Button {
                showProfilePicker = true
            } label: {
                HStack(spacing: 5) {
                    Image(systemName: "iphone")
                        .font(.system(size: 11))
                    Text(viewModel.activeBrowser?.selectedProfileLabel ?? "Device")
                        .font(.system(size: 11, weight: .semibold))
                        .lineLimit(1)
                        .frame(maxWidth: 140)
                }
                .padding(.horizontal, 10)
                .frame(height: 30)
                .background(emeraldContainer)
                .foregroundStyle(BlastPalette.emeraldBright)
                .overlay(Capsule().stroke(BlastPalette.emerald.opacity(0.55), lineWidth: 1))
                .clipShape(Capsule())
            }
        }
        .padding(.horizontal, 10)
        .padding(.bottom, 6)
        .background(surface)
    }

    private var addressBar: some View {
        let tab = viewModel.activeTab
        let isHttps = UrlHelper.isSecure(tab?.url ?? "")

        return HStack(spacing: 6) {
            Button {
                isUrlFieldFocused = false
                viewModel.goBack()
            } label: {
                Image(systemName: "arrow.left")
                    .font(.system(size: 15, weight: .semibold))
                    .foregroundStyle(((tab?.canGoBack ?? false) || !(tab?.url.isEmpty ?? true)) ? primaryText : mutedText.opacity(0.45))
                    .frame(width: 34, height: 38)
            }

            Button {
                isUrlFieldFocused = false
                viewModel.goForward()
            } label: {
                Image(systemName: "arrow.right")
                    .font(.system(size: 15, weight: .semibold))
                    .foregroundStyle((tab?.canGoForward ?? false) ? primaryText : mutedText.opacity(0.45))
                    .frame(width: 34, height: 38)
            }
            .disabled(!(tab?.canGoForward ?? false))

            HStack(spacing: 6) {
                Image(systemName: isHttps ? "lock.fill" : "globe")
                    .font(.system(size: 12))
                    .foregroundStyle(isHttps ? BlastPalette.emeraldBright : mutedText)

                TextField("Search or enter URL...", text: $urlText)
                    .font(.system(size: 13.5))
                    .foregroundStyle(primaryText)
                    .focused($isUrlFieldFocused)
                    .textInputAutocapitalization(.never)
                    .autocorrectionDisabled()
                    .keyboardType(.URL)
                    .submitLabel(.go)
                    .onSubmit {
                        viewModel.navigateTo(urlText)
                        isUrlFieldFocused = false
                    }

                if isUrlFieldFocused && !urlText.isEmpty {
                    Button {
                        urlText = ""
                    } label: {
                        Image(systemName: "xmark.circle.fill")
                            .font(.system(size: 13))
                            .foregroundStyle(mutedText)
                    }
                } else if !(tab?.url.isEmpty ?? true) {
                    Button {
                        viewModel.reloadOrStop()
                    } label: {
                        Image(systemName: (tab?.isLoading ?? false) ? "xmark" : "arrow.clockwise")
                            .font(.system(size: 13, weight: .semibold))
                            .foregroundStyle(primaryText)
                    }
                }
            }
            .padding(.horizontal, 10)
            .frame(height: 38)
            .background(surfaceVariant)
            .overlay(RoundedRectangle(cornerRadius: 19).stroke(outline, lineWidth: 1))
            .clipShape(RoundedRectangle(cornerRadius: 19))

            Button {
                isUrlFieldFocused = false
                viewModel.goHome()
            } label: {
                Image(systemName: "house.fill")
                    .font(.system(size: 15))
                    .foregroundStyle(primaryText)
                    .frame(width: 36, height: 38)
            }
        }
        .padding(.horizontal, 10)
        .padding(.bottom, 6)
        .background(surface)
    }

    @ViewBuilder
    private var loadingProgressBar: some View {
        if let tab = viewModel.activeTab, tab.isLoading {
            ProgressView(value: min(max(tab.progress, 0.05), 1.0))
                .progressViewStyle(.linear)
                .tint(BlastPalette.emeraldBright)
                .frame(height: 2)
        } else {
            Divider().background(outline)
        }
    }

    @ViewBuilder
    private var contentArea: some View {
        if let browser = viewModel.activeBrowser, let tab = browser.activeTab {
            if tab.url.isEmpty {
                HomeQuickLaunchView(
                    viewModel: viewModel,
                    onOpenProfilePicker: { showProfilePicker = true },
                    onAddOrEditLink: { link in
                        if let link {
                            editingPinnedLink = link
                        } else {
                            showNewLinkEditor = true
                        }
                    }
                )
            } else {
                let holder = viewModel.webViewManager.holder(
                    for: browser,
                    tab: tab,
                    shieldEnabled: viewModel.settings.privacyShieldEnabled,
                    onUrlChanged: { newUrl, canBack, canForward in
                        viewModel.updateTabState(
                            browserId: browser.id,
                            tabId: tab.id,
                            url: newUrl,
                            canBack: canBack,
                            canForward: canForward
                        )
                    },
                    onTitleChanged: { newTitle in
                        viewModel.updateTabState(browserId: browser.id, tabId: tab.id, title: newTitle)
                    },
                    onProgressChanged: { progress, isLoading in
                        viewModel.updateTabState(browserId: browser.id, tabId: tab.id, progress: progress, isLoading: isLoading)
                    },
                    onOpenNewTab: { url in
                        viewModel.addTab(urlString: url)
                    }
                )
                WebViewContainer(holder: holder)
                    .id("\(browser.id.uuidString):\(tab.id.uuidString)")
            }
        } else {
            Spacer()
        }
    }

    private var bottomActionBar: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 8) {
                actionPill(icon: "shuffle", title: "New Device", active: true) {
                    viewModel.randomizeDeviceIdentity()
                }

                actionPill(
                    icon: "shield.lefthalf.filled",
                    title: "Shield",
                    active: viewModel.settings.privacyShieldEnabled
                ) {
                    viewModel.toggleShield()
                }

                actionPill(icon: "apps.iphone", title: "Phones / UA", active: false) {
                    showProfilePicker = true
                }

                actionPill(
                    icon: "trash",
                    title: viewModel.clearInProgress ? "Clearing..." : "Clear",
                    active: false,
                    destructive: true
                ) {
                    viewModel.clearActiveBrowserData()
                }

                actionPill(icon: "doc.on.doc", title: "Cookies", active: false) {
                    viewModel.copyAllCookies()
                }

                actionPill(icon: "key.fill", title: viewModel.settings.cookieKey, active: false) {
                    viewModel.copyCookieKey()
                }
                .contextMenu {
                    Button("Copy '\(viewModel.settings.cookieKey)'") {
                        viewModel.copyCookieKey()
                    }
                    Button("Change Cookie Key...") {
                        cookieKeyDraft = viewModel.settings.cookieKey
                        showCookieKeyAlert = true
                    }
                }

                actionPill(icon: "square.and.arrow.up", title: "Save", active: false) {
                    viewModel.exportCookiesFile()
                }

                actionPill(
                    icon: viewModel.settings.darkMode ? "sun.max.fill" : "moon.fill",
                    title: viewModel.settings.darkMode ? "Light" : "Dark",
                    active: false
                ) {
                    viewModel.toggleTheme()
                }
            }
            .padding(.horizontal, 12)
            .padding(.vertical, 8)
        }
        .background(surface)
        .overlay(alignment: .top) {
            Divider().background(outline)
        }
    }

    private func actionPill(
        icon: String,
        title: String,
        active: Bool,
        destructive: Bool = false,
        action: @escaping () -> Void
    ) -> some View {
        Button(action: action) {
            HStack(spacing: 6) {
                Image(systemName: icon)
                    .font(.system(size: 12.5, weight: .semibold))
                Text(title)
                    .font(.system(size: 12.5, weight: .semibold))
                if active {
                    Circle()
                        .fill(BlastPalette.emeraldBright)
                        .frame(width: 7, height: 7)
                }
            }
            .padding(.horizontal, 12)
            .frame(height: 36)
            .background(active ? emeraldContainer : surfaceVariant)
            .foregroundStyle(destructive ? BlastPalette.errorRed : (active ? BlastPalette.emeraldBright : primaryText))
            .overlay(Capsule().stroke(active ? BlastPalette.emerald : outline, lineWidth: 1))
            .clipShape(Capsule())
        }
    }

    private func toastBanner(message: String, isError: Bool) -> some View {
        HStack(spacing: 8) {
            Image(systemName: isError ? "exclamationmark.triangle.fill" : "checkmark.circle.fill")
                .foregroundStyle(isError ? BlastPalette.errorRed : BlastPalette.emeraldBright)
            Text(message)
                .font(.system(size: 13, weight: .semibold))
                .foregroundStyle(primaryText)
                .lineLimit(2)
        }
        .padding(.horizontal, 14)
        .padding(.vertical, 10)
        .background(surface)
        .overlay(Capsule().stroke(isError ? BlastPalette.errorRed : BlastPalette.emerald, lineWidth: 1))
        .clipShape(Capsule())
        .shadow(color: Color.black.opacity(0.28), radius: 8, y: 3)
        .padding(.horizontal, 16)
    }
}
