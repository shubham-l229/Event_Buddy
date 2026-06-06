package com.example.eventbuddy.Screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.eventbuddy.ViewModels.AuthState
import com.example.eventbuddy.ViewModels.LoginViewModel
import com.example.eventbuddy.theme.black
import com.example.eventbuddy.theme.red
import com.example.eventbuddy.theme.white
import com.example.eventbuddy.theme.light_red


@Composable
fun LoginScreen(
    onNavigateToRegister: () -> Unit,
    onLoginSuccess: () -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    var emailLogin by remember { mutableStateOf("") }
    var passwordLogin by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    val authState by viewModel.authState
    val context = LocalContext.current

    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.Success -> {
                onLoginSuccess()
            }
            is AuthState.Error -> {
                Toast.makeText(context, (authState as AuthState.Error).message, Toast.LENGTH_SHORT).show()
            }
            else -> {}
        }
    }


    Column(
        modifier = Modifier.fillMaxSize().background(black),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 30.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "EVENT BUDDY",
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                color = red,
                modifier = Modifier.padding(top = 36.dp)
            )
        }
        Spacer(modifier = Modifier.padding(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 30.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Sign In",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = red
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 30.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Connect with people, discover events", fontSize = 18.sp, color = light_red)
        }
        Spacer(modifier = Modifier.padding(30.dp))

        Card(
            colors = CardDefaults.cardColors(
                containerColor = white
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            shape = RoundedCornerShape(topStart = 54.dp, topEnd = 54.dp),
            modifier = Modifier.fillMaxSize(),
        ) {

            Spacer(modifier = Modifier.padding(24.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OutlinedTextField(
                    value = emailLogin,
                    onValueChange = { 
                        if (it.length <= 50) {
                            emailLogin = it
                            emailError = null
                        }
                    },
                    label = { Text(text = "Email") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
                    isError = emailError != null,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = red,
                        unfocusedBorderColor = Color.Gray,
                        focusedLabelColor = red,
                        cursorColor = red
                    )
                )
                if (emailError != null) {
                    Text(text = emailError!!, color = red, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 32.dp).align(Alignment.Start))
                }
            }
            Spacer(modifier = Modifier.padding(8.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OutlinedTextField(
                    value = passwordLogin,
                    onValueChange = { 
                        if (it.length <= 32) {
                            passwordLogin = it
                            passwordError = null
                        }
                    },
                    label = { Text(text = "Password") },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
                    isError = passwordError != null,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = red,
                        unfocusedBorderColor = Color.Gray,
                        focusedLabelColor = red,
                        cursorColor = red
                    ),
                    trailingIcon = {
                        val image = if (passwordVisible)
                            Icons.Filled.Visibility
                        else Icons.Filled.VisibilityOff

                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(imageVector = image, contentDescription = null, tint = red)
                        }
                    }
                )
                if (passwordError != null) {
                    Text(text = passwordError!!, color = red, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 32.dp).align(Alignment.Start))
                }
            }
            Spacer(modifier = Modifier.padding(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(end = 32.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = {
                    Toast.makeText(context, "Reset link sent to your email", Toast.LENGTH_SHORT).show()
                }) {
                    Text(text = "Forget Password?", fontWeight = FontWeight.SemiBold, color = red)
                }
            }
            Spacer(modifier = Modifier.padding(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (authState is AuthState.Loading) {
                    CircularProgressIndicator(color = red)
                } else {
                    Button(
                        onClick = {
                            var isValid = true
                            if (emailLogin.isBlank()) {
                                emailError = "Email is required"
                                isValid = false
                            } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(emailLogin).matches()) {
                                emailError = "Invalid email format"
                                isValid = false
                            }

                            if (passwordLogin.isBlank()) {
                                passwordError = "Password is required"
                                isValid = false
                            } else if (passwordLogin.length < 6) {
                                passwordError = "Password must be at least 6 characters"
                                isValid = false
                            }

                            if (isValid) {
                                viewModel.login(emailLogin, passwordLogin)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = red,
                            contentColor = white
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                        modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 32.dp)
                    ) {
                        Text(text = "Sign In", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Spacer(modifier = Modifier.padding(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onNavigateToRegister) {
                    Text(text = "Don't have an account? Sign Up", fontSize = 18.sp, color = red)
                }
            }
        }
    }
}
