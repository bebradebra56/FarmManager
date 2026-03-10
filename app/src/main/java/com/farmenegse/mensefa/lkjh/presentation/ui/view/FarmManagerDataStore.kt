package com.farmenegse.mensefa.lkjh.presentation.ui.view

import android.annotation.SuppressLint
import android.widget.FrameLayout
import androidx.lifecycle.ViewModel

class FarmManagerDataStore : ViewModel(){
    val farmManagerViList: MutableList<FarmManagerVi> = mutableListOf()
    var farmManagerIsFirstCreate = true
    @SuppressLint("StaticFieldLeak")
    lateinit var farmManagerContainerView: FrameLayout
    @SuppressLint("StaticFieldLeak")
    lateinit var farmManagerView: FarmManagerVi

}