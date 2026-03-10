package com.farmenegse.mensefa.lkjh

import android.app.Activity
import android.graphics.Rect
import android.view.View
import android.widget.FrameLayout
import com.farmenegse.mensefa.lkjh.presentation.app.FarmManagerApplication

class FarmManagerGlobalLayoutUtil {

    private var farmManagerMChildOfContent: View? = null
    private var farmManagerUsableHeightPrevious = 0

    fun farmManagerAssistActivity(activity: Activity) {
        val content = activity.findViewById<FrameLayout>(android.R.id.content)
        farmManagerMChildOfContent = content.getChildAt(0)

        farmManagerMChildOfContent?.viewTreeObserver?.addOnGlobalLayoutListener {
            possiblyResizeChildOfContent(activity)
        }
    }

    private fun possiblyResizeChildOfContent(activity: Activity) {
        val farmManagerUsableHeightNow = farmManagerComputeUsableHeight()
        if (farmManagerUsableHeightNow != farmManagerUsableHeightPrevious) {
            val farmManagerUsableHeightSansKeyboard = farmManagerMChildOfContent?.rootView?.height ?: 0
            val farmManagerHeightDifference = farmManagerUsableHeightSansKeyboard - farmManagerUsableHeightNow

            if (farmManagerHeightDifference > (farmManagerUsableHeightSansKeyboard / 4)) {
                activity.window.setSoftInputMode(FarmManagerApplication.farmManagerInputMode)
            } else {
                activity.window.setSoftInputMode(FarmManagerApplication.farmManagerInputMode)
            }
//            mChildOfContent?.requestLayout()
            farmManagerUsableHeightPrevious = farmManagerUsableHeightNow
        }
    }

    private fun farmManagerComputeUsableHeight(): Int {
        val r = Rect()
        farmManagerMChildOfContent?.getWindowVisibleDisplayFrame(r)
        return r.bottom - r.top  // Visible height без status bar
    }
}