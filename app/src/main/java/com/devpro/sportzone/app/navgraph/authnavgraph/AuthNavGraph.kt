package com.devpro.sportzone.app.navgraph.authnavgraph

import androidx.navigation.NavController
import androidx.navigation.NavOptions
import com.devpro.sportzone.R

/**
 * AuthNavGraph chịu trách nhiệm quản lý toàn bộ luồng xác thực người dùng (Authentication Flow).
 * File này định nghĩa các phương thức điều hướng giữa Login, Register, OTP, Forgot Password,...
 */
class AuthNavGraph(private val navController: NavController) {

    fun navigateToLogin() {
        val navOptions = NavOptions.Builder()
            .setPopUpTo(R.id.auth_nav_graph, true)
            .build()
        navController.navigate(R.id.loginFragment, null, navOptions)
    }

    fun navigateToHome() {
        val navOptions = NavOptions.Builder()
            .setPopUpTo(R.id.auth_nav_graph, true)
            .build()
        navController.navigate(R.id.homeFragment, null, navOptions)
    }

    fun navigateToRegister() {
        navController.navigate(R.id.action_loginFragment_to_registerFragment)
    }


    fun popBackStack() {
        navController.popBackStack()
    }
}
