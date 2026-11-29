package com.weave.notebook.ink

import com.google.common.truth.Truth.assertThat
import com.weave.notebook.gesture.GestureArbiter
import org.junit.Test

/**
 * Mode/tool flips must cancel provisional ink; otherwise RawInkPipeline stays DRAWING
 * after arbiter.hardReset and subsequent downs fail.
 */
class PipelineModeCancelTest {

    @Test
    fun arbiterModeFlip_thenPipelineCancel_allowsNewStroke() {
        val pipeline = RawInkPipeline()
        val arbiter = GestureArbiter()
        arbiter.setMode(GestureArbiter.Mode.WRITE)
        assertThat(
            pipeline.onDown(RawInkPipeline.PointerPoint(1, 0f, 0f, 0L))
        ).isTrue()
        assertThat(pipeline.phase).isEqualTo(RawInkPipeline.Phase.DRAWING)

        arbiter.setMode(GestureArbiter.Mode.NAVIGATE)
        pipeline.onCancel()

        assertThat(pipeline.phase).isEqualTo(RawInkPipeline.Phase.IDLE)
        assertThat(
            pipeline.onDown(RawInkPipeline.PointerPoint(2, 1f, 1f, 1L))
        ).isTrue()
    }
}
