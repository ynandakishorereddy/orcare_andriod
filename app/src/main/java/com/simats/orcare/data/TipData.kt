package com.simats.orcare.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.vector.ImageVector
import java.util.Calendar

data class Tip(
    val id: Int,
    val title: String,
    val description: String,
    val category: String, // Hygiene, Food, Lifestyle, Myth Busting, Age 7-9
    val iconName: String, // Material Icon name
    val isSaved: Boolean = false
) {
    val icon: ImageVector
        get() = when (iconName) {
            "NightsStay" -> Icons.Rounded.NightsStay
            "Timer" -> Icons.Rounded.Timer
            "Brush" -> Icons.Rounded.Brush
            "Face" -> Icons.Rounded.Face
            "Loop" -> Icons.Rounded.Loop
            "AutoFixHigh" -> Icons.Rounded.AutoFixHigh
            "AutoMode" -> Icons.Rounded.AutoMode
            "CleaningServices" -> Icons.Rounded.CleaningServices
            "Gesture" -> Icons.Rounded.Gesture
            "HourglassEmpty" -> Icons.Rounded.HourglassEmpty
            "WaterDrop" -> Icons.Rounded.WaterDrop
            "Cookie" -> Icons.Rounded.Cookie
            "NoStubs" -> Icons.Rounded.Science
            "Sanitizer" -> Icons.Rounded.Sanitizer
            "Visibility" -> Icons.Rounded.Visibility
            "HealthAndSafety" -> Icons.Rounded.HealthAndSafety
            "Build" -> Icons.Rounded.Build
            "NoDrinks" -> Icons.Rounded.NoDrinks
            "Restaurant" -> Icons.Rounded.Restaurant
            "Security" -> Icons.Rounded.Security
            "ChildCare" -> Icons.Rounded.ChildCare
            "Cactus" -> Icons.Rounded.Spa
            "StuckUpper" -> Icons.Rounded.MoodBad // Fallback for grinding
            "Orange" -> Icons.Rounded.Grass // Fallback
            "Milk" -> Icons.Rounded.Water // Fallback
            "Air" -> Icons.Rounded.Air
            "FlashOn" -> Icons.Rounded.FlashOn
            "Bloodtype" -> Icons.Rounded.Bloodtype
            "Report" -> Icons.Rounded.Report
            "ChildFriendly" -> Icons.Rounded.ChildFriendly
            "Lightbulb" -> Icons.Rounded.Lightbulb
            "Medication" -> Icons.Rounded.Medication
            "Warning" -> Icons.Rounded.Warning
            else -> Icons.Rounded.Lightbulb
        }
}

object TipRepository {
    val categories = listOf("All", "Hygiene", "Food", "Lifestyle", "Myth Busting", "Age 7-9")
    
