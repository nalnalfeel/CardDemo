package com.ex.carddemo

import android.R.attr.padding
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ex.carddemo.ui.theme.CardDemoTheme
import org.w3c.dom.Text

enum class Screen {
    LOGIN,
    HOME,
    REGISTER
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CardDemoTheme {
                Surface (
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ){ 
                    MyApp()
                }
            }
        }
    }
}

@Composable
fun MyApp(){
    var currentScreen by remember { mutableStateOf(Screen.LOGIN) }
    var loggedInUsername by remember { mutableStateOf<String?>(null) }

    when(currentScreen){
        Screen.LOGIN -> LoginScreen(
            onLoginSuccess = { username ->
                loggedInUsername = username
                currentScreen = Screen.HOME
            },
            onNavigateToRegister = {
                Log.d("MyApp", "Navigate to register screen")
                currentScreen = Screen.REGISTER
            }
        )
        Screen.HOME -> {
            loggedInUsername?.let {username ->
                HomeScreen(
                    username = username,
                    onLogoutClicked = {
                        loggedInUsername = null
                        currentScreen = Screen.LOGIN
                    }
                )
            } ?: run {
                currentScreen = Screen.LOGIN
            }
        }
        //case screen register
        Screen.REGISTER -> RegisterScreen(
            onNavigateBackToLogin = {
                currentScreen = Screen.LOGIN
            },
            onRegisterSuccess = { username ->
                Log.d("MyApp", "Register success for user: $username, back to login screen")
                currentScreen = Screen.LOGIN
            }
        )
    }
}

@Composable
fun LoginScreen(
    onLoginSuccess: (String) -> Unit,
    onNavigateToRegister: () -> Unit,
    modifier: Modifier = Modifier
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loginMessage by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    var validUsername = "user123"
    var validPassword = "password123"

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ){
        Text(
            text = "Login",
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

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        loginMessage?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = it,
                color = if(it.startsWith("Succes")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                loginMessage = null

                if(username.isBlank() || password.isBlank()){
                    loginMessage = "Username and password cannot be empty"
                    Toast.makeText(context, "Username and password cannot be empty", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                if(username == validUsername && password == validPassword){
                    loginMessage = "Succesfully login!"
                    Log.d("LoginScreen", "Succes Login for user: $username")
                    Toast.makeText(context, loginMessage, Toast.LENGTH_SHORT).show()
                    onLoginSuccess(username)
                }else{
                    loginMessage = "Invalid username or password"
                    Log.w("LoginScreen", "Invalid login attempt for user: $username")
                    Toast.makeText(context, loginMessage, Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ){
            Text(text = "LOGIN")
        }
        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = {
            Log.d("LoginScreen", "Navigate to register screen")
            onNavigateToRegister()
        }, modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Don't have an account? Register here!")
        }
    }
}



@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    CardDemoTheme {
        LoginScreen(onLoginSuccess = {}, onNavigateToRegister = {})
    }
}