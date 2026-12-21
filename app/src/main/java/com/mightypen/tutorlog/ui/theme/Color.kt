package com.mightypen.tutorlog.ui.theme

import androidx.compose.ui.graphics.Color

// =======================================================================
// Malachite ("Малахит") Palette from app/src/Design/pelette2.jpeg
// =======================================================================
val MalachiteObsidian = Color(0xFF06241A) // #06241A - Deepest forest obsidian
val MalachiteDark     = Color(0xFF0A4430) // #0A4430 - Deep rich emerald pine
val MalachiteForest   = Color(0xFF0F6B4A) // #0F6B4A - Rich forest emerald
val MalachiteJade     = Color(0xFF159C6B) // #159C6B - Vibrant malachite jade
val MalachiteMint     = Color(0xFF43C495) // #43C495 - Fresh seafoam / bright mint
val MalachiteMist     = Color(0xFF8FE0C0) // #8FE0C0 - Soft pastel mint / sage
val MalachiteIce      = Color(0xFFDEF6EB) // #DEF6EB - Crisp light mint paper

// Semantic mappings matching the app's components
val Caribbean = MalachiteDark            // #0A4430 - Top bar, card headers, primary borders
val CaribbeanDark = MalachiteObsidian    // #06241A - Deepest shadow & frame borders
val CaribbeanLight = MalachiteForest     // #0F6B4A - Secondary headers & button outlines
val CaribbeanContainer = Color(0xFFC7EEDB) // Soft mint container

val Sinopia = MalachiteJade              // #159C6B - FAB, CTA buttons, active badges
val SinopiaDark = MalachiteForest        // #0F6B4A - Depressed button & active hover
val SinopiaBorder = MalachiteObsidian    // #06241A - Button shadow & crisp border
val SinopiaContainer = MalachiteIce      // #DEF6EB - Pill & badge backgrounds

val Vanilla = MalachiteIce               // #DEF6EB - Main screen background
val VanillaLight = Color(0xFFEAF9F1)     // Soft light paper for inner boxes
val VanillaDark = MalachiteMist          // #8FE0C0 - Subtle dividers & chip borders
val PaperCream = Color(0xFFFFFFFF)       // Crisp white cards on mint background

val InkDark = MalachiteObsidian          // #06241A - Deep crisp readable typewriter ink
val InkMuted = MalachiteForest           // #0F6B4A - Subtitle & label ink
val InkFaint = MalachiteMist             // #8FE0C0 - Subtle watermark ink

val RetroSuccess = MalachiteJade         // #159C6B
val RetroGold = MalachiteMint            // #43C495
val RetroShadow = Color(0x3306241A)
