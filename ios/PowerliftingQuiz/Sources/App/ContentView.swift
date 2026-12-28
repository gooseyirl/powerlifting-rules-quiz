import SwiftUI

struct ContentView: View {
    @AppStorage("appTheme") private var theme = AppTheme.system
    @State private var path = NavigationPath()
    @State private var repository = QuizRepository()
    @State private var quizViewModel = QuizViewModel()

    var body: some View {
        NavigationStack(path: $path) {
            HomeView(path: $path)
                .navigationDestination(for: AppRoute.self) { route in
                    switch route {
                    case .quizSetup:
                        QuizSetupView(path: $path)
                    case .quiz:
                        QuizView(path: $path)
                    case .result:
                        ResultView(path: $path)
                    case .review:
                        ReviewView()
                    }
                }
        }
        .environment(repository)
        .environment(quizViewModel)
        .preferredColorScheme(theme.colorScheme)
        .onAppear { repository.loadIfNeeded() }
    }
}
