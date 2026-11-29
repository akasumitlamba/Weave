package com.weave.notebook.gesture

import com.google.common.truth.Truth.assertThat
import org.junit.Before
import org.junit.Test

class GestureArbiterTest {

    private lateinit var arbiter: GestureArbiter

    @Before
    fun setUp() {
        arbiter = GestureArbiter()
    }

    @Test
    fun navigate_neverStartsStroke() {
        arbiter.setMode(GestureArbiter.Mode.NAVIGATE)
        assertThat(arbiter.onDown(t(1, 0f, 0f))).isEqualTo(GestureArbiter.Action.NONE)
        assertThat(arbiter.onMove(listOf(t(1, 1f, 0f)))).isEqualTo(GestureArbiter.Action.PAN)
    }

    @Test
    fun secondTouch_cancelsProvisionalInk() {
        arbiter.setMode(GestureArbiter.Mode.WRITE)
        assertThat(arbiter.onDown(t(1, 0f, 0f))).isEqualTo(GestureArbiter.Action.START_STROKE)
        assertThat(arbiter.onDown(t(2, 10f, 10f))).isEqualTo(GestureArbiter.Action.CANCEL_STROKE)
        assertThat(arbiter.activeStrokePointerId()).isNull()
    }

    @Test
    fun fullLift_resetsSuppressGate() {
        arbiter.setMode(GestureArbiter.Mode.WRITE)
        arbiter.onDown(t(1, 0f, 0f))
        arbiter.onDown(t(2, 10f, 10f))
        arbiter.onUp(1)
        arbiter.onUp(2)
        assertThat(arbiter.onDown(t(3, 0f, 0f))).isEqualTo(GestureArbiter.Action.START_STROKE)
    }

    @Test
    fun pointerReindex_usesIdsNotIndices() {
        arbiter.setMode(GestureArbiter.Mode.WRITE)
        arbiter.onDown(t(5, 0f, 0f))
        assertThat(arbiter.onMove(listOf(t(9, 1f, 1f), t(5, 2f, 2f))))
            .isEqualTo(GestureArbiter.Action.APPEND_STROKE)
        assertThat(arbiter.activeStrokePointerId()).isEqualTo(5)
    }

    @Test
    fun cancel_hardResets() {
        arbiter.setMode(GestureArbiter.Mode.WRITE)
        arbiter.onDown(t(1, 0f, 0f))
        assertThat(arbiter.onCancel()).isEqualTo(GestureArbiter.Action.CANCEL_STROKE)
        assertThat(arbiter.activeStrokePointerId()).isNull()
    }

    @Test
    fun pinchScale_isIncrementalNotCompounding() {
        arbiter.setMode(GestureArbiter.Mode.NAVIGATE)
        arbiter.onDown(t(1, 0f, 0f))
        arbiter.onDown(t(2, 10f, 0f))
        // Move past slop to 20mm span.
        assertThat(arbiter.onMove(listOf(t(1, 0f, 0f), t(2, 20f, 0f))))
            .isEqualTo(GestureArbiter.Action.PINCH)
        val first = arbiter.pinchScaleFactor()
        assertThat(first).isGreaterThan(1f)
        // Hold steady — next factor must be ~1, not the absolute ratio again.
        assertThat(arbiter.onMove(listOf(t(1, 0f, 0f), t(2, 20f, 0f))))
            .isEqualTo(GestureArbiter.Action.PINCH)
        val held = arbiter.pinchScaleFactor()
        assertThat(held).isWithin(0.05f).of(1f)
    }

    @Test
    fun pinchToPan_reseedsLastPanWithoutJump() {
        arbiter.setMode(GestureArbiter.Mode.NAVIGATE)
        arbiter.onDown(t(1, 0f, 0f))
        arbiter.onDown(t(2, 20f, 0f))
        arbiter.onMove(listOf(t(1, 0f, 0f), t(2, 30f, 0f)))
        arbiter.pinchScaleFactor()
        arbiter.onUp(2) // leave finger 1 at 0,0
        assertThat(arbiter.onMove(listOf(t(1, 1f, 0f)))).isEqualTo(GestureArbiter.Action.PAN)
        val (dx, _) = arbiter.panDeltaMm()
        assertThat(dx).isWithin(0.01f).of(1f)
    }

    private fun t(id: Int, x: Float, y: Float) =
        GestureArbiter.Touch(id, x, y, 0L)
}
