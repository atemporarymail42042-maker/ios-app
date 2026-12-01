import SwiftUI

@main
struct SmartApp: App {
    @StateObject private var viewModel = BrowserViewModel()

    var body: some Scene {
        WindowGroup {
            MainBrowserView(viewModel: viewModel)
                .preferredColorScheme(viewModel.settings.darkMode ? .dark : .light)
        }
    }
}
