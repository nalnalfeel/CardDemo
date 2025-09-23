package com.ex.carddemo.database

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ex.carddemo.AppDatabase
import com.ex.carddemo.User
import com.ex.carddemo.UserDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.mindrot.jbcrypt.BCrypt // Import BCrypt

class UserViewModel(application: Application) : AndroidViewModel(application) {
    private val userDao: UserDao

    init {
        val database = AppDatabase.getDatabase(application)
        userDao = database.userDao()
    }

    fun registerUser(user: User, onSucces: () -> Unit, onErorr: (String) -> Unit){
        viewModelScope.launch {
            try{
                val existingUser = withContext(Dispatchers.IO){
                    userDao.findByUsername(user.username)
                }

                if(existingUser != null){
                    onErorr("Username '${user.username}' already exists")
                }else{
                    // Hash the password before inserting
                    val hashedPassword = withContext(Dispatchers.Default) { // Use Dispatchers.Default for CPU-intensive work
                        BCrypt.hashpw(user.passwordHash, BCrypt.gensalt())
                    }
                    val userToInsert = user.copy(passwordHash = hashedPassword)

                    withContext(Dispatchers.IO){
                        userDao.insert(userToInsert) // Insert user with hashed password
                    }
                    onSucces()
                }
            } catch (e: Exception){
                // It's good practice to log the actual exception for debugging
                // Log.e("UserViewModel", "Error registering user", e) 
                onErorr("Error registering user: ${e.message}")
            }
        }
    }

    fun loginUser(username: String, plainPassword: String, onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val userFromDb = withContext(Dispatchers.IO) {
                    userDao.findByUsername(username)
                }

                if (userFromDb == null) {
                    onError("User not found")
                    return@launch
                }

                // Verify the password
                val passwordMatches = withContext(Dispatchers.Default) { // Use Dispatchers.Default for CPU-intensive work
                    BCrypt.checkpw(plainPassword, userFromDb.passwordHash)
                }

                if (passwordMatches) {
                    onSuccess(userFromDb.username) // Or pass the whole user object if needed
                } else {
                    onError("Invalid password")
                }
            } catch (e: Exception) {
                // Log.e("UserViewModel", "Error logging in user", e)
                onError("Error logging in: ${e.message}")
            }
        }
    }
}
