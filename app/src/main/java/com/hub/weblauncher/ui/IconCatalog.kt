package com.hub.weblauncher.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.ui.graphics.vector.ImageVector

data class HubIconOption(
    val key: String,
    val label: String,
    val vector: ImageVector
)

object IconCatalog {
    val options: List<HubIconOption> = listOf(
        HubIconOption("globe", "Web", Icons.Outlined.Language),
        HubIconOption("code", "HTML", Icons.Outlined.Code),
        HubIconOption("location", "Location", Icons.Outlined.LocationOn),
        HubIconOption("map", "Map", Icons.Outlined.Map),
        HubIconOption("compass", "Compass", Icons.Outlined.Explore),
        HubIconOption("terminal", "Terminal", Icons.Outlined.Terminal),
        HubIconOption("dashboard", "Dashboard", Icons.Outlined.Dashboard),
        HubIconOption("folder", "Files", Icons.Outlined.Folder),
        HubIconOption("book", "Docs", Icons.Outlined.MenuBook),
        HubIconOption("home", "Home", Icons.Outlined.Home),
        HubIconOption("bolt", "Tools", Icons.Outlined.Bolt),
        HubIconOption("build", "Utility", Icons.Outlined.Build),
        HubIconOption("cloud", "Cloud", Icons.Outlined.Cloud),
        HubIconOption("shield", "Security", Icons.Outlined.Shield),
        HubIconOption("analytics", "Data", Icons.Outlined.Analytics),
        HubIconOption("gamepad", "Game", Icons.Outlined.SportsEsports),
        HubIconOption("chat", "Chat", Icons.Outlined.ChatBubbleOutline),
        HubIconOption("shopping", "Store", Icons.Outlined.ShoppingBag),
        HubIconOption("music", "Audio", Icons.Outlined.MusicNote),
        HubIconOption("movie", "Media", Icons.Outlined.Movie)
    )

    fun getVector(key: String): ImageVector {
        return options.firstOrNull { it.key == key }?.vector ?: Icons.Outlined.Language
    }
}
