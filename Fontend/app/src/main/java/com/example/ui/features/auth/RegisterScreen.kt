package com.example.ui.features.auth

import android.app.Application
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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
fun RegisterScreen(navController: NavController) {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val viewModel: AuthViewModel = viewModel(
        factory = remember(application) {
            val apiService = RetrofitClient.getApiService(application)
            AuthViewModelFactory(application, AuthRepository(apiService))
        }
    )

    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    val isLoading = viewModel.isLoading.value
    val errorMessage = viewModel.errorMessage.value
    val registerSuccess = viewModel.registerSuccess.value

    LaunchedEffect(registerSuccess) {
        if (registerSuccess) {
            Toast.makeText(context, "Đăng ký tài khoản thành công", Toast.LENGTH_LONG).show()
            navController.navigate("login") {
                popUpTo("register") { inclusive = true }
            }
            viewModel.resetRegisterState()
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
            Spacer(modifier = Modifier.height(24.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.linearGradient(listOf(BrandPurple, BrandBlue))),
                    contentAlignment = Alignment.Center
                ) {
                    Text("T", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text("Tech", fontWeight = FontWeight.Bold, color = BrandPurple, fontSize = 26.sp, letterSpacing = (-0.6).sp)
                Text("Shop", fontWeight = FontWeight.Medium, color = InkPrimary, fontSize = 26.sp, letterSpacing = (-0.6).sp)
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text("Tạo tài khoản mới", fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = InkPrimary)
            Spacer(modifier = Modifier.height(20.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(AppRadius.Card),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, HairlineBorder),
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LabeledInput("Họ và tên", name, { name = it }, "Nguyễn Văn A", Icons.Outlined.Person, imeAction = ImeAction.Next)
                    LabeledInput("Email", email, { email = it }, "ten@example.com", Icons.Outlined.Email, KeyboardType.Email, ImeAction.Next)
                    LabeledInput("Số điện thoại", phone, { phone = it }, "0901234567", Icons.Outlined.Phone, KeyboardType.Phone, ImeAction.Next)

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
                                        contentDescription = null,
                                        tint = InkMuted
                                    )
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(AppRadius.Control),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandPurple,
                                unfocusedBorderColor = HairlineStrong
                            )
                        )
                    }

                    LabeledInput("Địa chỉ nhận hàng", address, { address = it }, "Số nhà, đường, quận/huyện", Icons.Outlined.Home, imeAction = ImeAction.Done)

                    Spacer(modifier = Modifier.height(4.dp))

                    if (isLoading) {
                        Box(modifier = Modifier.fillMaxWidth().height(48.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = BrandPurple, strokeWidth = 3.dp)
                        }
                    } else {
                        Button(
                            onClick = {
                                val emailError = when {
                                    email.isBlank() -> "Vui lòng nhập email"
                                    !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Email không đúng định dạng"
                                    else -> null
                                }
                                val validationError = when {
                                    name.isBlank() -> "Vui lòng nhập họ và tên"
                                    emailError != null -> emailError
                                    password.isBlank() -> "Vui lòng nhập mật khẩu"
                                    password.length < 6 -> "Mật khẩu phải chứa ít nhất 6 ký tự"
                                    phone.isBlank() -> "Vui lòng nhập số điện thoại"
                                    address.isBlank() -> "Vui lòng nhập địa chỉ mặc định"
                                    else -> null
                                }
                                if (validationError != null) {
                                    viewModel.setError(validationError)
                                } else {
                                    viewModel.register(name.trim(), email.trim(), phone.trim(), password, address.trim())
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(AppRadius.Control),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPurple)
                        ) {
                            Text("Đăng ký", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                        }

                        OutlinedButton(
                            onClick = { navController.popBackStack() },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(AppRadius.Control),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandPurple),
                            border = BorderStroke(1.dp, BrandPurple.copy(alpha = 0.4f))
                        ) {
                            Text("Đã có tài khoản? Đăng nhập", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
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

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun LabeledInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next
) {
    Column {
        Text(label, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = InkPrimary)
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder) },
            leadingIcon = { Icon(icon, contentDescription = null, tint = BrandPurple) },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(AppRadius.Control),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BrandPurple,
                unfocusedBorderColor = HairlineStrong
            )
        )
    }
}
