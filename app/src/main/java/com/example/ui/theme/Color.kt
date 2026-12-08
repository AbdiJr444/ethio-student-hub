package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Primary Royal Blue & Indigo Glassmorphism Palette (from Student Hub UI Preview)
val HubRoyalBlue = Color(0xFF2563EB)
val HubDeepBlue = Color(0xFF1D4ED8)
val HubIndigo = Color(0xFF4F46E5)
val HubViolet = Color(0xFF6366F1)
val HubSkyCyan = Color(0xFF38BDF8)
val HubSoftSky = Color(0xFF7DD3FC)

// Accent Colors for Subjects, Status & Badges
val HubEmerald = Color(0xFF10B981)
val HubAmberGold = Color(0xFFF59E0B)
val HubCoralPink = Color(0xFFF43F5E)
val HubPurple = Color(0xFF8B5CF6)
val HubTeal = Color(0xFF06B6D4)

// Light Mode Glass & Surfaces
val HubLightBgTop = Color(0xFFE8F1FF)
val HubLightBgBottom = Color(0xFFF8FAFF)
val HubLightSurface = Color(0xFFFFFFFF)
val HubLightCardGlass = Color(0xE6FFFFFF)
val HubLightBorderGlass = Color(0x6693C5FD)
val HubLightTextPrimary = Color(0xFF0F172A)
val HubLightTextSecondary = Color(0xFF475569)

// Dark Mode Glass & Surfaces
val HubDarkBgTop = Color(0xFF081226)
val HubDarkBgBottom = Color(0xFF0F2143)
val HubDarkSurface = Color(0xFF13284C)
val HubDarkCardGlass = Color(0xCC162E58)
val HubDarkBorderGlass = Color(0x4D60A5FA)
val HubDarkTextPrimary = Color(0xFFF8FAFC)
val HubDarkTextSecondary = Color(0xFF94A3B8)

// Reusable Gradient Brushes matching the UI mockup
val HubPrimaryButtonGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF2563EB), Color(0xFF4F46E5), Color(0xFF6366F1))
)

val HubPremiumCardGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF3B82F6), Color(0xFF4F46E5), Color(0xFF7C3AED))
)

val HubHeroDarkOverlayGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF1E40AF),
        Color(0xCC0F2347),
        Color(0xF2081226)
    )
)
