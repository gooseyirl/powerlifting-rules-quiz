import XCTest
@testable import PowerliftingQuiz

final class QuizQuestionTests: XCTestCase {

    // MARK: - RuleReference

    func testFullReferenceAllFields() {
        let ref = RuleReference(section: "Equipment", subsection: "Bars", ruleNumber: "a.3", pageNumber: 8)
        XCTAssertEqual(ref.fullReference, "Section Equipment - Bars - Rule a.3 - (Page 8)")
    }

    func testFullReferenceNoSubsectionNoPage() {
        let ref = RuleReference(section: "Equipment", subsection: nil, ruleNumber: "a.3", pageNumber: nil)
        XCTAssertEqual(ref.fullReference, "Section Equipment - Rule a.3")
    }

    // MARK: - QuizResult

    func testScorePercentage() {
        let result = makeResult(total: 10, correct: 7)
        XCTAssertEqual(result.scorePercentage, 70)
    }

    func testScorePercentageZeroTotal() {
        let result = makeResult(total: 0, correct: 0)
        XCTAssertEqual(result.scorePercentage, 0)
    }

    func testPassedAt70Percent() {
        XCTAssertTrue(makeResult(total: 10, correct: 7).passed)
    }

    func testFailedBelow70Percent() {
        XCTAssertFalse(makeResult(total: 10, correct: 6).passed)
    }

    // MARK: - JSON decoding

    func testDecodeMinimalQuestion() throws {
        let json = """
        {
          "id": 1,
          "question": "Test?",
          "options": ["A", "B", "C", "D"],
          "correctAnswerIndex": 0,
          "ruleReference": {
            "section": "General",
            "ruleNumber": "1.1"
          }
        }
        """.data(using: .utf8)!

        let q = try JSONDecoder().decode(QuizQuestion.self, from: json)
        XCTAssertEqual(q.id, 1)
        XCTAssertEqual(q.correctAnswerIndex, 0)
        XCTAssertNil(q.explanation)
        XCTAssertNil(q.ruleReference.subsection)
        XCTAssertEqual(q.status, "pending")
    }

    func testDecodeFullQuestion() throws {
        let json = """
        {
          "id": 42,
          "question": "Diameter?",
          "options": ["26-27mm", "28-29mm", "30-31mm", "32-33mm"],
          "correctAnswerIndex": 1,
          "ruleReference": {
            "section": "Equipment",
            "subsection": "Bars and Discs",
            "ruleNumber": "a.3",
            "pageNumber": 8
          },
          "explanation": "Must be 28–29mm.",
          "ruleQuote": "\\"Some quote\\"",
          "status": "validated"
        }
        """.data(using: .utf8)!

        let q = try JSONDecoder().decode(QuizQuestion.self, from: json)
        XCTAssertEqual(q.id, 42)
        XCTAssertEqual(q.status, "validated")
        XCTAssertEqual(q.ruleReference.pageNumber, 8)
        XCTAssertNotNil(q.ruleQuote)
    }

    // MARK: - Helpers

    func testBundledQuestionsAllHaveACategory() {
        let repository = QuizRepository()
        repository.loadIfNeeded()
        XCTAssertEqual(repository.categories.count, 4)
        let ids = Set(repository.categories.map(\.id))
        for q in repository.allValidatedQuestions {
            XCTAssertTrue(q.category.map(ids.contains) ?? false, "question \(q.id) has category \(q.category ?? "none")")
        }
    }

    func testQuizOnlyDrawsFromTicked() {
        let repository = QuizRepository()
        repository.loadIfNeeded()
        let all = repository.selectedCategoryIDs
        defer { repository.selectedCategoryIDs = all }
        repository.selectedCategoryIDs = ["lifting-rules"]
        let quiz = repository.randomQuestions(count: 50)
        XCTAssertFalse(quiz.isEmpty)
        XCTAssertTrue(quiz.allSatisfy { $0.category == "lifting-rules" })
        // the last ticked category can't be unticked
        repository.toggle(repository.categories.first { $0.id == "lifting-rules" }!)
        XCTAssertEqual(repository.selectedCategoryIDs, ["lifting-rules"])
    }

    func testShuffledOptionsKeepTheRightAnswer() {
        let repository = QuizRepository()
        repository.loadIfNeeded()
        for q in repository.allValidatedQuestions {
            for _ in 0..<20 {
                let s = q.withShuffledOptions()
                XCTAssertEqual(Set(q.options), Set(s.options))
                XCTAssertEqual(q.options[q.correctAnswerIndex], s.options[s.correctAnswerIndex], "question \(q.id)")
                if q.pinLast == true { XCTAssertEqual(q.options.last, s.options.last) }
            }
        }
    }

    private func makeResult(total: Int, correct: Int) -> QuizResult {
        QuizResult(
            totalQuestions: total,
            correctAnswers: correct,
            incorrectAnswers: total - correct,
            answeredQuestions: []
        )
    }
}
