package com.example.eventbuddy.Screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.example.eventbuddy.DataRepo.AuthRepository
import com.example.eventbuddy.ViewModels.AuthState
import com.example.eventbuddy.ViewModels.SignupViewModel
import com.example.eventbuddy.theme.black
import com.example.eventbuddy.theme.red
import com.example.eventbuddy.theme.white
import com.example.eventbuddy.theme.light_red

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignupScreen(
    onNavigateBack: () -> Unit,
    onSignupSuccess: () -> Unit,
    viewModel: SignupViewModel = viewModel()
) {
    var userName by remember { mutableStateOf("") }
    var userEmail by remember { mutableStateOf("") }
    var userPassword by remember { mutableStateOf("") }
    var userConfirmPassword by remember { mutableStateOf("") }
    var userGender by remember { mutableStateOf("") }
    
    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }
    var genderError by remember { mutableStateOf<String?>(null) }

    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    
    var genderExpanded by remember { mutableStateOf(false) }
    val genderOptions = listOf("Male", "Female", "Other")

    val authState by viewModel.authState
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.Success -> {
                onSignupSuccess()
                viewModel.resetAuthState()
            }
            is AuthState.Error -> {
                Toast.makeText(context, (authState as AuthState.Error).message, Toast.LENGTH_SHORT).show()
            }
            else -> {}
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(black)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = red,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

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
                modifier = Modifier.padding(top = 10.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 30.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Sign Up",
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
            Text(
                text = "Fill your information to register",
                fontSize = 18.sp,
                color = light_red
            )
        }
        
        Spacer(modifier = Modifier.height(30.dp))

        Card(
            colors = CardDefaults.cardColors(
                containerColor = white
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            shape = RoundedCornerShape(topStart = 54.dp, topEnd = 54.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                OutlinedTextField(
                    value = userName,
                    onValueChange = {
                        if (it.length <= 30) {
                            userName = it
                            nameError = null
                        }
                    },
                    label = { Text(text = "Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
                    isError = nameError != null,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = red,
                        unfocusedBorderColor = Color.Gray,
                        focusedLabelColor = red,
                        cursorColor = red
                    )
                )
                if (nameError != null) {
                    Text(
                        text = nameError!!,
                        color = red,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 32.dp).align(Alignment.Start)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = userEmail,
                    onValueChange = {
                        if (it.length <= 50) {
                            userEmail = it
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
                    Text(
                        text = emailError!!,
                        color = red,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 32.dp).align(Alignment.Start)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                ExposedDropdownMenuBox(
                    expanded = genderExpanded,
                    onExpandedChange = { genderExpanded = !genderExpanded },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp)
                ) {
                    OutlinedTextField(
                        value = userGender,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Gender") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = genderExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        isError = genderError != null,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = red,
                            unfocusedBorderColor = Color.Gray,
                            focusedLabelColor = red,
                            cursorColor = red
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = genderExpanded,
                        onDismissRequest = { genderExpanded = false }
                    ) {
                        genderOptions.forEach { selectionOption ->
                            DropdownMenuItem(
                                text = { Text(selectionOption) },
                                onClick = {
                                    userGender = selectionOption
                                    genderExpanded = false
                                    genderError = null
                                }
                            )
                        }
                    }
                }
                if (genderError != null) {
                    Text(
                        text = genderError!!,
                        color = red,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 32.dp).align(Alignment.Start)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = userPassword,
                    onValueChange = {
                        if (it.length <= 32) {
                            userPassword = it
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
                        val image =
                            if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(imageVector = image, contentDescription = null, tint = red)
                        }
                    }
                )
                if (passwordError != null) {
                    Text(
                        text = passwordError!!,
                        color = red,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 32.dp).align(Alignment.Start)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = userConfirmPassword,
                    onValueChange = {
                        if (it.length <= 32) {
                            userConfirmPassword = it
                            confirmPasswordError = null
                        }
                    },
                    label = { Text(text = "Confirm Password") },
                    visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
                    isError = confirmPasswordError != null,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = red,
                        unfocusedBorderColor = Color.Gray,
                        focusedLabelColor = red,
                        cursorColor = red
                    ),
                    trailingIcon = {
                        val image =
                            if (confirmPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                        IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                            Icon(imageVector = image, contentDescription = null, tint = red)
                        }
                    }
                )
                if (confirmPasswordError != null) {
                    Text(
                        text = confirmPasswordError!!,
                        color = red,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 32.dp).align(Alignment.Start)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                if (authState is AuthState.Loading) {
                    CircularProgressIndicator(color = red)
                } else {
                Button(
                    onClick = {
                        var isValid = true
                        if (userName.isBlank()) {
                            nameError = "Name is required"
                            isValid = false
                        }
                        if (userEmail.isBlank()) {
                            emailError = "Email is required"
                            isValid = false
                        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(userEmail)
                                .matches()
                        ) {
                            emailError = "Invalid email format"
                            isValid = false
                        }
                        if (userGender.isBlank()) {
                            genderError = "Gender is required"
                            isValid = false
                        }
                        if (userPassword.isBlank()) {
                            passwordError = "Password is required"
                            isValid = false
                        } else if (userPassword.length < 6) {
                            passwordError = "Password must be at least 6 characters"
                            isValid = false
                        }
                        if (userConfirmPassword.isBlank()) {
                            confirmPasswordError = "Please confirm password"
                            isValid = false
                        } else if (userPassword != userConfirmPassword) {
                            confirmPasswordError = "Passwords do not match"
                            isValid = false
                        }

                        if (isValid) {
                            viewModel.signUp(userName, userEmail, userPassword, userGender)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = red,
                        contentColor = white
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                    modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 32.dp)
                ) {
                    Text(text = "Create Account", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }

            }
                Spacer(modifier = Modifier.height(16.dp))
                
                TextButton(onClick = onNavigateBack) {
                    Text(text = "Already have an account? Sign In", fontSize = 18.sp, color = red)
                }
                
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}



















































