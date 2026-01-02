package com.appb.todoclock

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.appb.todoclock.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    // 使用 ViewBinding，避免 findViewById
    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. 初始化 Binding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 2. 获取 NavController
        // 注意：使用 FragmentContainerView 时，需要通过 supportFragmentManager 获取
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        // 3. 将底部导航栏与 NavController 绑定
        // 这样点击底部按钮就会自动跳转到对应的 Fragment
        binding.bottomNavView.setupWithNavController(navController)

        // 4. UX 优化：根据当前页面决定是否显示底部导航栏
        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                // 如果是 "专注中" 页面，隐藏底部导航
                R.id.nav_focus -> {
                    binding.bottomNavView.visibility = View.GONE
                }
                // 其他页面显示底部导航
                else -> {
                    binding.bottomNavView.visibility = View.VISIBLE
                }
            }
        }
    }
}