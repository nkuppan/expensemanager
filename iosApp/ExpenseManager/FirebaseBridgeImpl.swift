import FirebaseAnalytics
import FirebaseCore
import FirebaseCrashlytics
import FirebaseRemoteConfig
import Shared

/// The Firebase iOS SDK for the shared Kotlin code (OpenSpec change add-ios-firebase). Kotlin has
/// already dropped money-like analytics parameters (AnalyticsPrivacy) before calls get here.
final class FirebaseBridgeImpl: NSObject, FirebaseBridge {

    /// Configures Firebase and returns the bridge, or nil when the app has no
    /// GoogleService-Info.plist (a local build without it): then nothing is sent.
    static func configure() -> FirebaseBridgeImpl? {
        guard Bundle.main.path(forResource: "GoogleService-Info", ofType: "plist") != nil else { return nil }
        FirebaseApp.configure()
        // The links and the feedback address, with Android's keys; the built-in values are used
        // until the first fetch succeeds.
        RemoteConfig.remoteConfig().fetchAndActivate { _, _ in }
        return FirebaseBridgeImpl()
    }

    func logEvent(name: String, params: [String: String]) {
        Analytics.logEvent(name, parameters: params)
    }

    func setUserProperty(name: String, value: String?) {
        Analytics.setUserProperty(value, forName: name)
    }

    func remoteConfigString(key: String) -> String {
        RemoteConfig.remoteConfig().configValue(forKey: key).stringValue
    }

    func didCrashOnPreviousExecution() -> Bool {
        Crashlytics.crashlytics().didCrashDuringPreviousExecution()
    }
}
