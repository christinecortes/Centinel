package com.example.centinel.components

import androidx.compose.ui.graphics.vector.ImageVector
import com.example.centinel.pages.Screen

data class NavigationItem(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val screen: Screen
)