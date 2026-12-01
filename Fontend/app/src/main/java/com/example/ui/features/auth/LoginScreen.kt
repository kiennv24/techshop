package com.example.ui.features.auth

import android.app.Application
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.data.remote.RetrofitClient
import com.example.data.repository.AuthRepository
import com.example.ui.theme.*

@Composable
fun LoginScreen(navController: NavController) {
    val context = LocalContext.current
    val application = context.applicationContext as Application

    val viewModel: AuthViewModel = viewModel(
        factory = remember(application) {
            val apiService = RetrofitClient.getApiService(application)
            AuthViewModelFactory(application, AuthRepository(apiService))
        }
    )

    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val loginSuccess = viewModel.loginSuccess.value
    val isLoading = viewModel.isLoading.value
    val errorMessage = viewModel.errorMessage.value

    LaunchedEffect(loginSuccess) {
        if (loginSuccess) {
            focusManager.clearFocus()
            navController.navigate("home") {
                popUpTo("login") { inclusive = true }
                launchSingleTop = true
            }
            viewModel.resetLoginState()
        }
    }

    fun submitLogin() {
        val emailError = when {
            email.isBlank() -> "Vui lòng nhập email"
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Email không hợp lệ"
            else -> null
        }
        val passwordError = when {
            password.isBlank() -> "Vui lòng nhập mật khẩu"
            password.length < 6 -> "Mật khẩu phải ít nhất 6 ký tự"
            else -> null
        }
        when {
            emailError != null -> viewModel.setError(emailError)
            passwordError != null -> viewModel.setError(passwordError)
            else -> viewModel.login(email.trim(), password.trim())
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.linearGradient(listOf(BrandPurple, BrandBlue))),
                    contentAlignment = Alignment.Center
                ) {
                    Text("T", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text("Tech", fontWeight = FontWeight.Bold, color = BrandPurple, fontSize = 28.sp, letterSpacing = (-0.6).sp)
                Text("Shop", fontWeight = FontWeight.Medium, color = InkPrimary, fontSize = 28.sp, letterSpacing = (-0.6).sp)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text("Đăng nhập tài khoản", fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = InkPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Mua sắm, theo dõi đơn hàng và quản lý giỏ hàng của bạn.", fontSize = 14.sp, color = InkSecondary)

            Spacer(modifier = Modifier.height(24.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(AppRadius.Card),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, HairlineBorder),
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column {
                        Text("Email", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = InkPrimary)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            placeholder = { Text("ten@example.com") },
                            leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null, tint = BrandPurple) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(AppRadius.Control),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandPurple,
                                unfocusedBorderColor = HairlineStrong
                            )
                        )
                    }

                    Column {
                        Text("Mật khẩu", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = InkPrimary)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            placeholder = { Text("Ít nhất 6 ký tự") },
                            leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null, tint = BrandPurple) },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (passwordVisible) "Ẩn mật khẩu" else "Hiện mật khẩu",
                                        tint = InkMuted
                                    )
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = {
                                focusManager.clearFocus()
                                submitLogin()
                            }),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(AppRadius.Control),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandPurple,
                                unfocusedBorderColor = HairlineStrong
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    if (isLoading) {
                        Box(modifier = Modifier.fillMaxWidth().height(48.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = BrandPurple, strokeWidth = 3.dp)
                        }
                    } else {
                        Button(
                            onClick = { submitLogin() },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(AppRadius.Control),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPurple)
                        ) {
                            Text("Đăng nhập", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                        }
                    }

                    OutlinedButton(
                        onClick = { navController.navigate("register") },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(AppRadius.Control),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandPurple),
                        border = BorderStroke(1.dp, BrandPurple.copy(alpha = 0.4f))
                    ) {
                        Text("Tạo tài khoản mới", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            errorMessage?.let {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    color = StatusErrorBg,
                    shape = RoundedCornerShape(AppRadius.Control),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = it, color = StatusErrorText, fontSize = 14.sp, modifier = Modifier.padding(14.dp))
                }
            }
        }
    }
}
