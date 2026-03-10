package com.farmenegse.mensefa

import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import com.farmenegse.mensefa.lkjh.FarmManagerGlobalLayoutUtil
import com.farmenegse.mensefa.lkjh.presentation.app.FarmManagerApplication
import com.farmenegse.mensefa.lkjh.presentation.pushhandler.FarmManagerPushHandler
import com.farmenegse.mensefa.lkjh.farmManagerSetupSystemBars
import org.koin.android.ext.android.inject

class FarmManagerActivity : AppCompatActivity() {

    private val farmManagerPushHandler by inject<FarmManagerPushHandler>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        farmManagerSetupSystemBars()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContentView(R.layout.activity_farm_manager)

        val farmManagerRootView = findViewById<View>(android.R.id.content)
        FarmManagerGlobalLayoutUtil().farmManagerAssistActivity(this)
        ViewCompat.setOnApplyWindowInsetsListener(farmManagerRootView) { farmManagerView, farmManagerInsets ->
            val farmManagerSystemBars = farmManagerInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            val farmManagerDisplayCutout = farmManagerInsets.getInsets(WindowInsetsCompat.Type.displayCutout())
            val farmManagerIme = farmManagerInsets.getInsets(WindowInsetsCompat.Type.ime())


            val farmManagerTopPadding = maxOf(farmManagerSystemBars.top, farmManagerDisplayCutout.top)
            val farmManagerLeftPadding = maxOf(farmManagerSystemBars.left, farmManagerDisplayCutout.left)
            val farmManagerRightPadding = maxOf(farmManagerSystemBars.right, farmManagerDisplayCutout.right)
            window.setSoftInputMode(FarmManagerApplication.farmManagerInputMode)

            if (window.attributes.softInputMode == WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN) {
                Log.d(FarmManagerApplication.FARM_MANAGER_MAIN_TAG, "ADJUST PUN")
                val farmManagerBottomInset = maxOf(farmManagerSystemBars.bottom, farmManagerDisplayCutout.bottom)

                farmManagerView.setPadding(farmManagerLeftPadding, farmManagerTopPadding, farmManagerRightPadding, 0)

                farmManagerView.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                    bottomMargin = farmManagerBottomInset
                }
            } else {
                Log.d(FarmManagerApplication.FARM_MANAGER_MAIN_TAG, "ADJUST RESIZE")

                val farmManagerBottomInset = maxOf(farmManagerSystemBars.bottom, farmManagerDisplayCutout.bottom, farmManagerIme.bottom)

                farmManagerView.setPadding(farmManagerLeftPadding, farmManagerTopPadding, farmManagerRightPadding, 0)

                farmManagerView.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                    bottomMargin = farmManagerBottomInset
                }
            }



            WindowInsetsCompat.CONSUMED
        }
        Log.d(FarmManagerApplication.FARM_MANAGER_MAIN_TAG, "Activity onCreate()")
        farmManagerPushHandler.farmManagerHandlePush(intent.extras)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            farmManagerSetupSystemBars()
        }
    }

    override fun onResume() {
        super.onResume()
        farmManagerSetupSystemBars()
    }
}