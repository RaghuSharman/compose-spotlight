package io.github.raghusharman.composespotlight

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember

@Stable
class SpotlightState(
    initialVisible: Boolean = true
) {

    private val targetsMap = mutableStateMapOf<String, SpotlightTarget>()

    private var currentIndexState = mutableIntStateOf(0)

    private var isCompletedState = mutableStateOf(!initialVisible)

    private var isStartedState = mutableStateOf(initialVisible)

    val currentIndex: Int
        get() = currentIndexState.intValue

    val targets: List<SpotlightTarget>
        get() = targetsMap.values.sortedBy { it.order }

    val currentTarget: SpotlightTarget?
        get() {
            if (!isStarted || isCompleted) return null
            return targets.getOrNull(currentIndex)
        }

    val isStarted: Boolean
        get() = isStartedState.value

    val isCompleted: Boolean
        get() = isCompletedState.value

    val isVisible: Boolean
        get() = isStarted && !isCompleted && targets.isNotEmpty() && currentTarget != null

    fun registerTarget(target: SpotlightTarget) {
        val existingTarget = targetsMap[target.key]

        if (existingTarget != target) {
            targetsMap[target.key] = target
        }
    }

    fun unregisterTarget(key: String) {
        targetsMap.remove(key)

        if (currentIndex >= targets.size) {
            currentIndexState.intValue = targets.lastIndex.coerceAtLeast(0)
        }
    }

    fun start() {
        isStartedState.value = true
        isCompletedState.value = false

        if (currentIndex >= targets.size) {
            currentIndexState.intValue = 0
        }
    }

    fun next() {
        if (!isVisible) return

        if (currentIndex < targets.lastIndex) {
            currentIndexState.intValue += 1
        } else {
            complete()
        }
    }

    fun previous() {
        if (!isVisible) return

        if (currentIndex > 0) {
            currentIndexState.intValue -= 1
        }
    }

    fun skip() {
        complete()
    }

    fun complete() {
        isCompletedState.value = true
    }

    fun reset() {
        currentIndexState.intValue = 0
        isStartedState.value = true
        isCompletedState.value = false
    }

    fun hide() {
        isStartedState.value = false
    }

    fun isLastTarget(): Boolean {
        return currentIndex == targets.lastIndex
    }
}

@Composable
fun rememberSpotlightState(
    initialVisible: Boolean = true
): SpotlightState {
    return remember {
        SpotlightState(
            initialVisible = initialVisible
        )
    }
}