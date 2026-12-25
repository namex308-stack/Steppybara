package com.example.ui.components

import androidx.annotation.DrawableRes
import com.example.R
import com.example.core.CapyPose

object CapyDrawableMapper {
    @DrawableRes
    fun drawableFor(pose: CapyPose): Int = when (pose) {
        CapyPose.IDLE_STAND -> R.drawable.capy_idle_stand
        CapyPose.IDLE_BIG -> R.drawable.capy_idle_big
        CapyPose.WALK -> R.drawable.capy_walk
        CapyPose.RUN_A -> R.drawable.capy_run_a
        CapyPose.RUN_B -> R.drawable.capy_run_b
        CapyPose.FLEX -> R.drawable.capy_flex
        // Use the crisp 900x900 chill_side artwork instead of the 240x240 sleep_a thumbnail.
        CapyPose.SLEEP_A -> R.drawable.capy_chill_side
        CapyPose.SLEEP_B -> R.drawable.capy_sleep_b
        CapyPose.SHY -> R.drawable.capy_shy
        CapyPose.ORANGE -> R.drawable.capy_orange
        CapyPose.CHILL_SIDE -> R.drawable.capy_chill_side
        CapyPose.LYING_LEAF -> R.drawable.capy_lying_leaf
        CapyPose.PORTRAIT -> R.drawable.capy_portrait
    }
}
