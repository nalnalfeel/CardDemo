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
                    withContext(Dispatchers.IO){
                        userDao.insert(user)
                    }
                    onSucces()
                }
            } catch (e: Exception){
                onErorr("Error registering user: ${e.message}")
            }
        }
    }
}