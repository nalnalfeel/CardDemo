package com.ex.carddemo

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ex.carddemo.database.UserViewModel
import com.ex.carddemo.ui.theme.CardDemoTheme

@Composable
fun RegisterScreen(
    userViewModel: UserViewModel = viewModel(),
    onNavigateBackToLogin: () -> Unit,
    onRegisterSuccess: (String) -> Unit
){
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var registerMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember{mutableStateOf(false)}
    val context = LocalContext.current


    Column (
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Text(
            text = "Register",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.padding(16.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("New Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.padding(16.dp))
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text("Confirm Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        registerMessage?.let{
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = it,
                color = if(it.startsWith("Succes")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Spacer(modifier = Modifier.height(24.dp))

        if(isLoading){
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(16.dp))
        }

        Button(
            onClick = {
                registerMessage = null
                if(username.isBlank() || password.isBlank() || confirmPassword.isBlank()){
                    registerMessage = "Username and password cannot be empty"
                    return@Button
                }
                if(password.length < 6){
                    registerMessage = "Password must be at least 6 characters long"
                    return@Button
                }
                if(password !== confirmPassword){
                    registerMessage = "Password and confirm password do not match"
                    return@Button
                }

                isLoading = true

                val newUser = User(username = username, passwordHash = password)

                userViewModel.registerUser(
                    user = newUser,
                    onSucces = {
                        isLoading = false
                        registerMessage = "Succesfully registered!"
                        Toast.makeText(context, registerMessage, android.widget.Toast.LENGTH_SHORT).show()
                        onNavigateBackToLogin()
                    },
                    onErorr = { errorMessage ->
                        isLoading = false
                        registerMessage = errorMessage
                        Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
                    }
                )
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ){
            Text(text = "REGISTER")
        }
        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = onNavigateBackToLogin) {
            Text("Already have an account? Login here!")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview(){
    CardDemoTheme {
        RegisterScreen(
            onNavigateBackToLogin = {},
            onRegisterSuccess = {}
        )
    }

}