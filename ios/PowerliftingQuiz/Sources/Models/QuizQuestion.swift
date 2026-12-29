import Foundation

struct QuizQuestion: Codable, Identifiable {
    let id: Int
    let question: String
    let options: [String]
    let correctAnswerIndex: Int
    let ruleReference: RuleReference
    /// The id of the `QuizCategory` (group of rulebook sections) it belongs to.
    let category: String?
    let explanation: String?
    let ruleQuote: String?
    let status: String
    /// The last option ("All of the above") stays last when the options are shuffled.
    let pinLast: Bool?

    init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        id = try container.decode(Int.self, forKey: .id)
        question = try container.decode(String.self, forKey: .question)
        options = try container.decode([String].self, forKey: .options)
        correctAnswerIndex = try container.decode(Int.self, forKey: .correctAnswerIndex)
        ruleReference = try container.decode(RuleReference.self, forKey: .ruleReference)
        category = try container.decodeIfPresent(String.self, forKey: .category)
        explanation = try container.decodeIfPresent(String.self, forKey: .explanation)
        ruleQuote = try container.decodeIfPresent(String.self, forKey: .ruleQuote)
        status = (try container.decodeIfPresent(String.self, forKey: .status)) ?? "pending"
        pinLast = try container.decodeIfPresent(Bool.self, forKey: .pinLast)
    }

    private init(copying q: QuizQuestion, options: [String], correctAnswerIndex: Int) {
        id = q.id
        question = q.question
        self.options = options
        self.correctAnswerIndex = correctAnswerIndex
        ruleReference = q.ruleReference
        category = q.category
        explanation = q.explanation
        ruleQuote = q.ruleQuote
        status = q.status
        pinLast = q.pinLast
    }

    /// A copy with the options in random order and `correctAnswerIndex` moved to
    /// match. questions.json mostly lists the right answer first, so a quiz must
    /// never show the options in file order (the website shuffles them too).
    func withShuffledOptions<G: RandomNumberGenerator>(using rng: inout G) -> QuizQuestion {
        var order = Array(options.indices)
        if pinLast == true, let last = order.popLast() {
            order.shuffle(using: &rng)
            order.append(last)
        } else {
            order.shuffle(using: &rng)
        }
        return QuizQuestion(
            copying: self,
            options: order.map { options[$0] },
            correctAnswerIndex: order.firstIndex(of: correctAnswerIndex) ?? 0
        )
    }

    func withShuffledOptions() -> QuizQuestion {
        var rng = SystemRandomNumberGenerator()
        return withShuffledOptions(using: &rng)
    }
}

/// A topic the player can include or leave out: a group of rulebook sections.
struct QuizCategory: Codable, Identifiable, Hashable {
    let id: String
    let name: String
    let sections: [String]?
}

struct RuleReference: Codable {
    let section: String
    let subsection: String?
    let ruleNumber: String
    let pageNumber: Int?

    var fullReference: String {
        var parts = ["Section \(section)"]
        if let sub = subsection { parts.append(sub) }
        parts.append("Rule \(ruleNumber)")
        if let page = pageNumber { parts.append("(Page \(page))") }
        return parts.joined(separator: " - ")
    }
}
