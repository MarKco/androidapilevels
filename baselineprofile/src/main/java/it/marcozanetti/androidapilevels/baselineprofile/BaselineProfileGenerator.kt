package it.marcozanetti.androidapilevels.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test

/**
 * Generates the baseline profile for the app. Run with:
 *   ./gradlew :app:generateBaselineProfile
 * (needs a connected emulator/device, API 28+).
 */
class BaselineProfileGenerator {

    @get:Rule
    val rule = BaselineProfileRule()

    @Test
    fun generate() {
        val targetAppId = InstrumentationRegistry.getArguments().getString("targetAppId")
            ?: throw IllegalStateException("targetAppId not passed as instrumentation runner arg")

        rule.collect(
            packageName = targetAppId,
            includeInStartupProfile = true
        ) {
            pressHome()
            startActivityAndWait()
            browseJourney()
        }
    }
}
