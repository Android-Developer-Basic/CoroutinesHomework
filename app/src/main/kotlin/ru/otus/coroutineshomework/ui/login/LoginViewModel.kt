package ru.otus.coroutineshomework.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.otus.coroutineshomework.ui.login.data.Credentials

class LoginViewModel : ViewModel() {

    private val api = LoginApi()

    private val stateFlow = MutableStateFlow<LoginViewState>(LoginViewState.Login())
    val state: StateFlow<LoginViewState> = stateFlow.asStateFlow()

    /**
     * Login to the network
     * @param name user name
     * @param password user password
     */
    fun login(name: String, password: String) {
        viewModelScope.launch {
            loginFlow(name, password).collect { stateFlow.value = it }
        }
    }

    private fun loginFlow(name: String, password: String): Flow<LoginViewState> = flow {
        emit(LoginViewState.LoggingIn)
        val result = try {
            val user = withContext(Dispatchers.IO) {
                api.login(Credentials(name, password))
            }
            LoginViewState.Content(user)
        } catch (e: Exception) {
            LoginViewState.Login(e)
        }
        emit(result)
    }

    /**
     * Logout from the network
     */
    fun logout() {
        viewModelScope.launch {
            stateFlow.value = LoginViewState.LoggingOut
            withContext(Dispatchers.IO) {
                api.logout()
            }
            stateFlow.value = LoginViewState.Login()
        }
    }
}
