package com.farmenegse.mensefa.lkjh.presentation.ui.load

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.farmenegse.mensefa.MainActivity
import com.farmenegse.mensefa.R
import com.farmenegse.mensefa.databinding.FragmentLoadFarmManagerBinding
import com.farmenegse.mensefa.lkjh.data.shar.FarmManagerSharedPreference
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel


class FarmManagerLoadFragment : Fragment(R.layout.fragment_load_farm_manager) {
    private lateinit var farmManagerLoadBinding: FragmentLoadFarmManagerBinding

    private val farmManagerLoadViewModel by viewModel<FarmManagerLoadViewModel>()

    private val farmManagerSharedPreference by inject<FarmManagerSharedPreference>()

    private var farmManagerUrl = ""

    private val farmManagerRequestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        farmManagerSharedPreference.farmManagerNotificationState = 2
        farmManagerNavigateToSuccess(farmManagerUrl)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        farmManagerLoadBinding = FragmentLoadFarmManagerBinding.bind(view)

        farmManagerLoadBinding.farmManagerGrandButton.setOnClickListener {
            val farmManagerPermission = Manifest.permission.POST_NOTIFICATIONS
            farmManagerRequestNotificationPermission.launch(farmManagerPermission)
        }

        farmManagerLoadBinding.farmManagerSkipButton.setOnClickListener {
            farmManagerSharedPreference.farmManagerNotificationState = 1
            farmManagerSharedPreference.farmManagerNotificationRequest =
                (System.currentTimeMillis() / 1000) + 259200
            farmManagerNavigateToSuccess(farmManagerUrl)
        }

        lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                farmManagerLoadViewModel.farmManagerHomeScreenState.collect {
                    when (it) {
                        is FarmManagerLoadViewModel.FarmManagerHomeScreenState.FarmManagerLoading -> {

                        }

                        is FarmManagerLoadViewModel.FarmManagerHomeScreenState.FarmManagerError -> {
                            requireActivity().startActivity(
                                Intent(
                                    requireContext(),
                                    MainActivity::class.java
                                )
                            )
                            requireActivity().finish()
                        }

                        is FarmManagerLoadViewModel.FarmManagerHomeScreenState.FarmManagerSuccess -> {
                            if (Build.VERSION.SDK_INT > Build.VERSION_CODES.S_V2) {
                                val farmManagerNotificationState = farmManagerSharedPreference.farmManagerNotificationState
                                when (farmManagerNotificationState) {
                                    0 -> {
                                        farmManagerLoadBinding.farmManagerNotiGroup.visibility = View.VISIBLE
                                        farmManagerLoadBinding.farmManagerLoadingGroup.visibility = View.GONE
                                        farmManagerUrl = it.data
                                    }
                                    1 -> {
                                        if (System.currentTimeMillis() / 1000 > farmManagerSharedPreference.farmManagerNotificationRequest) {
                                            farmManagerLoadBinding.farmManagerNotiGroup.visibility = View.VISIBLE
                                            farmManagerLoadBinding.farmManagerLoadingGroup.visibility = View.GONE
                                            farmManagerUrl = it.data
                                        } else {
                                            farmManagerNavigateToSuccess(it.data)
                                        }
                                    }
                                    2 -> {
                                        farmManagerNavigateToSuccess(it.data)
                                    }
                                }
                            } else {
                                farmManagerNavigateToSuccess(it.data)
                            }
                        }

                        FarmManagerLoadViewModel.FarmManagerHomeScreenState.FarmManagerNotInternet -> {
                            farmManagerLoadBinding.farmManagerStateGroup.visibility = View.VISIBLE
                            farmManagerLoadBinding.farmManagerLoadingGroup.visibility = View.GONE
                        }
                    }
                }
            }
        }
    }


    private fun farmManagerNavigateToSuccess(data: String) {
        findNavController().navigate(
            R.id.action_farmManagerLoadFragment_to_farmManagerV,
            bundleOf(FARM_MANAGER_D to data)
        )
    }

    companion object {
        const val FARM_MANAGER_D = "farmManagerData"
    }
}