package com.farmenegse.mensefa.lkjh.presentation.ui.view

import android.content.DialogInterface
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.ValueCallback
import android.widget.FrameLayout
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.farmenegse.mensefa.lkjh.presentation.app.FarmManagerApplication
import com.farmenegse.mensefa.lkjh.presentation.ui.load.FarmManagerLoadFragment
import org.koin.android.ext.android.inject

class FarmManagerV : Fragment(){

    private lateinit var farmManagerPhoto: Uri
    private var farmManagerFilePathFromChrome: ValueCallback<Array<Uri>>? = null

    private val farmManagerTakeFile: ActivityResultLauncher<PickVisualMediaRequest> = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) {
        farmManagerFilePathFromChrome?.onReceiveValue(arrayOf(it ?: Uri.EMPTY))
        farmManagerFilePathFromChrome = null
    }

    private val farmManagerTakePhoto: ActivityResultLauncher<Uri> = registerForActivityResult(ActivityResultContracts.TakePicture()) {
        if (it) {
            farmManagerFilePathFromChrome?.onReceiveValue(arrayOf(farmManagerPhoto))
            farmManagerFilePathFromChrome = null
        } else {
            farmManagerFilePathFromChrome?.onReceiveValue(null)
            farmManagerFilePathFromChrome = null
        }
    }

    private val farmManagerDataStore by activityViewModels<FarmManagerDataStore>()


    private val farmManagerViFun by inject<FarmManagerViFun>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(FarmManagerApplication.FARM_MANAGER_MAIN_TAG, "Fragment onCreate")
        CookieManager.getInstance().setAcceptCookie(true)
        requireActivity().onBackPressedDispatcher.addCallback(this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (farmManagerDataStore.farmManagerView.canGoBack()) {
                        farmManagerDataStore.farmManagerView.goBack()
                        Log.d(FarmManagerApplication.FARM_MANAGER_MAIN_TAG, "WebView can go back")
                    } else if (farmManagerDataStore.farmManagerViList.size > 1) {
                        Log.d(FarmManagerApplication.FARM_MANAGER_MAIN_TAG, "WebView can`t go back")
                        farmManagerDataStore.farmManagerViList.removeAt(farmManagerDataStore.farmManagerViList.lastIndex)
                        Log.d(FarmManagerApplication.FARM_MANAGER_MAIN_TAG, "WebView list size ${farmManagerDataStore.farmManagerViList.size}")
                        farmManagerDataStore.farmManagerView.destroy()
                        val previousWebView = farmManagerDataStore.farmManagerViList.last()
                        farmManagerAttachWebViewToContainer(previousWebView)
                        farmManagerDataStore.farmManagerView = previousWebView
                    }
                }

            })
    }


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        if (farmManagerDataStore.farmManagerIsFirstCreate) {
            farmManagerDataStore.farmManagerIsFirstCreate = false
            farmManagerDataStore.farmManagerContainerView = FrameLayout(requireContext()).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                id = View.generateViewId()
            }
            return farmManagerDataStore.farmManagerContainerView
        } else {
            return farmManagerDataStore.farmManagerContainerView
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d(FarmManagerApplication.FARM_MANAGER_MAIN_TAG, "onViewCreated")
        if (farmManagerDataStore.farmManagerViList.isEmpty()) {
            farmManagerDataStore.farmManagerView = FarmManagerVi(requireContext(), object :
                FarmManagerCallBack {
                override fun farmManagerHandleCreateWebWindowRequest(farmManagerVi: FarmManagerVi) {
                    farmManagerDataStore.farmManagerViList.add(farmManagerVi)
                    Log.d(FarmManagerApplication.FARM_MANAGER_MAIN_TAG, "WebView list size = ${farmManagerDataStore.farmManagerViList.size}")
                    Log.d(FarmManagerApplication.FARM_MANAGER_MAIN_TAG, "CreateWebWindowRequest")
                    farmManagerDataStore.farmManagerView = farmManagerVi
                    farmManagerVi.farmManagerSetFileChooserHandler { callback ->
                        farmManagerHandleFileChooser(callback)
                    }
                    farmManagerAttachWebViewToContainer(farmManagerVi)
                }

            }, farmManagerWindow = requireActivity().window).apply {
                farmManagerSetFileChooserHandler { callback ->
                    farmManagerHandleFileChooser(callback)
                }
            }
            farmManagerDataStore.farmManagerView.farmManagerFLoad(arguments?.getString(
                FarmManagerLoadFragment.FARM_MANAGER_D) ?: "")
//            ejvview.fLoad("www.google.com")
            farmManagerDataStore.farmManagerViList.add(farmManagerDataStore.farmManagerView)
            farmManagerAttachWebViewToContainer(farmManagerDataStore.farmManagerView)
        } else {
            farmManagerDataStore.farmManagerViList.forEach { webView ->
                webView.farmManagerSetFileChooserHandler { callback ->
                    farmManagerHandleFileChooser(callback)
                }
            }
            farmManagerDataStore.farmManagerView = farmManagerDataStore.farmManagerViList.last()

            farmManagerAttachWebViewToContainer(farmManagerDataStore.farmManagerView)
        }
        Log.d(FarmManagerApplication.FARM_MANAGER_MAIN_TAG, "WebView list size = ${farmManagerDataStore.farmManagerViList.size}")
    }

    private fun farmManagerHandleFileChooser(callback: ValueCallback<Array<Uri>>?) {
        Log.d(FarmManagerApplication.FARM_MANAGER_MAIN_TAG, "handleFileChooser called, callback: ${callback != null}")

        farmManagerFilePathFromChrome = callback

        val listItems: Array<out String> = arrayOf("Select from file", "To make a photo")
        val listener = DialogInterface.OnClickListener { _, which ->
            when (which) {
                0 -> {
                    Log.d(FarmManagerApplication.FARM_MANAGER_MAIN_TAG, "Launching file picker")
                    farmManagerTakeFile.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
                1 -> {
                    Log.d(FarmManagerApplication.FARM_MANAGER_MAIN_TAG, "Launching camera")
                    farmManagerPhoto = farmManagerViFun.farmManagerSavePhoto()
                    farmManagerTakePhoto.launch(farmManagerPhoto)
                }
            }
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Choose a method")
            .setItems(listItems, listener)
            .setCancelable(true)
            .setOnCancelListener {
                Log.d(FarmManagerApplication.FARM_MANAGER_MAIN_TAG, "File chooser canceled")
                callback?.onReceiveValue(null)
                farmManagerFilePathFromChrome = null
            }
            .create()
            .show()
    }

    private fun farmManagerAttachWebViewToContainer(w: FarmManagerVi) {
        farmManagerDataStore.farmManagerContainerView.post {
            (w.parent as? ViewGroup)?.removeView(w)
            farmManagerDataStore.farmManagerContainerView.removeAllViews()
            farmManagerDataStore.farmManagerContainerView.addView(w)
        }
    }


}