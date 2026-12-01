package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// TechShop Original Purple-Blue Palette
val BrandPurple = Color(0xFF5E17EB)       // Original signature electric purple
val BrandPurpleDark = Color(0xFF4510B5)   // Deeper purple for pressed states
val BrandBlue = Color(0xFF2563EB)         // Crisp royal blue secondary accent
val BrandIndigo = Color(0xFF3B4CCA)       // Indigo bridge between purple & blue
val BrandPurpleLight = Color(0xFFF3EFFF)  // Soft lavender-tinted surface
val BrandBlueLight = Color(0xFFEFF4FF)    // Soft cool-blue tint
val BrandPricePurple = Color(0xFF7C3AED)  // Rich violet-purple for prices

// Cool Neutral Surfaces & Ink
val CanvasBg = Color(0xFFF6F7FB)          // Crisp cool off-white canvas
val SurfaceWhite = Color(0xFFFFFFFF)      // Card / Header surface
val SurfaceMuted = Color(0xFFEEEFF6)      // Subtle cool input/pill ground
val DarkHeroBg = Color(0xFF141528)        // Deep midnight indigo for featured showcase

val InkPrimary = Color(0xFF141526)        // Deep indigo-black ink
val InkSecondary = Color(0xFF4B4E68)      // Secondary body text
val InkMuted = Color(0xFF6E718A)          // Metadata / subtle labels
val HairlineBorder = Color(0x1A141526)    // Subtle 10% cool-ink hairline
val HairlineStrong = Color(0x2E141526)    // 18% hairline for outlined controls

// Semantic Status
val StatusSuccessBg = Color(0xFFEAF7F0)
val StatusSuccessText = Color(0xFF157347)
val StatusWarningBg = Color(0xFFFFF6E5)
val StatusWarningText = Color(0xFFB45309)
val StatusErrorBg = Color(0xFFFEF0F0)
val StatusErrorText = Color(0xFFC62828)
val StatusInfoBg = Color(0xFFEBF2FE)
val StatusInfoText = Color(0xFF1D4ED8)
val StarGold = Color(0xFFF59E0B)
val DiscountBlue = Color(0xFF2563EB)

// Compatibility aliases (all mapped cleanly to Purple-Blue system)
val PurpleMain = BrandPurple
val PurpleLightBg = BrandPurpleLight
val PurpleLight = BrandPurpleLight
val TextPurplePrice = BrandPricePurple
val BgGray = CanvasBg
val BgGrayLight = SurfaceMuted
val TextPrimary = InkPrimary
val TextGray = InkMuted
val TextGrayDark = InkSecondary
val DividerLight = HairlineBorder
