package com.planner.daily

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.planner.daily.ui.components.UserAgreementDialog
import com.planner.daily.ui.navigation.MainNavigation
import com.planner.daily.ui.theme.PlannerTheme
import com.planner.daily.ui.viewmodel.PlannerViewModel

class MainActivity : ComponentActivity() {
    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)

        val app = application as PlannerApplication
        setContent {
            val vm: PlannerViewModel = viewModel(factory = PlannerViewModel.Factory(app.repository, app.preferences, app.reminderScheduler, app.dataExporter, app))
            val theme by vm.themeMode.collectAsState()
            val agreed by vm.agreementAccepted.collectAsState()
            PlannerTheme(theme) {
                if (!agreed) UserAgreementDialog(onAccept = vm::acceptAgreement, onDecline = { finish() })
                else MainNavigation(vm)
            }
        }
    }
}
