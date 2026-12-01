import SwiftUI
import UIKit

struct PhoneProfilePickerSheet: View {
    @ObservedObject var viewModel: BrowserViewModel
    @Environment(\.dismiss) private var dismiss
    @Environment(\.colorScheme) private var colorScheme

    @State private var selectedOs: PhoneOsFamily = .all
    @State private var selectedBrand: PhoneBrand = .all
    @State private var searchText: String = ""
    @State private var customUAInput: String = ""

    private var bg: Color { colorScheme == .dark ? BlastPalette.darkBg : BlastPalette.lightBg }
    private var surface: Color { colorScheme == .dark ? BlastPalette.darkSurface : BlastPalette.lightSurface }
    private var surfaceVariant: Color { colorScheme == .dark ? BlastPalette.darkSurfaceVariant : BlastPalette.lightSurfaceVariant }
    private var outline: Color { colorScheme == .dark ? BlastPalette.darkOutline : BlastPalette.lightOutline }
    private var primaryText: Color { colorScheme == .dark ? BlastPalette.darkText : BlastPalette.lightText }
    private var mutedText: Color { colorScheme == .dark ? BlastPalette.darkMuted : BlastPalette.lightMuted }
    private var emeraldContainer: Color { colorScheme == .dark ? BlastPalette.emeraldContainerDark : BlastPalette.emeraldContainerLight }

    private var filteredProfiles: [PhoneVersionProfile] {
        PhoneCatalog.profiles.filter { p in
            let osOk = selectedOs == .all || p.osFamily == selectedOs
            let brandOk = selectedBrand == .all || p.brand == selectedBrand
            let q = searchText.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
            let queryOk = q.isEmpty
                || p.deviceName.lowercased().contains(q)
                || p.osVersionLabel.lowercased().contains(q)
                || p.brand.rawValue.lowercased().contains(q)
                || p.modelCode.lowercased().contains(q)
            return osOk && brandOk && queryOk
        }
    }

    var body: some View {
        NavigationStack {
            VStack(spacing: 0) {
                filterBar
                List {
                    Section("Custom User-Agent") {
                        HStack(spacing: 8) {
                            TextField("Paste custom User-Agent...", text: $customUAInput)
                                .font(.system(size: 13))
                                .textInputAutocapitalization(.never)
                                .autocorrectionDisabled()
                            Button("Apply") {
                                viewModel.applyCustomUA(customUAInput)
                                dismiss()
                            }
                            .buttonStyle(.borderedProminent)
                            .tint(BlastPalette.emerald)
                            .disabled(customUAInput.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty)
                        }
                    }

                    Section("Devices (\(filteredProfiles.count))") {
                        ForEach(filteredProfiles) { profile in
                            let isSelected = viewModel.activeBrowser?.customUserAgent == profile.userAgent
                            Button {
                                viewModel.applyProfile(profile)
                                dismiss()
                            } label: {
                                HStack(spacing: 12) {
                                    Image(systemName: profile.osFamily.isDesktop ? "laptopcomputer" : "iphone")
                                        .font(.system(size: 18))
                                        .foregroundStyle(isSelected ? BlastPalette.emeraldBright : mutedText)
                                        .frame(width: 28)

                                    VStack(alignment: .leading, spacing: 3) {
                                        HStack(spacing: 6) {
                                            Text(profile.deviceName)
                                                .font(.system(size: 14.5, weight: .bold))
                                                .foregroundStyle(primaryText)
                                            if profile.osFamily.isIOS {
                                                Text("WebKit")
                                                    .font(.system(size: 10, weight: .bold))
                                                    .padding(.horizontal, 6)
                                                    .padding(.vertical, 2)
                                                    .background(emeraldContainer)
                                                    .foregroundStyle(BlastPalette.emeraldBright)
                                                    .clipShape(Capsule())
                                            }
                                        }
                                        Text("\(profile.osVersionLabel) • \(profile.browserVersion) • \(profile.modelCode)")
                                            .font(.system(size: 12))
                                            .foregroundStyle(mutedText)
                                    }

                                    Spacer()

                                    if isSelected {
                                        Image(systemName: "checkmark.circle.fill")
                                            .foregroundStyle(BlastPalette.emeraldBright)
                                    }
                                }
                                .padding(.vertical, 4)
                            }
                        }
                    }
                }
                .listStyle(.insetGrouped)
            }
            .background(bg)
            .navigationTitle("Switch Phone / UA")
            .navigationBarTitleDisplayMode(.inline)
            .searchable(text: $searchText, prompt: "Search iPhone, Samsung, Pixel, Xiaomi...")
            .toolbar {
                ToolbarItem(placement: .topBarLeading) {
                    Button("Random") {
                        viewModel.randomizeDeviceIdentity()
                        dismiss()
                    }
                    .foregroundStyle(BlastPalette.emeraldBright)
                }
                ToolbarItem(placement: .topBarTrailing) {
                    Button("Done") { dismiss() }
                }
            }
            .onAppear {
                customUAInput = viewModel.activeBrowser?.customUserAgent ?? ""
            }
        }
    }

