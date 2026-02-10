package com.nuwa.mesh.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.composable
import com.nuwa.mesh.data.IdentityDataStore
import com.nuwa.mesh.ui.screens.home.ContactQrScreen
import com.nuwa.mesh.ui.screens.home.HomeScreen
import com.nuwa.mesh.ui.screens.home.NetworkInitScreen
import com.nuwa.mesh.ui.screens.splash.SplashScreen
import com.nuwa.mesh.ui.screens.identity.IdentitySetupScreen
import com.nuwa.mesh.ui.screens.premissions.PermissionsScreen
import kotlinx.coroutines.launch

object Routes {
    const val SPLASH = "splash"
    const val PERMISSIONS = "permissions"
    const val IDENTITY = "identity"
    const val NETWORK_INIT = "network_init"
    const val HOME = "home"
    const val CONTACT_QR = "contact_qr"
}

@Composable
fun NUWANavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            val context = LocalContext.current
            val identityStore = remember { IdentityDataStore(context) }

            val identity by identityStore.identityFlow.collectAsState(initial = null)
            val permissionsDone by identityStore.permissionsDoneFlow().collectAsState(initial = false)

            SplashScreen(
                onFinished = {
                    when {
                        identity == null -> {
                            navController.navigate(Routes.IDENTITY) {
                                popUpTo(Routes.SPLASH) { inclusive = true }
                            }
                        }
                        !permissionsDone -> {
                            navController.navigate(Routes.PERMISSIONS) {
                                popUpTo(Routes.SPLASH) { inclusive = true }
                            }
                        }
                        else -> {
                            navController.navigate(Routes.NETWORK_INIT) {
                                popUpTo(Routes.SPLASH) { inclusive = true }
                            }
                        }
                    }
                }
            )
        }

        composable(Routes.PERMISSIONS) {
            val context = LocalContext.current
            val identityStore = remember { IdentityDataStore(context) }
            val scope = rememberCoroutineScope()

            PermissionsScreen(
                onContinue = {
                    scope.launch {
                        identityStore.setLimitedMode(false)
                        identityStore.setPermissionsDone()
                        navController.navigate(Routes.NETWORK_INIT) {
                            popUpTo(Routes.PERMISSIONS) { inclusive = true }
                        }
                    }
                },
                onLimited = {
                    scope.launch {
                        identityStore.setLimitedMode(true)
                        identityStore.setPermissionsDone()
                        navController.navigate(Routes.NETWORK_INIT) {
                            popUpTo(Routes.PERMISSIONS) { inclusive = true }
                        }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.NETWORK_INIT) {
            NetworkInitScreen(
                onContinue = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.NETWORK_INIT) { inclusive = true }
                    }
                },
                onGoToPermissions = {
                    navController.navigate(Routes.PERMISSIONS) {
                        popUpTo(Routes.NETWORK_INIT) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.IDENTITY) {
            val context = LocalContext.current
            val identityStore = remember { IdentityDataStore(context) }
            val scope = rememberCoroutineScope()

            IdentitySetupScreen(
                onGenerate = { name, sos ->
                    scope.launch {
                        identityStore.createIdentity(name, sos)
                        navController.navigate(Routes.PERMISSIONS) {
                            popUpTo(Routes.IDENTITY) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                onNavigateToQr = {
                    navController.navigate(Routes.CONTACT_QR)
                },
                onNavigateToPermissions = {
                    navController.navigate(Routes.PERMISSIONS)
                }
            )
        }

        composable(Routes.CONTACT_QR) {
            ContactQrScreen(onBack = {
                navController.popBackStack()
            })
        }
    }
}