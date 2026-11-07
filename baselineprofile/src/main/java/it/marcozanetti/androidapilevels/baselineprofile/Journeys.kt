package it.marcozanetti.androidapilevels.baselineprofile

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.Until

private const val LIST_TAG = "api_list"
private const val TIMEOUT = 5_000L

/** Waits until the main list is on screen: the app is "fully drawn" for our purposes. */
fun MacrobenchmarkScope.waitForList() {
    device.wait(Until.hasObject(By.res(LIST_TAG)), TIMEOUT)
}

/**
 * Typical user journey: scroll the list, open the first item's detail sheet,
 * dismiss it, then use the search field. Covers the code paths worth precompiling.
 */
fun MacrobenchmarkScope.browseJourney() {
    waitForList()
    // Let the first network refresh settle so the tree stops changing under us
    device.waitForIdle()
    Thread.sleep(2_000)

    // Scroll down and back up. The list node is looked up again for every gesture
    // because Compose recomposes it (e.g. when the network refresh completes).
    repeat(2) { withList { it.fling(Direction.DOWN) } }
    device.waitForIdle()
    repeat(2) { withList { it.fling(Direction.UP) } }
    device.waitForIdle()

    // Filter chips
    clickTag("filter_supported")
    clickTag("filter_all")

    // Detail sheet
    clickTag("api_item")
    device.wait(Until.hasObject(By.res("detail_sheet")), TIMEOUT)
    device.pressBack()
    device.waitForIdle()

    // Search
    clickTag("search_button")
    device.wait(Until.hasObject(By.res("search_field")), TIMEOUT)
    retryOnStale { device.findObject(By.res("search_field"))?.text = "Pie" }
    device.waitForIdle()
    device.pressBack()
    device.waitForIdle()
}

private fun MacrobenchmarkScope.withList(block: (androidx.test.uiautomator.UiObject2) -> Unit) =
    retryOnStale {
        device.findObject(By.res(LIST_TAG))?.let {
            it.setGestureMargin(device.displayWidth / 5)
            block(it)
        }
    }

private fun MacrobenchmarkScope.clickTag(tag: String) {
    retryOnStale { device.findObject(By.res(tag))?.click() }
    device.waitForIdle()
}

private fun retryOnStale(times: Int = 3, block: () -> Unit) {
    repeat(times) {
        try {
            block()
            return
        } catch (e: androidx.test.uiautomator.StaleObjectException) {
            // node was recomposed: look it up again and retry
        }
    }
}
