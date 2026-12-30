package com.subtracker.app.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Subscription category definitions with icons and colors.
 * Used for categorizing subscriptions throughout the app.
 */
enum class Category(
    val label: String,
    val icon: ImageVector,
    val color: Color,
    val emoji: String
) {
    ENTERTAINMENT("Entertainment", Icons.Default.Movie, Color(0xFFE74C3C), "🎬"),
    MUSIC("Music", Icons.Default.MusicNote, Color(0xFF9B59B6), "🎵"),
    FITNESS("Fitness", Icons.Default.FitnessCenter, Color(0xFF27AE60), "💪"),
    PRODUCTIVITY("Productivity", Icons.Default.Bolt, Color(0xFF3498DB), "⚡"),
    CLOUD("Cloud Storage", Icons.Default.Cloud, Color(0xFF1ABC9C), "☁️"),
    EDUCATION("Education", Icons.Default.School, Color(0xFFF39C12), "📚"),
    NEWS("News & Media", Icons.Default.Newspaper, Color(0xFFE67E22), "📰"),
    GAMING("Gaming", Icons.Default.SportsEsports, Color(0xFF8E44AD), "🎮"),
    UTILITIES("Utilities", Icons.Default.Build, Color(0xFF2C3E50), "🔧"),
    FOOD("Food & Delivery", Icons.Default.Restaurant, Color(0xFFD35400), "🍕"),
    SHOPPING("Shopping", Icons.Default.ShoppingBag, Color(0xFFC0392B), "🛍️"),
    HEALTH("Health", Icons.Default.Favorite, Color(0xFFE91E63), "❤️"),
    FINANCE("Finance", Icons.Default.CreditCard, Color(0xFF00897B), "💳"),
    SOCIAL("Social", Icons.Default.Chat, Color(0xFF5C6BC0), "💬"),
    OTHER("Other", Icons.Default.Category, Color(0xFF95A5A6), "📦");
}
