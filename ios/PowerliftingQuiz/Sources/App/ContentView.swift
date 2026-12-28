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
        .preferredColorScheme(demoColorScheme ?? theme.colorScheme)
        .onAppear {
            repository.loadIfNeeded()
            applyDemo()
        }
    }

    private var demoColorScheme: ColorScheme? {
        #if DEBUG
        if let scene = Demo.scene { return scene == "dark" ? .dark : .light }
        #endif
        return nil
    }

    /// Debug builds only: `-PQDemo <scene>` opens a fixed screen for the
    /// screenshot workflows (home setup quiz result review settings dark).
    private func applyDemo() {
        #if DEBUG
        guard let scene = Demo.scene else { return }
        let questions = Demo.questions(from: repository.allValidatedQuestions)
        switch scene {
        case "setup":
            path.append(AppRoute.quizSetup)
        case "quiz", "dark":
            quizViewModel.startQuiz(questions: questions)
            quizViewModel.selectAnswer(questions.first?.correctAnswerIndex ?? 0)
            path.append(AppRoute.quiz)
        case "result", "review":
            quizViewModel.startQuiz(questions: questions)
            Demo.answerAll(quizViewModel, questions: questions)
            path.append(AppRoute.result)
            if scene == "review" { path.append(AppRoute.review) }
        default:
            break
        }
        #endif
    }
}

#if DEBUG
/// Fixed screens for the screenshot workflows. Debug builds only.
enum Demo {
    static let scene: String? = {
        let args = ProcessInfo.processInfo.arguments
        guard let i = args.firstIndex(of: "-PQDemo"), i + 1 < args.count else { return nil }
        return args[i + 1]
    }()

    /// The same 10 questions every time: a fixed shuffle of the question bank.
    static func questions(from all: [QuizQuestion]) -> [QuizQuestion] {
        var rng = SeededGenerator(seed: 20261228)
        return Array(all.sorted { $0.id < $1.id }.shuffled(using: &rng).prefix(10))
    }

    /// Answers every question, getting two wrong, so the score is 80%.
    static func answerAll(_ quiz: QuizViewModel, questions: [QuizQuestion]) {
        for (n, q) in questions.enumerated() {
            let wrong = n == 3 || n == 7
            quiz.selectAnswer(wrong ? (q.correctAnswerIndex + 1) % q.options.count : q.correctAnswerIndex)
            quiz.submitAnswer()
        }
    }

    /// SplitMix64, so the shuffle is the same on every run.
    struct SeededGenerator: RandomNumberGenerator {
        var state: UInt64
        init(seed: UInt64) { state = seed }
        mutating func next() -> UInt64 {
            state &+= 0x9E3779B97F4A7C15
            var z = state
            z = (z ^ (z >> 30)) &* 0xBF58476D1CE4E5B9
            z = (z ^ (z >> 27)) &* 0x94D049BB133111EB
            return z ^ (z >> 31)
        }
    }
}
#endif
