package com.transneft.app.feature.auth.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AuthScreen(
    mode: AuthMode,
    uiState: AuthUiState,
    onBackClick: () -> Unit,
    onLoginSubmit: (String, String) -> Unit,
    onRegisterSubmit: (String, String, String, String) -> Unit,
    onPrepareRegistration: () -> Unit,
    onRefreshRegistrationCaptcha: () -> Unit,
    onVerifyRegistrationCode: (String) -> Unit,
    onResendRegistrationCode: () -> Unit,
    onReturnToRegistrationForm: () -> Unit,
    onAuthSuccess: () -> Unit,
    onSuccessHandled: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val isLogin = mode == AuthMode.Login

    var loginPhone by rememberSaveable { mutableStateOf("") }
    var loginEmployeeNumber by rememberSaveable { mutableStateOf("") }
    var fullName by rememberSaveable { mutableStateOf("") }
    var registerEmployeeNumber by rememberSaveable { mutableStateOf("") }
    var registerPhone by rememberSaveable { mutableStateOf("") }
    var captchaAnswer by rememberSaveable { mutableStateOf("") }
    var smsCode by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onAuthSuccess()
            onSuccessHandled()
            onBackClick()
        }
    }

    LaunchedEffect(mode) {
        if (!isLogin) {
            onPrepareRegistration()
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(colorScheme.surfaceVariant, colorScheme.background)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(shape = CircleShape, color = colorScheme.surface) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clickable(onClick = onBackClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null,
                            tint = colorScheme.primary
                        )
                    }
                }

                Text(
                    text = if (isLogin) "Вход" else "Регистрация",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp),
                    color = colorScheme.onSurface
                )
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(30.dp),
                color = colorScheme.surface,
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = colorScheme.primary.copy(alpha = 0.10f)
                    ) {
                        Icon(
                            imageVector = if (isLogin) Icons.AutoMirrored.Rounded.Login else Icons.Rounded.PersonAdd,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier
                                .padding(16.dp)
                                .size(26.dp)
                        )
                    }

                    Text(
                        text = if (isLogin) {
                            "Введите номер телефона и табельный номер"
                        } else if (uiState.registrationStep == RegistrationStep.VerifySms) {
                            "Подтвердите номер телефона кодом из SMS. После подтверждения заявка уйдет администратору на проверку."
                        } else {
                            "Регистрация повторяет сайт: ФИО, табельный номер, телефон, контрольный вопрос и подтверждение номера по SMS."
                        },
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, lineHeight = 21.sp),
                        color = colorScheme.onSurfaceVariant
                    )

                    if (isLogin) {
                        OutlinedTextField(
                            value = loginPhone,
                            onValueChange = { loginPhone = it },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            label = { Text("Номер телефона") },
                            placeholder = { Text("+7 900 000-00-00") },
                            singleLine = true,
                            colors = authTextFieldColors()
                        )

                        OutlinedTextField(
                            value = loginEmployeeNumber,
                            onValueChange = { loginEmployeeNumber = it.filter(Char::isDigit) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            label = { Text("Табельный номер") },
                            singleLine = true,
                            visualTransformation = VisualTransformation.None,
                            colors = authTextFieldColors()
                        )
                    } else if (uiState.registrationStep == RegistrationStep.VerifySms) {
                        if (uiState.registrationPhone.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = colorScheme.surfaceVariant,
                            ) {
                                Text(
                                    text = "Код отправлен на ${uiState.registrationPhone}",
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                                    color = colorScheme.onSurface
                                )
                            }
                        }

                        OutlinedTextField(
                            value = smsCode,
                            onValueChange = { smsCode = it.filter(Char::isDigit).take(6) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            label = { Text("Код из SMS") },
                            singleLine = true,
                            colors = authTextFieldColors()
                        )
                    } else {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            label = { Text("ФИО") },
                            singleLine = true,
                            colors = authTextFieldColors()
                        )

                        OutlinedTextField(
                            value = registerEmployeeNumber,
                            onValueChange = { registerEmployeeNumber = it.filter(Char::isDigit).take(8) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            label = { Text("Табельный номер") },
                            singleLine = true,
                            colors = authTextFieldColors()
                        )

                        OutlinedTextField(
                            value = registerPhone,
                            onValueChange = { registerPhone = it },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            label = { Text("Номер телефона") },
                            placeholder = { Text("+7 900 000-00-00") },
                            singleLine = true,
                            colors = authTextFieldColors()
                        )

                        OutlinedTextField(
                            value = captchaAnswer,
                            onValueChange = { captchaAnswer = it.filter { char -> char.isDigit() || char == '-' } },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            label = {
                                Text(
                                    if (uiState.captchaQuestion.isNotBlank()) {
                                        "Решите: ${uiState.captchaQuestion}"
                                    } else {
                                        "Контрольный вопрос"
                                    }
                                )
                            },
                            singleLine = true,
                            colors = authTextFieldColors()
                        )
                    }

                    uiState.errorMessage?.let { error ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFFFF1F3)
                        ) {
                            Text(
                                text = error,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                color = Color(0xFFC03A4E)
                            )
                        }
                    }

                    uiState.infoMessage?.let { message ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colorScheme.primary.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = message,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                color = colorScheme.primary
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = colorScheme.primary,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !uiState.isLoading) {
                                    when {
                                        isLogin -> onLoginSubmit(loginPhone, loginEmployeeNumber)
                                        uiState.registrationStep == RegistrationStep.VerifySms -> onVerifyRegistrationCode(smsCode)
                                        else -> onRegisterSubmit(fullName, registerEmployeeNumber, registerPhone, captchaAnswer)
                                    }
                                }
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (uiState.isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = when {
                                        isLogin -> "Войти"
                                        uiState.registrationStep == RegistrationStep.VerifySms -> "Подтвердить номер"
                                        else -> "Получить код по SMS"
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                                    color = colorScheme.onPrimary
                                )
                            }
                        }
                    }

                    if (!isLogin) {
                        if (uiState.registrationStep == RegistrationStep.VerifySms) {
                            SecondaryAuthAction(
                                text = "Отправить код повторно",
                                enabled = !uiState.isLoading,
                                onClick = onResendRegistrationCode,
                            )
                            SecondaryAuthAction(
                                text = "Вернуться к регистрации",
                                enabled = !uiState.isLoading,
                                onClick = onReturnToRegistrationForm,
                            )
                        } else {
                            SecondaryAuthAction(
                                text = "Обновить контрольный вопрос",
                                enabled = !uiState.isLoading,
                                onClick = onRefreshRegistrationCaptcha,
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = colorScheme.surface,
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isLogin) "Подключение к серверу" else "Как работает регистрация",
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = if (isLogin) {
                            "Для входа используются номер телефона и табельный номер."
                        } else {
                            "После подтверждения SMS создается заявка на регистрацию. Доступ к приложению появится после проверки администратором."
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, lineHeight = 18.sp),
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SecondaryAuthAction(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Text(
        text = text,
        modifier = Modifier.clickable(enabled = enabled, onClick = onClick),
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun authTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
    focusedLabelColor = MaterialTheme.colorScheme.primary,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
    cursorColor = MaterialTheme.colorScheme.primary,
    focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
)