    private var filterBar: some View {
        VStack(spacing: 8) {
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 8) {
                    ForEach(PhoneOsFamily.allCases) { os in
                        let active = selectedOs == os
                        Button(os.rawValue) {
                            selectedOs = os
                        }
                        .font(.system(size: 12, weight: .semibold))
                        .padding(.horizontal, 11)
                        .padding(.vertical, 6)
                        .background(active ? emeraldContainer : surfaceVariant)
                        .foregroundStyle(active ? BlastPalette.emeraldBright : primaryText)
                        .overlay(Capsule().stroke(active ? BlastPalette.emerald : outline, lineWidth: 1))
                        .clipShape(Capsule())
                    }
                }
                .padding(.horizontal, 14)
            }

            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 8) {
                    ForEach(PhoneBrand.allCases) { brand in
                        let active = selectedBrand == brand
                        Button(brand.rawValue) {
                            selectedBrand = brand
                        }
                        .font(.system(size: 12, weight: .semibold))
                        .padding(.horizontal, 11)
                        .padding(.vertical, 6)
                        .background(active ? emeraldContainer : surfaceVariant)
                        .foregroundStyle(active ? BlastPalette.emeraldBright : primaryText)
                        .overlay(Capsule().stroke(active ? BlastPalette.emerald : outline, lineWidth: 1))
                        .clipShape(Capsule())
                    }
                }
                .padding(.horizontal, 14)
            }
        }
        .padding(.vertical, 10)
        .background(surface)
    }
}

struct MenuDrawerSheet: View {
    @ObservedObject var viewModel: BrowserViewModel
    let onOpenProfiles: () -> Void
    let onOpenTelegram: () -> Void
    let onEditCookieKey: () -> Void
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        NavigationStack {
            List {
                Section("Active Browser") {
                    HStack {
                        Label("Browser", systemImage: "globe")
                        Spacer()
                        Text(viewModel.activeBrowser?.name ?? "-")
                            .foregroundStyle(.secondary)
                    }
                    HStack {
                        Label("Device Profile", systemImage: "iphone")
                        Spacer()
                        Text(viewModel.activeBrowser?.selectedProfileLabel ?? "-")
                            .foregroundStyle(.secondary)
                            .lineLimit(1)
                    }
                }

                Section("Controls") {
                    Toggle(isOn: Binding(
                        get: { viewModel.settings.privacyShieldEnabled },
                        set: { _ in viewModel.toggleShield() }
                    )) {
                        Label("Privacy Fingerprint Shield", systemImage: "shield.lefthalf.filled")
                    }
                    .tint(BlastPalette.emerald)

                    Toggle(isOn: Binding(
                        get: { viewModel.settings.darkMode },
                        set: { _ in viewModel.toggleTheme() }
                    )) {
                        Label("Dark Theme", systemImage: "moon.fill")
                    }
                    .tint(BlastPalette.emerald)

                    Button {
                        dismiss()
                        onOpenProfiles()
                    } label: {
                        Label("Switch Phone / User-Agent", systemImage: "apps.iphone")
                    }

                    Button {
                        dismiss()
                        onOpenTelegram()
                    } label: {
                        Label("Open Isolated Telegram Web", systemImage: "paperplane.fill")
                    }

                    Button {
                        dismiss()
                        onEditCookieKey()
                    } label: {
                        HStack {
                            Label("Cookie Key", systemImage: "key.fill")
                            Spacer()
                            Text(viewModel.settings.cookieKey)
                                .foregroundStyle(.secondary)
                        }
                    }
                }

                Section("iOS Engine Note") {
                    Text("Each browser uses its own isolated WKWebsiteDataStore container for separate cookies, logins, and storage. iOS WKWebView runs Apple WebKit under the hood; selecting iOS 16–18 profiles gives the most consistent fingerprint.")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }
            }
            .navigationTitle("Smart App Menu")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) {
                    Button("Close") { dismiss() }
                }
            }
        }
    }
}

struct PinnedLinkEditorSheet: View {
    let existingLink: PinnedLink?
    let onSave: (String, String) -> Void
    let onDelete: (() -> Void)?
    @Environment(\.dismiss) private var dismiss

    @State private var title: String = ""
    @State private var url: String = ""

    var body: some View {
        NavigationStack {
            Form {
                Section("Shortcut Details") {
                    TextField("Title (e.g. Instagram)", text: $title)
                    TextField("URL (e.g. https://www.instagram.com)", text: $url)
                        .textInputAutocapitalization(.never)
                        .autocorrectionDisabled()
                        .keyboardType(.URL)
                }

                if let onDelete {
                    Section {
                        Button("Delete Shortcut", role: .destructive) {
                            onDelete()
                            dismiss()
                        }
                    }
                }
            }
            .navigationTitle(existingLink == nil ? "Add Quick Link" : "Edit Quick Link")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .topBarLeading) {
                    Button("Cancel") { dismiss() }
                }
                ToolbarItem(placement: .topBarTrailing) {
                    Button("Save") {
                        onSave(title, url)
                        dismiss()
                    }
                    .fontWeight(.bold)
                    .disabled(title.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty ||
                              url.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty)
                }
            }
            .onAppear {
                if let existingLink {
                    title = existingLink.title
                    url = existingLink.url
                }
            }
        }
    }
}

struct ActivityShareSheet: UIViewControllerRepresentable {
    let activityItems: [Any]

    func makeUIViewController(context: Context) -> UIActivityViewController {
        UIActivityViewController(activityItems: activityItems, applicationActivities: nil)
    }

    func updateUIViewController(_ uiViewController: UIActivityViewController, context: Context) {}
}
