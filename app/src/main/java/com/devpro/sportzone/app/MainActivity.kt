package com.devpro.sportzone.app

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import com.devpro.sportzone.R
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.AndroidEntryPoint
import vn.zalopay.sdk.ZaloPaySDK

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        // Cần gọi onResult ngay cả khi khởi tạo để đón intent từ ZaloPay
        ZaloPaySDK.getInstance().onResult(intent)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_nav)

        // Ban đầu ẩn để đợi xác định role
        bottomNav.visibility = View.GONE

        // Thiết lập listener cố định cho BottomNav ngay từ đầu
        bottomNav.setOnItemSelectedListener { item ->
            val handled = NavigationUI.onNavDestinationSelected(item, navController)
            if (!handled) {
                try {
                    navController.navigate(item.itemId)
                } catch (e: Exception) {
                    Log.e("NavError", "Cannot navigate to ${item.itemId}: ${e.message}")
                }
            }
            true
        }
        bottomNav.setOnItemReselectedListener { /* Do nothing */ }

        setupBottomNavByRole(bottomNav, navController)

        val mainScreens = setOf(
            R.id.homeFragment,
            R.id.ordersFragment,
            R.id.messagesFragment,
            R.id.notificationsFragment,
            R.id.profileFragment,
            R.id.adminDashboardFragment,
            R.id.adminMessagesFragment,
            R.id.adminProfileFragment
        )

        navController.addOnDestinationChangedListener { _, destination, _ ->
            if (destination.id in mainScreens) {
                // Chỉ hiện khi đã xác định được menu phù hợp
                if (bottomNav.menu.size() > 0) {
                    bottomNav.visibility = View.VISIBLE
                }
            } else {
                bottomNav.visibility = View.GONE
            }
        }

        val mainView = findViewById<View>(R.id.main)
        ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                0
            )
            insets
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        Log.d("ZaloPayCallback", "Nhận tín hiệu từ ZaloPay app: ${intent.data}")
        // Đây là nơi quan trọng nhất để kích hoạt PayOrderListener trong Fragment
        ZaloPaySDK.getInstance().onResult(intent)
    }

    private fun setupBottomNavByRole(bottomNav: BottomNavigationView, navController: androidx.navigation.NavController) {
        com.google.firebase.auth.FirebaseAuth.getInstance().addAuthStateListener { auth ->
            val currentUser = auth.currentUser
            if (currentUser == null) {
                bottomNav.visibility = View.GONE
                bottomNav.menu.clear()
                return@addAuthStateListener
            }

            FirebaseFirestore.getInstance().collection("users").document(currentUser.uid)
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot != null && snapshot.exists()) {
                        val role = snapshot.getString("role") ?: "user"
                        val currentMenuId = if (role == "admin") R.menu.admin_bottom_nav_menu else R.menu.bottom_nav_menu
                        val currentFirstItemId = if (role == "admin") R.id.adminDashboardFragment else R.id.homeFragment
                        
                        // Cập nhật menu nếu chưa đúng
                        if (bottomNav.menu.findItem(currentFirstItemId) == null) {
                            bottomNav.menu.clear()
                            bottomNav.inflateMenu(currentMenuId)
                        }

                        // Cập nhật hiển thị badge và visibility
                        val currentDestId = navController.currentDestination?.id
                        val mainScreens = setOf(
                            R.id.homeFragment, R.id.ordersFragment, R.id.messagesFragment,
                            R.id.notificationsFragment, R.id.profileFragment,
                            R.id.adminDashboardFragment, R.id.adminMessagesFragment, R.id.adminProfileFragment
                        )
                        if (currentDestId in mainScreens) {
                            bottomNav.visibility = View.VISIBLE
                        }

                        if (role != "admin") {
                            observeUserNotificationsBadge(bottomNav)
                        }
                    }
                }
        }
    }

    private fun observeUserNotificationsBadge(bottomNav: BottomNavigationView) {
        val currentUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser ?: return
        com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("notifications")
            .whereEqualTo("userId", currentUser.uid)
            .whereEqualTo("isRead", false)
            .addSnapshotListener { snapshot, _ ->
                val count = snapshot?.size() ?: 0
                val badge = bottomNav.getOrCreateBadge(R.id.notificationsFragment)
                if (count > 0) {
                    badge.isVisible = true
                    badge.number = count
                } else {
                    badge.isVisible = false
                }
            }
    }
}