    val dailyBrushingTips = listOf(
        Tip(1, "Brush at Night", "Brush at night before sleeping — it is the most important brushing of the day.", "Hygiene", "NightsStay"),
        Tip(2, "2 Minutes Rule", "Brush for at least 2 minutes to ensure all surfaces are clean.", "Hygiene", "Timer"),
        Tip(3, "Soft Bristles", "Always use a soft-bristled toothbrush to protect your gums and enamel.", "Hygiene", "Brush"),
        Tip(4, "Tongue Cleaning", "Clean your tongue daily to remove bacteria and freshen breath.", "Hygiene", "Face"),
        Tip(5, "Replace Brush", "Replace your toothbrush every 3 months or after recovering from illness.", "Hygiene", "Loop"),
        Tip(6, "Fluoride Power", "Use fluoride toothpaste to strengthen enamel and prevent cavities.", "Hygiene", "AutoFixHigh"),
        Tip(7, "Spit, Don't Rinse", "Spit out excess toothpaste but don't rinse with water immediately.", "Hygiene", "AutoMode"),
        Tip(8, "Floss Daily", "Flossing removes plaque from between teeth where your brush can't reach.", "Hygiene", "CleaningServices"),
        Tip(9, "Gentle Motion", "Use gentle circular motions; scrubbing hard can damage gums.", "Hygiene", "Gesture"),
        Tip(10, "Wait After Eating", "Wait 30 minutes after eating acidic foods before brushing.", "Hygiene", "HourglassEmpty"),
        Tip(11, "Hydration", "Drink plenty of water to wash away food particles and keep saliva flowing.", "Food", "WaterDrop"),
        Tip(12, "Sugar Control", "Limit sugary snacks and drinks to mealtimes to reduce acid attacks.", "Food", "Cookie"),
        Tip(13, "Tobacco Warning", "Tobacco use significantly increases the risk of gum disease and oral cancer.", "Lifestyle", "NoStubs"),
        Tip(14, "Mouthwash", "Use an antimicrobial mouthwash to reduce plaque and gingivitis.", "Hygiene", "Sanitizer"),
        Tip(15, "Check Your Gums", "Healthy gums are pink and don't bleed. See a dentist if they do.", "Hygiene", "Visibility"),
        Tip(16, "Visit Dentist", "Regular dental check-ups every 6 months are key to prevention.", "Hygiene", "HealthAndSafety"),
        Tip(17, "Clean Between", "Use interdental brushes for larger gaps between teeth.", "Hygiene", "Build"),
        Tip(18, "Limit Soda", "Carbonated drinks, even sugar-free ones, can erode tooth enamel.", "Food", "NoDrinks"),
        Tip(19, "Healthy Snacks", "Choose cheese, yogurt, or crunchy veggies instead of chips.", "Food", "Restaurant"),
        Tip(20, "Protect Teeth", "Wear a mouthguard during contact sports to prevent injuries.", "Lifestyle", "Security"),
        Tip(21, "Kids Brushing", "Supervise children's brushing until they are about 7 or 8 years old.", "Age 7-9", "ChildCare"),
        Tip(22, "Dry Mouth?", "Chew sugar-free gum to stimulate saliva flow.", "Lifestyle", "Cactus"),
        Tip(23, "Stress & Teeth", "Stress can lead to teeth grinding. Talk to your dentist about a nightguard.", "Lifestyle", "MoodBad"),
        Tip(24, "Vitamin C", "Eat Vitamin C-rich foods like oranges for healthy gums.", "Food", "Air"),
        Tip(25, "Calcium", "Dairy products provide calcium needed to keep teeth strong.", "Food", "WaterDrop"),
        Tip(26, "Straw Trick", "Use a straw for sugary drinks to bypass teeth surfaces.", "Lifestyle", "Air"),
        Tip(27, "Whiten Safely", "Ask your dentist before trying home whitening remedies.", "Myth Busting", "AutoFixHigh"),
        Tip(28, "Bleeding Myth", "Bleeding gums need MORE gentle brushing, not less.", "Myth Busting", "Bloodtype"),
        Tip(29, "Hard Brushing", "Brushing harder does NOT clean better; it causes damage.", "Myth Busting", "Report"),
        Tip(30, "Baby Teeth", "Baby teeth are important for spacing adult teeth. Keep them clean!", "Age 7-9", "ChildFriendly")
    )

    val tipsList = dailyBrushingTips + listOf(
         Tip(31, "Whitening myths", "Lemon juice does not whiten teeth safely. It can damage enamel.", "Myth Busting", "Warning"),
         Tip(32, "Knocked-out tooth", "If a tooth is knocked out, keep it moist in milk and see a dentist within 30 mins.", "Hygiene", "Medication"),
         Tip(33, "Aspirin on gums", "Never place aspirin directly on gums; it causes chemical burns.", "Myth Busting", "Medication"),
         Tip(34, "Charcoal Warning", "Charcoal toothpaste can be abrasive and wear down enamel.", "Myth Busting", "Warning")
    )
    
    fun getDailyTip(): Tip {
        val calendar = Calendar.getInstance()
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        val index = (dayOfYear - 1) % dailyBrushingTips.size
        return dailyBrushingTips[index]
    }
}
