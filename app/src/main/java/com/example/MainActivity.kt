package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.auth.attemptAutoSignIn
import com.example.core.auth.signOutUser
import com.example.data.model.AppRole
import com.example.data.model.UiState
import com.example.data.repository.ClinicFoundationRepository
import com.example.data.repository.DoctorRepository
import com.example.data.repository.ParentRepository
import com.example.data.repository.SecretaryRepository
import com.example.ui.doctor.DoctorShell
import com.example.ui.doctor.DoctorViewModel
import com.example.ui.foundation.AuthScreen
import com.example.ui.foundation.FoundationViewModel
import com.example.ui.foundation.RolePickerScreen
import com.example.ui.parent.ParentShell
import com.example.ui.parent.ParentViewModel
import com.example.ui.secretary.SecretaryShell
import com.example.ui.secretary.SecretaryViewModel
import com.example.ui.theme.KoodakYarTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        setContent {
            KoodakYarTheme {
                KoodakYarRoot()
            }
        }
    }
}

@Composable
private fun KoodakYarRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var credentialManager by remember { mutableStateOf<CredentialManager?>(null) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var checkedAutoLogin by remember { mutableStateOf(currentUser != null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        val cm = CredentialManager.create(context)
        credentialManager = cm
        if (currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = cm,
                onAuthSuccess = {
                    currentUser = Firebase.auth.currentUser
                    checkedAutoLogin = true
                },
                onUnauthenticated = { checkedAutoLogin = true },
                scope = scope,
            )
        }
    }

    if (!checkedAutoLogin) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CircularProgressIndicator()
                Spacer(Modifier.height(12.dp))
                Text("در حال بارگذاری کودک‌یار...")
            }
        }
        return
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        val uid = user.uid
        val email = user.email
        val repository = remember(context.applicationContext) {
            ClinicFoundationRepository(context.applicationContext)
        }
        key(uid) {
            val vm: FoundationViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer { FoundationViewModel(uid, email, repository) }
                },
            )
            AuthenticatedFoundationHost(
                uid = uid,
                userEmail = email,
                vm = vm,
                onSignOut = {
                    val cm = credentialManager ?: CredentialManager.create(context).also { credentialManager = it }
                    signOutUser(cm, scope) {
                        currentUser = null
                    }
                },
            )
        }
    }
}

@Composable
private fun AuthenticatedFoundationHost(
    uid: String,
    userEmail: String?,
    vm: FoundationViewModel,
    onSignOut: () -> Unit,
) {
    val context = LocalContext.current
    val roleState by vm.roleState.collectAsStateWithLifecycle()
    val isSwitching by vm.isSwitchingRole.collectAsStateWithLifecycle()
    val actionMessage by vm.actionMessage.collectAsStateWithLifecycle()
    val showOverlay by vm.showRolePickerOverlay.collectAsStateWithLifecycle()
    val roleSessionId by vm.roleSessionId.collectAsStateWithLifecycle()

    when (val rs = roleState) {
        UiState.Loading -> {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(12.dp))
                    Text("در حال بررسی نقش کاربری در پایگاه‌داده...")
                }
            }
        }

        is UiState.Error -> {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(rs.messageFa, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onSignOut) { Text("خروج و ورود مجدد") }
                }
            }
        }

        is UiState.Success -> {
            val profile = rs.data
            val activeRole = profile?.parsedRole

            if (activeRole == null || showOverlay || isSwitching) {
                RolePickerScreen(
                    userEmail = userEmail,
                    currentRole = activeRole,
                    isBusy = isSwitching,
                    errorMessage = actionMessage,
                    canCancel = activeRole != null && !isSwitching,
                    onSelectRole = { role -> vm.selectRole(role) },
                    onCancel = { vm.closeRolePicker() },
                    onSignOut = onSignOut,
                )
            } else if (activeRole == AppRole.PARENT) {
                val parentRepo = remember(context.applicationContext) {
                    ParentRepository(context.applicationContext)
                }
                val parentName = profile.displayName.ifBlank { activeRole.labelFa }
                val parentVm: ParentViewModel = viewModel(
                    key = "parent_${uid}_$roleSessionId",
                    factory = viewModelFactory {
                        initializer { ParentViewModel(uid, parentName, parentRepo) }
                    },
                )
                LaunchedEffect(activeRole, isSwitching) {
                    if (!isSwitching) vm.ensureSeeded(activeRole)
                }
                ParentShell(
                    parentName = parentName,
                    vm = parentVm,
                    onSwitchRole = { vm.openRolePicker() },
                    onSignOut = onSignOut,
                )
            } else if (activeRole == AppRole.DOCTOR) {
                val doctorRepo = remember(context.applicationContext) {
                    DoctorRepository(context.applicationContext)
                }
                val doctorName = profile.displayName.ifBlank { activeRole.labelFa }
                val doctorVm: DoctorViewModel = viewModel(
                    key = "doctor_${uid}_$roleSessionId",
                    factory = viewModelFactory {
                        initializer { DoctorViewModel(uid, doctorRepo) }
                    },
                )
                LaunchedEffect(activeRole, isSwitching) {
                    if (!isSwitching) vm.ensureSeeded(activeRole)
                }
                DoctorShell(
                    doctorName = doctorName,
                    vm = doctorVm,
                    onSwitchRole = { vm.openRolePicker() },
                    onSignOut = onSignOut,
                )
            } else {
                val secretaryRepo = remember(context.applicationContext) {
                    SecretaryRepository(context.applicationContext)
                }
                val secretaryName = profile.displayName.ifBlank { activeRole.labelFa }
                val secretaryVm: SecretaryViewModel = viewModel(
                    key = "secretary_${uid}_$roleSessionId",
                    factory = viewModelFactory {
                        initializer { SecretaryViewModel(uid, secretaryRepo) }
                    },
                )
                LaunchedEffect(activeRole, isSwitching) {
                    if (!isSwitching) vm.ensureSeeded(activeRole)
                }
                SecretaryShell(
                    secretaryName = secretaryName,
                    vm = secretaryVm,
                    onSwitchRole = { vm.openRolePicker() },
                    onSignOut = onSignOut,
                )
            }
        }
    }
}
