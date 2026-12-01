import SwiftUI

struct HomeQuickLaunchView: View {
    @ObservedObject var viewModel: BrowserViewModel
    let onOpenProfilePicker: () -> Void
    let onAddOrEditLink: (PinnedLink?) -> Void

    @Environment(\.colorScheme) private var colorScheme

    private var bg: Color { colorScheme == .dark ? BlastPalette.darkBg : BlastPalette.lightBg }
    private var surface: Color { colorScheme == .dark ? BlastPalette.darkSurface : BlastPalette.lightSurface }
    private var surfaceVariant: Color { colorScheme == .dark ? BlastPalette.darkSurfaceVariant : BlastPalette.lightSurfaceVariant }
    private var outline: Color { colorScheme == .dark ? BlastPalette.darkOutline : BlastPalette.lightOutline }
    private var primaryText: Color { colorScheme == .dark ? BlastPalette.darkText : BlastPalette.lightText }
    private var mutedText: Color { colorScheme == .dark ? BlastPalette.darkMuted : BlastPalette.lightMuted }
    private var emeraldContainer: Color { colorScheme == .dark ? BlastPalette.emeraldContainerDark : BlastPalette.emeraldContainerLight }

    private let columns = [
        GridItem(.adaptive(minimum: 98, maximum: 150), spacing: 12)
    ]

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                headerCard

                if let browser = viewModel.activeBrowser {
                    deviceProfileCard(browser: browser)
                }

                quickActionsRow

                pinnedLinksSection
            }
            .padding(16)
        }
        .background(bg)
    }

    private var headerCard: some View {
        HStack(spacing: 12) {
            ZStack {
                Circle()
                    .fill(BlastPalette.emerald.opacity(0.18))
                    .frame(width: 46, height: 46)
                Image(systemName: "bolt.shield.fill")
                    .font(.system(size: 20, weight: .semibold))
                    .foregroundStyle(BlastPalette.emeraldBright)
            }
            VStack(alignment: .leading, spacing: 3) {
                Text("SMART APP")
                    .font(.system(size: 19, weight: .heavy))
                    .foregroundStyle(primaryText)
                Text("\(viewModel.activeBrowser?.name ?? "Browser 1") • Isolated Data & Device Identity")
                    .font(.system(size: 12.5, weight: .medium))
                    .foregroundStyle(mutedText)
            }
            Spacer()
        }
        .padding(14)
        .background(surface)
        .overlay(RoundedRectangle(cornerRadius: 16).stroke(outline, lineWidth: 1))
        .clipShape(RoundedRectangle(cornerRadius: 16))
    }

    private func deviceProfileCard(browser: BrowserSession) -> some View {
        let shieldSummary = FingerprintShield.summary(for: browser.customUserAgent, seed: browser.identitySeed)
        return VStack(alignment: .leading, spacing: 8) {
            HStack {
                Label("Active Device Profile", systemImage: "iphone.gen3")
                    .font(.system(size: 12, weight: .bold))
                    .foregroundStyle(BlastPalette.emeraldBright)
                Spacer()
                Text(viewModel.settings.privacyShieldEnabled ? "Shield ON" : "Shield OFF")
                    .font(.system(size: 11, weight: .semibold))
                    .padding(.horizontal, 8)
                    .padding(.vertical, 3)
                    .background(viewModel.settings.privacyShieldEnabled ? emeraldContainer : surfaceVariant)
                    .foregroundStyle(viewModel.settings.privacyShieldEnabled ? BlastPalette.emeraldBright : mutedText)
                    .clipShape(Capsule())
            }
            Text(browser.selectedProfileLabel)
                .font(.system(size: 15, weight: .bold))
                .foregroundStyle(primaryText)
            Text(shieldSummary)
                .font(.system(size: 12, weight: .medium))
                .foregroundStyle(mutedText)
        }
        .padding(14)
        .background(surface)
        .overlay(RoundedRectangle(cornerRadius: 16).stroke(BlastPalette.emerald.opacity(0.45), lineWidth: 1))
        .clipShape(RoundedRectangle(cornerRadius: 16))
        .onTapGesture {
            onOpenProfilePicker()
        }
    }

    private var quickActionsRow: some View {
        HStack(spacing: 10) {
            Button {
                viewModel.randomizeDeviceIdentity()
            } label: {
                HStack(spacing: 8) {
                    Image(systemName: "shuffle")
                        .font(.system(size: 14, weight: .bold))
                    Text("New Device")
                        .font(.system(size: 13.5, weight: .bold))
                }
                .frame(maxWidth: .infinity)
                .frame(minHeight: 44)
                .background(emeraldContainer)
                .foregroundStyle(BlastPalette.emeraldBright)
                .overlay(RoundedRectangle(cornerRadius: 12).stroke(BlastPalette.emerald.opacity(0.6), lineWidth: 1))
                .clipShape(RoundedRectangle(cornerRadius: 12))
            }

            Button {
                onOpenProfilePicker()
            } label: {
                HStack(spacing: 8) {
                    Image(systemName: "apps.iphone")
                        .font(.system(size: 14, weight: .bold))
                    Text("Phones / UA")
                        .font(.system(size: 13.5, weight: .bold))
                }
                .frame(maxWidth: .infinity)
                .frame(minHeight: 44)
                .background(surfaceVariant)
                .foregroundStyle(primaryText)
                .overlay(RoundedRectangle(cornerRadius: 12).stroke(outline, lineWidth: 1))
                .clipShape(RoundedRectangle(cornerRadius: 12))
            }
        }
    }

    private var pinnedLinksSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack {
                Text("Quick Launch")
                    .font(.system(size: 14, weight: .bold))
                    .foregroundStyle(primaryText)
                Spacer()
                Button {
                    onAddOrEditLink(nil)
                } label: {
                    Label("Add Link", systemImage: "plus")
                        .font(.system(size: 12, weight: .semibold))
                        .foregroundStyle(BlastPalette.emeraldBright)
                }
            }

            LazyVGrid(columns: columns, spacing: 12) {
                ForEach(viewModel.currentPinnedLinks) { link in
                    Button {
                        viewModel.navigateTo(link.url)
                    } label: {
                        VStack(spacing: 8) {
                            ZStack {
                                Circle()
                                    .fill(emeraldContainer)
                                    .frame(width: 40, height: 40)
                                Text(String(link.title.prefix(1)).uppercased())
                                    .font(.system(size: 16, weight: .heavy))
                                    .foregroundStyle(BlastPalette.emeraldBright)
                            }
                            Text(link.title)
                                .font(.system(size: 12.5, weight: .semibold))
                                .foregroundStyle(primaryText)
                                .lineLimit(1)
                            Text(UrlHelper.displayTitle(for: link.url))
                                .font(.system(size: 10.5))
                                .foregroundStyle(mutedText)
                                .lineLimit(1)
                        }
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 12)
                        .padding(.horizontal, 8)
                        .background(surface)
                        .overlay(RoundedRectangle(cornerRadius: 14).stroke(outline, lineWidth: 1))
                        .clipShape(RoundedRectangle(cornerRadius: 14))
                    }
                    .contextMenu {
                        Button {
                            viewModel.navigateTo(link.url)
                        } label: {
                            Label("Open", systemImage: "safari")
                        }
                        Button {
                            onAddOrEditLink(link)
                        } label: {
                            Label("Edit", systemImage: "pencil")
                        }
                        Button(role: .destructive) {
                            viewModel.deletePinnedLink(link.id)
                        } label: {
                            Label("Delete", systemImage: "trash")
                        }
                    }
                }
            }
        }
    }
}
