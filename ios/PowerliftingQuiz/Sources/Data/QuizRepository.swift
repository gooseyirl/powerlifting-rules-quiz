import Foundation

@Observable
final class QuizRepository {
    private(set) var allValidatedQuestions: [QuizQuestion] = []
    /// The question bank's categories that have validated questions, in file order.
    private(set) var categories: [QuizCategory] = []
    /// The categories the player has ticked on the setup screen (remembered).
    var selectedCategoryIDs: Set<String> = [] {
        didSet { UserDefaults.standard.set(Array(selectedCategoryIDs), forKey: Self.selectedKey) }
    }
    private var loaded = false
    private static let selectedKey = "quizCategories"

    func loadIfNeeded() {
        guard !loaded else { return }
        loaded = true

        guard let url = Bundle.main.url(forResource: "questions", withExtension: "json"),
              let data = try? Data(contentsOf: url) else {
            return
        }

        let decoded = try? JSONDecoder().decode(QuestionData.self, from: data)
        allValidatedQuestions = (decoded?.questions ?? []).filter { $0.status == "validated" }
        categories = (decoded?.categories ?? []).filter { c in
            allValidatedQuestions.contains { $0.category == c.id }
        }
        let ids = Set(categories.map(\.id))
        let saved = Set(UserDefaults.standard.stringArray(forKey: Self.selectedKey) ?? []).intersection(ids)
        selectedCategoryIDs = saved.isEmpty ? ids : saved
    }

    /// Validated questions in the ticked categories (all of them if the bank has none).
    var questionsInSelectedCategories: [QuizQuestion] {
        guard !categories.isEmpty else { return allValidatedQuestions }
        return allValidatedQuestions.filter { $0.category.map(selectedCategoryIDs.contains) ?? false }
    }

    func questionCount(in category: QuizCategory) -> Int {
        allValidatedQuestions.filter { $0.category == category.id }.count
    }

    /// Ticks or unticks a category, but never unticks the last one.
    func toggle(_ category: QuizCategory) {
        if selectedCategoryIDs.contains(category.id) {
            guard selectedCategoryIDs.count > 1 else { return }
            selectedCategoryIDs.remove(category.id)
        } else {
            selectedCategoryIDs.insert(category.id)
        }
    }

    func randomQuestions(count: Int) -> [QuizQuestion] {
        #if DEBUG
        // Review demo video (ReviewDemoUITests): a short quiz of the first questions, in order.
        let demo = UserDefaults.standard.integer(forKey: "QuizDemoCount")
        if demo > 0 { return Array(allValidatedQuestions.prefix(demo)) }
        #endif
        return questionsInSelectedCategories.shuffled().prefix(count).map { $0.withShuffledOptions() }
    }

    var availableSections: [String] {
        Array(Set(allValidatedQuestions.map(\.ruleReference.section))).sorted()
    }

    var totalValidated: Int { allValidatedQuestions.count }
}

// MARK: - Private

private struct QuestionData: Codable {
    let version: String
    let lastUpdated: String
    let categories: [QuizCategory]?
    let questions: [QuizQuestion]
}
