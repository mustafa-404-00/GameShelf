package com.gameshelf.app.core.settings

import com.gameshelf.app.core.model.Game
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf

val LocalLang = compositionLocalOf { "en" }

@Composable
fun isArabic(): Boolean = LocalLang.current == "ar"

@Composable
fun tr(text: String): String {
    return if (LocalLang.current == "ar") {
        ArabicStrings.map[text] ?: text
    } else {
        text
    }
}

object ArabicStrings {
    val map: Map<String, String> = mapOf(
        "Home" to "الرئيسية",
        "Library" to "المكتبة",
        "Wishlist" to "قائمة الأمنيات",
        "Stats" to "الإحصائيات",
        "Settings" to "الإعدادات",
        "Delete Game?" to "حذف اللعبة؟",
        "Delete" to "حذف",
        "Cancel" to "إلغاء",
        "Edit" to "تعديل",
        "Back" to "رجوع",
        "Your personal gaming universe" to "عالم ألعابك الخاص",
        "YOUR COLLECTION" to "مجموعتك",
        "Games in your library" to "لعبة في مكتبتك",
        "Open Library" to "افتح المكتبة",
        "Playing" to "ألعبها حالياً",
        "Completed" to "مكتملة",
        "Recently Added" to "أُضيفت مؤخراً",
        "Your library is empty" to "مكتبتك فارغة",
        "Add your first game to get started" to "أضف أول لعبة لتبدأ",
        "My Library" to "مكتبتي",
        "games collected" to "لعبة في مجموعتك",
        "Search your games..." to "ابحث في ألعابك...",
        "All" to "الكل",
        "Other" to "أخرى",
        "No games found" to "لا توجد ألعاب",
        "Try another search or add a game" to "جرّب بحثاً آخر أو أضف لعبة",
        "Playtime" to "وقت اللعب",
        "Last played" to "آخر لعب",
        "Never" to "أبداً",
        "Added" to "تاريخ الإضافة",
        "Games you want to play" to "ألعاب تتمنى لعبها",
        "Nothing here yet" to "لا شيء هنا بعد",
        "Games marked as Wishlist will appear here" to "الألعاب المضافة لقائمة الأمنيات ستظهر هنا",
        "Gaming Stats" to "إحصائيات اللعب",
        "Your gaming activity" to "نشاطك في الألعاب",
        "Total Games" to "إجمالي الألعاب",
        "Total Playtime" to "إجمالي وقت اللعب",
        "Completion" to "نسبة الإنجاز",
        "Game Status" to "حالة الألعاب",
        "Backlog" to "قائمة الانتظار",
        "On Hold" to "متوقفة مؤقتاً",
        "Gaming Wrapped" to "ملخص اللعب",
        "Most Played Game" to "أكثر لعبة لعباً",
        "Favorite Platform" to "المنصة المفضلة",
        "Customize your GameShelf" to "خصّص تطبيقك",
        "Appearance" to "المظهر",
        "Theme" to "الثيم",
        "Language" to "اللغة",
        "Preferences" to "التفضيلات",
        "Auto Track Playtime" to "تتبع وقت اللعب تلقائياً",
        "Notifications" to "الإشعارات",
        "Confirm Before Delete" to "تأكيد قبل الحذف",
        "Show Recently Played" to "عرض المضافة مؤخراً",
        "Compact Game Cards" to "كروت مصغّرة",
        "Show Playtime" to "عرض وقت اللعب",
        "Playtime Tracking" to "تتبع وقت اللعب",
        "Usage Access is enabled" to "صلاحية الاستخدام مفعّلة",
        "Usage Access permission is required" to "صلاحية الوصول للاستخدام مطلوبة",
        "Open Usage Access Settings" to "افتح إعدادات صلاحية الاستخدام",
        "Sync Playtime" to "مزامنة وقت اللعب",
        "Backup & Restore" to "النسخ الاحتياطي والاستعادة",
        "Export Backup" to "تصدير نسخة احتياطية",
        "Import Backup" to "استيراد نسخة احتياطية",
        "Add New Game" to "إضافة لعبة جديدة",
        "Edit Game" to "تعديل اللعبة",
        "Game Title" to "اسم اللعبة",
        "Please enter a game title" to "من فضلك اكتب اسم اللعبة",
        "Platform" to "المنصة",
        "Android Package Name (Optional)" to "اسم حزمة أندرويد (اختياري)",
        "Total Playtime (Minutes)" to "إجمالي وقت اللعب (بالدقائق)",
        "Add Game" to "إضافة اللعبة",
        "Save Changes" to "حفظ التعديلات",
        "Neon Nights" to "ليالي النيون",
        "Cyber Grid" to "شبكة سايبر",
        "Crimson Arena" to "ساحة القرمزي",
        "Matrix" to "ماتريكس",
        "Retro Arcade" to "أركيد كلاسيك",
        "Synthwave" to "سينث ويف"
    )
}
