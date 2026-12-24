package com.swmansion.rnscreens.bottomsheet

import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.coordinatorlayout.widget.CoordinatorLayout
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.swmansion.rnscreens.Screen

/**
 * BottomSheetBehavior only yields to a scrolling child it cached during its own layout pass. When it
 * has no such child, it takes every downward drag, so a list in the sheet can't scroll back up.
 * This leaves a gesture to the content whenever the content under the finger can still scroll up.
 */
internal class FormSheetBehavior : BottomSheetBehavior<Screen>() {
    private var isGestureOwnedByContent = false

    override fun onInterceptTouchEvent(
        parent: CoordinatorLayout,
        child: Screen,
        event: MotionEvent,
    ): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_DOWN) {
            isGestureOwnedByContent = canScrollUpAt(parent, child, event.x.toInt(), event.y.toInt())
        }
        return !isGestureOwnedByContent && super.onInterceptTouchEvent(parent, child, event)
    }

    override fun onTouchEvent(
        parent: CoordinatorLayout,
        child: Screen,
        event: MotionEvent,
    ): Boolean = !isGestureOwnedByContent && super.onTouchEvent(parent, child, event)

    private fun canScrollUpAt(
        parent: CoordinatorLayout,
        view: View,
        x: Int,
        y: Int,
    ): Boolean {
        if (view.visibility != View.VISIBLE) {
            return false
        }
        if (view.canScrollVertically(-1) && parent.isPointInChildBounds(view, x, y)) {
            return true
        }
        return view is ViewGroup && (0 until view.childCount).any { canScrollUpAt(parent, view.getChildAt(it), x, y) }
    }
}
