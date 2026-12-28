import XCTest

/**
 * The App Review demo video (Guideline 2.1), recorded by
 * `.github/scripts/record_ios_review_demo.sh`. Only the ReviewDemo scheme
 * runs it.
 *
 * Starts on the Home Screen and taps the app icon, so the video shows the
 * launch. The script's hook sets the QuizDemoCount default, so the quiz is
 * the first 2 questions in order. Answers them, shows the results and the
 * review, then Settings. Keep it between 20 and 35 seconds.
 */
final class ReviewDemoUITests: XCTestCase {
    private let app = XCUIApplication()

    func testReviewDemo() throws {
        let springboard = XCUIApplication(bundleIdentifier: "com.apple.springboard")
        XCUIDevice.shared.press(.home)
        // The script starts recording when this file appears.
        if let ready = ProcessInfo.processInfo.environment["DEMO_READY_FILE"] {
            FileManager.default.createFile(atPath: ready, contents: nil)
        }
        pause(1.5)

        // Launch from the Home Screen.
        let icon = springboard.icons["Powerlifting Quiz"]
        for _ in 0..<5 where !icon.isHittable { springboard.swipeLeft() }
        icon.tap()

        let start = app.buttons["Start Quiz"]
        XCTAssert(start.waitForExistence(timeout: 15))
        pause(2.0)
        start.tap()
        pause(1.0)
        app.buttons.containing(NSPredicate(format: "label CONTAINS '10 Questions'")).firstMatch.tap()

        // Two questions: pick an answer, then Next.
        for pick in [0, 1] {
            let next = app.buttons["Next Question"]
            XCTAssert(next.waitForExistence(timeout: 5))
            pause(0.8)
            // The answer rows are the first buttons in the scroll view, in order.
            app.scrollViews.buttons.element(boundBy: pick).tap()
            pause(0.7)
            next.tap()
        }

        // Results, then the review of each answer.
        let review = app.buttons["Review Answers"]
        XCTAssert(review.waitForExistence(timeout: 5))
        pause(2.0)
        review.tap()
        pause(1.5)
        app.swipeUp()
        pause(1.0)
        app.navigationBars.buttons.element(boundBy: 0).tap()
        app.buttons["Back to Home"].tap()

        // Settings.
        let home = app.navigationBars["Home"]
        XCTAssert(home.waitForExistence(timeout: 5))
        pause(0.5)
        home.buttons.firstMatch.tap()
        let done = app.buttons["Done"]
        XCTAssert(done.waitForExistence(timeout: 5))
        pause(1.8)
        done.tap()
    }

    private func pause(_ s: TimeInterval) { Thread.sleep(forTimeInterval: s) }
}
