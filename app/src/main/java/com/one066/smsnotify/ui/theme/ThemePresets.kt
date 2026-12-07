package com.one066.smsnotify.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.ColorUtils

enum class AppThemePreset(
    val title: String,
    val subtitle: String,
    val startColor: Color,
    val endColor: Color,
    val primaryLight: Color,
    val primaryDark: Color,
    val containerLight: Color,
    val containerDark: Color
) {
    // 01-16
    TERRACOTTA("Terracotta", "赤陶陶土", Color(0xFFE7BFA8), Color(0xFFB76E4C), Color(0xFFA85E3D), Color(0xFFE7BFA8), Color(0xFFF9EAE1), Color(0xFF5C311E)),
    OLIVE_DUST("Olive Dust", "橄榄苔藓", Color(0xFFC8C2AD), Color(0xFF777A5B), Color(0xFF66694D), Color(0xFFC8C2AD), Color(0xFFECEAE0), Color(0xFF393B29)),
    SANDSTONE("Sandstone", "沙岩暖砂", Color(0xFFF0D6B5), Color(0xFFC18A65), Color(0xFFA9724E), Color(0xFFF0D6B5), Color(0xFFFAF0E4), Color(0xFF573924)),
    STEEL_BLUE("Steel Blue", "钢铁雾蓝", Color(0xFFA9B5C5), Color(0xFF52677E), Color(0xFF475B70), Color(0xFFA9B5C5), Color(0xFFE4E9F0), Color(0xFF273442)),
    VINTAGE_MAUVE("Vintage Mauve", "复古灰粉", Color(0xFFD9B6C6), Color(0xFF98647F), Color(0xFF87556F), Color(0xFFD9B6C6), Color(0xFFF4E6ED), Color(0xFF4A2B3B)),
    EUCALYPTUS("Eucalyptus", "桉树灰绿", Color(0xFFC7D1BE), Color(0xFF718B75), Color(0xFF5D7861), Color(0xFFC7D1BE), Color(0xFFE9EFE5), Color(0xFF2D3F30)),
    BURNT_HONEY("Burnt Honey", "蜂蜜焦糖", Color(0xFFE9C9A5), Color(0xFFA66C3F), Color(0xFF985F34), Color(0xFFE9C9A5), Color(0xFFF8EDE0), Color(0xFF4E2F18)),
    MINERAL_VIOLET("Mineral Violet", "矿物灰紫", Color(0xFFC2B9D8), Color(0xFF71648D), Color(0xFF63567F), Color(0xFFC2B9D8), Color(0xFFEDEAF5), Color(0xFF352D47)),
    TAUPE("Taupe", "灰褐石色", Color(0xFFD8C5B4), Color(0xFF89766A), Color(0xFF77655A), Color(0xFFD8C5B4), Color(0xFFF2EAE3), Color(0xFF40352E)),
    GLACIER("Glacier", "冰川灰蓝", Color(0xFFB7C9D5), Color(0xFF567D91), Color(0xFF486D80), Color(0xFFB7C9D5), Color(0xFFE5EEF3), Color(0xFF233945)),
    SUNSET("Sunset", "落日余晖", Color(0xFFF2A65A), Color(0xFFD94F70), Color(0xFFC83E60), Color(0xFFF2A65A), Color(0xFFFDE6EB), Color(0xFF621B2E)),
    AQUA("Aqua", "清透水绿", Color(0xFFB5EAEA), Color(0xFF4B8F9C), Color(0xFF3C7C88), Color(0xFFB5EAEA), Color(0xFFE3F5F5), Color(0xFF1E4249)),
    ORCHID("Orchid", "兰花淡紫", Color(0xFFE6D3F5), Color(0xFF9270B8), Color(0xFF7E5BA6), Color(0xFFE6D3F5), Color(0xFFF4ECFB), Color(0xFF422C59)),
    CITRON("Citron", "香橼黄绿", Color(0xFFE8D58A), Color(0xFFA5A044), Color(0xFF8B8632), Color(0xFFE8D58A), Color(0xFFF7F4DC), Color(0xFF454317)),
    CORAL_CLAY("Coral Clay", "珊瑚陶红", Color(0xFFE6B5A5), Color(0xFFB75C50), Color(0xFFA44B40), Color(0xFFE6B5A5), Color(0xFFF9E7E4), Color(0xFF54251F)),
    DEEP_MOSS("Deep Moss", "深苔墨绿", Color(0xFFA7B5A1), Color(0xFF405E55), Color(0xFF355048), Color(0xFFA7B5A1), Color(0xFFE4ECE9), Color(0xFF1B2D28)),

    // 17-34
    LAVA("Lava", "熔岩橙红", Color(0xFFFF6B35), Color(0xFFD7263D), Color(0xFFD7263D), Color(0xFFFF6B35), Color(0xFFFFE4E6), Color(0xFF7F1D1D)),
    SOLAR("Solar", "太阳黄橙", Color(0xFFF9C80E), Color(0xFFF86624), Color(0xFFE05315), Color(0xFFF9C80E), Color(0xFFFFF3D6), Color(0xFF6B2D0B)),
    TROPICAL("Tropical", "热带青绿", Color(0xFF00C9A7), Color(0xFF007F86), Color(0xFF007F86), Color(0xFF00C9A7), Color(0xFFCCFBF1), Color(0xFF115E59)),
    FRESH("Fresh", "荧光青柠", Color(0xFFA8E063), Color(0xFF56AB2F), Color(0xFF4A9926), Color(0xFFA8E063), Color(0xFFE3F7CD), Color(0xFF285C12)),
    OCEAN("Ocean", "深海蓝青", Color(0xFF00B4DB), Color(0xFF0083B0), Color(0xFF007BA6), Color(0xFF38BDF8), Color(0xFFE0F2FE), Color(0xFF075985)),
    POP("Pop", "霓虹粉红", Color(0xFFF857A6), Color(0xFFFF5858), Color(0xFFE11D74), Color(0xFFF857A6), Color(0xFFFCE7F3), Color(0xFF701A45)),
    HEATWAVE("Heatwave", "热浪洋红", Color(0xFFFF512F), Color(0xFFDD2476), Color(0xFFD11F6B), Color(0xFFFF6B4A), Color(0xFFFFE4EE), Color(0xFF73123D)),
    GOLDEN_HOUR("Golden Hour", "落日鎏金", Color(0xFFFDC830), Color(0xFFF37335), Color(0xFFDC5E21), Color(0xFFFDC830), Color(0xFFFFF1DB), Color(0xFF6C2E0D)),
    DEEP_CURRENT("Deep Current", "深流青靛", Color(0xFF43C6AC), Color(0xFF191654), Color(0xFF23327A), Color(0xFF43C6AC), Color(0xFFE0F7F4), Color(0xFF132A4A)),
    PASTEL_ENERGY("Pastel Energy", "薄荷奶油", Color(0xFFC6FFDD), Color(0xFFFBD786), Color(0xFF2E8B57), Color(0xFFC6FFDD), Color(0xFFE6FAEE), Color(0xFF1C4E33)),
    FIRELIGHT("Firelight", "炽焰琥珀", Color(0xFFFC4A1A), Color(0xFFF7B733), Color(0xFFE34014), Color(0xFFF7B733), Color(0xFFFFE8DC), Color(0xFF6E2008)),
    ELECTRIC("Electric", "电光青蓝", Color(0xFF36D1DC), Color(0xFF5B86E5), Color(0xFF3B6FD8), Color(0xFF36D1DC), Color(0xFFDBEAFE), Color(0xFF1E3A8A)),
    AMBER_FLAME("Amber Flame", "琥珀烈焰", Color(0xFFE85D04), Color(0xFFFFBA08), Color(0xFFD95304), Color(0xFFFFBA08), Color(0xFFFFEDD5), Color(0xFF7C2D12)),
    ATLANTIC("Atlantic", "大西洋青", Color(0xFF006D77), Color(0xFF02C39A), Color(0xFF006D77), Color(0xFF02C39A), Color(0xFFCCFBF1), Color(0xFF134E4A)),
    VERMILION("Vermilion", "朱砂炽橙", Color(0xFFD62828), Color(0xFFF77F00), Color(0xFFC82323), Color(0xFFF77F00), Color(0xFFFFE4E6), Color(0xFF7F1D1D)),
    PACIFIC("Pacific", "太平洋蓝", Color(0xFF0077B6), Color(0xFF48CAE4), Color(0xFF0077B6), Color(0xFF48CAE4), Color(0xFFE0F2FE), Color(0xFF0C4A6E)),
    BOTANICAL("Botanical", "植萃暖沙", Color(0xFF588157), Color(0xFFDDA15E), Color(0xFF4F774E), Color(0xFFDDA15E), Color(0xFFE9F2E8), Color(0xFF284127)),
    CONTRAST("Contrast", "撞色红蓝", Color(0xFFE63946), Color(0xFF457B9D), Color(0xFF3A6B8C), Color(0xFF7CB4D8), Color(0xFFE2EFF7), Color(0xFF1E3A52));

    val isLightGradient: Boolean
        get() {
            val lum1 = ColorUtils.calculateLuminance(startColor.toArgb())
            val lum2 = ColorUtils.calculateLuminance(endColor.toArgb())
            return (lum1 + lum2) / 2.0 > 0.45
        }

    companion object {
        fun fromName(name: String?): AppThemePreset =
            entries.firstOrNull { it.name == name } ?: FRESH
    }
}

val LocalAppThemePreset = staticCompositionLocalOf { AppThemePreset.FRESH }
