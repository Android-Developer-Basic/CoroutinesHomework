package ru.otus.coroutineshomework.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.otus.coroutineshomework.ui.login.data.Credentials

class LoginViewModel : ViewModel() {

    private val api = LoginApi()

    private val _state = MutableLiveData<LoginViewState>(LoginViewState.Login())
    val state: LiveData<LoginViewState> = _state

    /**
     * Login to the network
     * @param name user name
     * @param password user password
     */
    fun login(name: String, password: String) {
        viewModelScope.launch {
            _state.value = LoginViewState.LoggingIn
            try {
                val user = withContext(Dispatchers.IO) {
                    api.login(Credentials(name, password))
                }
                _state.value = LoginViewState.Content(user)
            } catch (e: Exception) {
                _state.value = LoginViewState.Login(e)
            }
        }
    }

    /**
     * Logout from the network
     */
    fun logout() {
        viewModelScope.launch {
            _state.value = LoginViewState.LoggingOut
            withContext(Dispatchers.IO) {
                api.logout()
            }
            _state.value = LoginViewState.Login()
        }
    }
}
