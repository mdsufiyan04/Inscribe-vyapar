package com.vyapar.customer.presentation.splash

import androidx.lifecycle.ViewModel
import com.vyapar.customer.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.gotrue.auth
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val supabase: SupabaseClient
) : ViewModel() {

    fun getStartDestination(): String {
        val session = supabase.auth.currentSessionOrNull()
        return if (session != null) {
            Routes.HOME
        } else {
            Routes.AUTH
        }
    }
}
