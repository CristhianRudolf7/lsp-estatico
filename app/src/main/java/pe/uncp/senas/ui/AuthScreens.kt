package pe.uncp.senas.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SignLanguage
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import pe.uncp.senas.data.repository.AuthRepository
import pe.uncp.senas.data.repository.AuthResult
import pe.uncp.senas.ui.theme.SenasThemeTokens

@Composable
fun LoginScreen(
    authRepository: AuthRepository,
    onGoToRegister: () -> Unit,
    onAuthenticated: () -> Unit,
) {
    val colors = SenasThemeTokens.colors
    var dni by rememberSaveable { mutableStateOf("") }
    val form = rememberPasswordForm("login-form")
    var password by form::password
    var showPassword by rememberSaveable { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(0f to colors.headerGlow, 0.4f to colors.background)
            )
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.accent),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.SignLanguage, null, tint = Color.White, modifier = Modifier.size(34.dp))
            }
            Spacer(Modifier.height(20.dp))
            Text("Bienvenido de nuevo", style = MaterialTheme.typography.headlineLarge, color = colors.text)
            Spacer(Modifier.height(6.dp))
            Text(
                "Inicia sesión con tu DNI y contraseña para recuperar tu racha, historial y progreso.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted,
            )
            Spacer(Modifier.height(24.dp))

            AppCard(Modifier.fillMaxWidth(), padding = 20.dp) {
                OutlinedTextField(
                    value = dni,
                    onValueChange = { input ->
                        dni = input.filter { it.isDigit() }.take(8)
                        error = null
                    },
                    label = { Text("DNI (8 dígitos)") },
                    placeholder = { Text("Ej. 71234567") },
                    leadingIcon = { Icon(Icons.Rounded.Badge, null) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = { Text("${dni.length}/8 dígitos") },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; error = null },
                    label = { Text("Contraseña") },
                    leadingIcon = { Icon(Icons.Rounded.Lock, null) },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (showPassword) "Ocultar contraseña" else "Mostrar contraseña",
                            )
                        }
                    },
                    singleLine = true,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                )

                if (error != null) {
                    Spacer(Modifier.height(12.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.rose.copy(alpha = 0.14f))
                            .padding(12.dp)
                    ) {
                        Text(error!!, style = MaterialTheme.typography.bodyMedium, color = colors.rose)
                    }
                }

                Spacer(Modifier.height(20.dp))
                GradientButton(
                    text = if (loading) "Verificando…" else "Iniciar sesión",
                    enabled = !loading,
                    onClick = {
                        scope.launch {
                            loading = true
                            when (val result = authRepository.login(dni, password)) {
                                is AuthResult.Success -> onAuthenticated()
                                is AuthResult.Error -> error = result.message
                            }
                            loading = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(Modifier.height(18.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("¿Aún no tienes cuenta?", style = MaterialTheme.typography.bodyMedium, color = colors.muted)
                TextButton(onClick = onGoToRegister) {
                    Text("Crear cuenta", color = colors.violet)
                }
            }
        }
    }
}

@Composable
fun RegisterScreen(
    authRepository: AuthRepository,
    onGoToLogin: () -> Unit,
    onRegistered: () -> Unit,
) {
    val colors = SenasThemeTokens.colors
    var fullName by rememberSaveable { mutableStateOf("") }
    var dni by rememberSaveable { mutableStateOf("") }
    val form = rememberPasswordForm("register-form")
    var password by form::password
    var confirmPassword by form::confirmPassword
    var showPassword by rememberSaveable { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(0f to colors.headerGlow, 0.4f to colors.background)
            )
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(colors.accent),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Person, null, tint = Color.White, modifier = Modifier.size(30.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text("Crea tu cuenta", style = MaterialTheme.typography.headlineLarge, color = colors.text)
            Spacer(Modifier.height(6.dp))
            Text(
                "Regístrate con tu DNI para guardar tus lecciones, racha diaria y frases favoritas en tu dispositivo.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted,
            )
            Spacer(Modifier.height(20.dp))

            AppCard(Modifier.fillMaxWidth(), padding = 20.dp) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it.take(60); error = null },
                    label = { Text("Nombre completo") },
                    placeholder = { Text("Ej. María Quispe") },
                    leadingIcon = { Icon(Icons.Rounded.Person, null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = dni,
                    onValueChange = { input ->
                        dni = input.filter { it.isDigit() }.take(8)
                        error = null
                    },
                    label = { Text("DNI (8 dígitos)") },
                    placeholder = { Text("Ej. 71234567") },
                    leadingIcon = { Icon(Icons.Rounded.Badge, null) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = { Text("${dni.length}/8 dígitos") },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; error = null },
                    label = { Text("Contraseña (mín. 6 caracteres)") },
                    leadingIcon = { Icon(Icons.Rounded.Lock, null) },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (showPassword) "Ocultar" else "Mostrar",
                            )
                        }
                    },
                    singleLine = true,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it; error = null },
                    label = { Text("Confirmar contraseña") },
                    leadingIcon = { Icon(Icons.Rounded.Lock, null) },
                    singleLine = true,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                )

                if (error != null) {
                    Spacer(Modifier.height(12.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.rose.copy(alpha = 0.14f))
                            .padding(12.dp)
                    ) {
                        Text(error!!, style = MaterialTheme.typography.bodyMedium, color = colors.rose)
                    }
                }

                Spacer(Modifier.height(20.dp))
                GradientButton(
                    text = if (loading) "Creando cuenta…" else "Registrarme",
                    enabled = !loading,
                    onClick = {
                        scope.launch {
                            loading = true
                            when (val result = authRepository.register(fullName, dni, password, confirmPassword)) {
                                is AuthResult.Success -> onRegistered()
                                is AuthResult.Error -> error = result.message
                            }
                            loading = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(Modifier.height(14.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("¿Ya tienes una cuenta?", style = MaterialTheme.typography.bodyMedium, color = colors.muted)
                TextButton(onClick = onGoToLogin) {
                    Text("Iniciar sesión", color = colors.violet)
                }
            }
        }
    }
}

/**
 * Typed passwords live in a ViewModel: they survive configuration changes (rotation, theme,
 * font size) but are never written to the saved-instance-state bundle. They are cleared when
 * the form really leaves the screen.
 */
class PasswordFormState : ViewModel() {
    var password by mutableStateOf("")
    var confirmPassword by mutableStateOf("")

    fun clear() {
        password = ""
        confirmPassword = ""
    }
}

@Composable
private fun rememberPasswordForm(key: String): PasswordFormState {
    val form: PasswordFormState = viewModel(key = key)
    val activity = LocalContext.current.findActivity()
    DisposableEffect(form) {
        onDispose {
            if (activity?.isChangingConfigurations != true) form.clear()
        }
    }
    return form
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
