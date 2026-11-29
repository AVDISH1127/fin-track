package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "FinTrack Member",
    val email: String? = null,
    val monthlyBudgetLimit: Double = 2000.0,
    val currencySymbol: String = "₹",
    val seededDemoData: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Transaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val merchant: String = "",
    val amount: Double = 0.0,
    val category: String = "Food & Dining",
    val paymentMethod: String = "Visa *4821",
    val statusTag: String = "Cleared",
    val monthKey: String = "2024-10",
    val dateLabel: String = "Today, Oct 24",
    val timeLabel: String = "12:00 PM",
    val occurredAtMillis: Long = 1729771200000L,
    val taxDeductible: Boolean = false,
    val recurring: Boolean = false,
    val note: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

fun Transaction.isSampleEntry(): Boolean = id.startsWith(FinTrackConstants.SEED_TXN_PREFIX)

data class FormattedDateTimeParts(
    val monthKey: String,
    val dateLabel: String,
    val timeLabel: String
)

object FinTrackConstants {
    const val SEED_TXN_PREFIX = "seed_txn_"

    const val LOGO_URL =
        "https://lh3.googleusercontent.com/aida/ALJJyrD2ugq40Ymz71HPmJqoh_Nb5QPGtllRrME9nHvHbic4rUf_WkJHAMW29Hj7E-w5sSzQm4RFy4N0UX0DtGfg2oPcwlTjeZd3FzYc1s4dDACkZJsVSZeY9mSKSK3-qxg1pUV-KeGRuCT5IAEWm6ikbiwgoEP4HVU22xvZSdZBXYMtdO2ABNyFzCrg8VniMhIKMhB5k_p3iuAyxiB0Z1o6h8XdenmdKZeYD1i4Y9bVIj4"
    const val DEFAULT_AVATAR_URL =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuDKE9Tp1B3HEneqbYcD_-VxYpUFbZFmg93DQHhbvIkjhyk0xgZiktERW0CWqAuf0kB46uAdz1xxfp8afBeXbgNgd8TPPpco27aCDd7HSD8NfXliWiRXkV05mYyQkL4eWdHvexUpDhHyIfbmTgBtEkbIJloRNp5kcIL8f96oRRe4U1iG9uShcYI-P6Vo_t033n6m4H2uo9FTkSb0qwstiu0pzIzJH3barEynIP4_JCI"

    val CATEGORIES = listOf(
        "Coffee",
        "Food & Dining",
        "Transport",
        "Grocery",
        "Bills",
        "Food & Drink",
        "Health",
        "Shopping",
        "Entertainment"
    )

    val PAYMENT_METHODS = listOf(
        "Visa *4821",
        "Apple Pay (*4821)",
        "Transit Pass (*4821)",
        "Checking *4821",
        "UPI AutoPay",
        "Cash"
    )

    val STATUS_TAGS = listOf(
        "Cleared",
        "Auto-categorized",
        "Personal",
        "Recurring",
        "HSA Tagged",
        "Pending"
    )

    val MONTH_OPTIONS = listOf(
        "2024-10" to "October 2024",
        "2024-09" to "September 2024",
        "2024-11" to "November 2024",
        "ALL" to "All Months"
    )

    fun monthDisplayName(monthKey: String): String {
        MONTH_OPTIONS.firstOrNull { it.first == monthKey }?.let { return it.second }
        return try {
            val parser = java.text.SimpleDateFormat("yyyy-MM", java.util.Locale.US)
            val formatter = java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale.US)
            val parsed = parser.parse(monthKey)
            if (parsed != null) formatter.format(parsed) else monthKey
        } catch (_: Exception) {
            monthKey
        }
    }

    fun formatDateTimeParts(epochMillis: Long): FormattedDateTimeParts {
        val date = java.util.Date(epochMillis)
        val locale = java.util.Locale.US
        val monthKey = java.text.SimpleDateFormat("yyyy-MM", locale).format(date)
        val timeLabel = java.text.SimpleDateFormat("hh:mm a", locale).format(date)

        val cal = java.util.Calendar.getInstance().apply { timeInMillis = epochMillis }
        val today = java.util.Calendar.getInstance()
        val yesterday = java.util.Calendar.getInstance().apply {
            add(java.util.Calendar.DAY_OF_YEAR, -1)
        }
        val monthDay = java.text.SimpleDateFormat("MMM dd", locale).format(date)
        val dateLabel = when {
            isSameDay(cal, today) -> "Today, $monthDay"
            isSameDay(cal, yesterday) -> "Yesterday, $monthDay"
            else -> java.text.SimpleDateFormat("EEE, MMM dd", locale).format(date)
        }
        return FormattedDateTimeParts(
            monthKey = monthKey,
            dateLabel = dateLabel,
            timeLabel = timeLabel
        )
    }

    private fun isSameDay(a: java.util.Calendar, b: java.util.Calendar): Boolean {
        return a.get(java.util.Calendar.YEAR) == b.get(java.util.Calendar.YEAR) &&
            a.get(java.util.Calendar.DAY_OF_YEAR) == b.get(java.util.Calendar.DAY_OF_YEAR)
    }

    /**
     * Initial starter transactions matching the Stitch FinTrack design, seeded once
     * into a newly registered user's Firestore ledger so every screen is immediately rich.
     */
    fun buildInitialSeedTransactions(userId: String): List<Transaction> = listOf(
        // Today, Oct 24 (Total: ₹42.80)
        Transaction(
            userId = userId,
            merchant = "Starbucks Reserve",
            amount = 6.75,
            category = "Coffee",
            paymentMethod = "Visa *4821",
            statusTag = "Cleared",
            monthKey = "2024-10",
            dateLabel = "Today, Oct 24",
            timeLabel = "08:42 AM",
            occurredAtMillis = 1729759320000L,
            taxDeductible = false,
            recurring = false,
            note = "Single-origin pour over before standup"
        ),
        Transaction(
            userId = userId,
            merchant = "Sweetgreen",
            amount = 16.45,
            category = "Food & Dining",
            paymentMethod = "Apple Pay (*4821)",
            statusTag = "Cleared",
            monthKey = "2024-10",
            dateLabel = "Today, Oct 24",
            timeLabel = "01:15 PM",
            occurredAtMillis = 1729775700000L,
            taxDeductible = false,
            recurring = false,
            note = "Harvest bowl lunch"
        ),
        Transaction(
            userId = userId,
            merchant = "Metro Transit Authority",
            amount = 19.60,
            category = "Transport",
            paymentMethod = "Transit Pass (*4821)",
            statusTag = "Cleared",
            monthKey = "2024-10",
            dateLabel = "Today, Oct 24",
            timeLabel = "06:04 PM",
            occurredAtMillis = 1729793040000L,
            taxDeductible = true,
            recurring = false,
            note = "Commuter rail pass top-up"
        ),
        // Yesterday, Oct 23 (Total: ₹68.20)
        Transaction(
            userId = userId,
            merchant = "Whole Foods Market",
            amount = 54.20,
            category = "Grocery",
            paymentMethod = "Visa *4821",
            statusTag = "Auto-categorized",
            monthKey = "2024-10",
            dateLabel = "Yesterday, Oct 23",
            timeLabel = "05:22 PM",
            occurredAtMillis = 1729704120000L,
            taxDeductible = false,
            recurring = false,
            note = "Weekly fresh produce and pantry"
        ),
        Transaction(
            userId = userId,
            merchant = "Uber Ride",
            amount = 14.00,
            category = "Transport",
            paymentMethod = "Visa *4821",
            statusTag = "Personal",
            monthKey = "2024-10",
            dateLabel = "Yesterday, Oct 23",
            timeLabel = "10:14 PM",
            occurredAtMillis = 1729721640000L,
            taxDeductible = false,
            recurring = false,
            note = "Evening ride downtown"
        ),
        // Mon, Oct 21 (Total: ₹112.40)
        Transaction(
            userId = userId,
            merchant = "Pacific Gas & Electric",
            amount = 78.40,
            category = "Bills",
            paymentMethod = "Checking *4821",
            statusTag = "Recurring",
            monthKey = "2024-10",
            dateLabel = "Mon, Oct 21",
            timeLabel = "09:00 AM",
            occurredAtMillis = 1729501200000L,
            taxDeductible = true,
            recurring = true,
            note = "Monthly electric & home office utility"
        ),
        Transaction(
            userId = userId,
            merchant = "Blue Bottle Coffee",
            amount = 5.50,
            category = "Food & Drink",
            paymentMethod = "Apple Pay (*4821)",
            statusTag = "Cleared",
            monthKey = "2024-10",
            dateLabel = "Mon, Oct 21",
            timeLabel = "08:10 AM",
            occurredAtMillis = 1729498200000L,
            taxDeductible = false,
            recurring = false,
            note = "New Orleans iced coffee"
        ),
        Transaction(
            userId = userId,
            merchant = "Walgreens Pharmacy",
            amount = 28.50,
            category = "Health",
            paymentMethod = "Visa *4821",
            statusTag = "HSA Tagged",
            monthKey = "2024-10",
            dateLabel = "Mon, Oct 21",
            timeLabel = "02:45 PM",
            occurredAtMillis = 1729521900000L,
            taxDeductible = true,
            recurring = false,
            note = "HSA-eligible pharmacy essentials"
        ),
        // Earlier October 2024 transactions to build out monthly reconciliation (~₹1,420.50 total)
        Transaction(
            userId = userId,
            merchant = "Equinox Wellness Club",
            amount = 245.00,
            category = "Health",
            paymentMethod = "Visa *4821",
            statusTag = "Recurring",
            monthKey = "2024-10",
            dateLabel = "Fri, Oct 18",
            timeLabel = "07:00 AM",
            occurredAtMillis = 1729234800000L,
            taxDeductible = false,
            recurring = true,
            note = "Monthly fitness membership"
        ),
        Transaction(
            userId = userId,
            merchant = "Trader Joe's Market",
            amount = 118.60,
            category = "Grocery",
            paymentMethod = "Apple Pay (*4821)",
            statusTag = "Cleared",
            monthKey = "2024-10",
            dateLabel = "Tue, Oct 15",
            timeLabel = "06:30 PM",
            occurredAtMillis = 1729017000000L,
            taxDeductible = false,
            recurring = false,
            note = "Mid-month groceries"
        ),
        Transaction(
            userId = userId,
            merchant = "Cloud Hosting & Fiber",
            amount = 165.00,
            category = "Bills",
            paymentMethod = "Checking *4821",
            statusTag = "Recurring",
            monthKey = "2024-10",
            dateLabel = "Thu, Oct 10",
            timeLabel = "10:00 AM",
            occurredAtMillis = 1728554400000L,
            taxDeductible = true,
            recurring = true,
            note = "Gigabit internet & workspace tools"
        ),
        Transaction(
            userId = userId,
            merchant = "Osteria Bella Dinner",
            amount = 142.50,
            category = "Food & Dining",
            paymentMethod = "Visa *4821",
            statusTag = "Cleared",
            monthKey = "2024-10",
            dateLabel = "Sat, Oct 05",
            timeLabel = "08:30 PM",
            occurredAtMillis = 1728160200000L,
            taxDeductible = false,
            recurring = false,
            note = "Team celebration dinner"
        ),
        Transaction(
            userId = userId,
            merchant = "Apple Store Online",
            amount = 526.00,
            category = "Shopping",
            paymentMethod = "Apple Pay (*4821)",
            statusTag = "Cleared",
            monthKey = "2024-10",
            dateLabel = "Wed, Oct 02",
            timeLabel = "11:20 AM",
            occurredAtMillis = 1727868000000L,
            taxDeductible = true,
            recurring = false,
            note = "USB-C workspace dock & accessories"
        ),
        // September 2024 Archive (Total: ₹1,482.80 -> October ₹1,420.50 is 4.2% down vs Sep!)
        Transaction(
            userId = userId,
            merchant = "Whole Foods Market",
            amount = 194.30,
            category = "Grocery",
            paymentMethod = "Visa *4821",
            statusTag = "Cleared",
            monthKey = "2024-09",
            dateLabel = "Sat, Sep 28",
            timeLabel = "04:15 PM",
            occurredAtMillis = 1727540100000L,
            taxDeductible = false,
            recurring = false,
            note = "September pantry restock"
        ),
        Transaction(
            userId = userId,
            merchant = "Pacific Gas & Electric",
            amount = 84.50,
            category = "Bills",
            paymentMethod = "Checking *4821",
            statusTag = "Recurring",
            monthKey = "2024-09",
            dateLabel = "Sat, Sep 21",
            timeLabel = "09:00 AM",
            occurredAtMillis = 1726909200000L,
            taxDeductible = true,
            recurring = true,
            note = "September utility cycle"
        ),
        Transaction(
            userId = userId,
            merchant = "Delta Regional Rail",
            amount = 389.00,
            category = "Transport",
            paymentMethod = "Visa *4821",
            statusTag = "Cleared",
            monthKey = "2024-09",
            dateLabel = "Sun, Sep 15",
            timeLabel = "07:45 AM",
            occurredAtMillis = 1726386300000L,
            taxDeductible = true,
            recurring = false,
            note = "Client summit travel pass"
        ),
        Transaction(
            userId = userId,
            merchant = "Artisan Roasters & Bistro",
            amount = 215.00,
            category = "Food & Dining",
            paymentMethod = "Apple Pay (*4821)",
            statusTag = "Cleared",
            monthKey = "2024-09",
            dateLabel = "Tue, Sep 10",
            timeLabel = "07:30 PM",
            occurredAtMillis = 1725996600000L,
            taxDeductible = false,
            recurring = false,
            note = "September dining ledger"
        ),
        Transaction(
            userId = userId,
            merchant = "Home Studio Ergonomics",
            amount = 600.00,
            category = "Shopping",
            paymentMethod = "Visa *4821",
            statusTag = "Cleared",
            monthKey = "2024-09",
            dateLabel = "Wed, Sep 04",
            timeLabel = "03:10 PM",
            occurredAtMillis = 1725462600000L,
            taxDeductible = true,
            recurring = false,
            note = "Standing desk converter"
        )
    )
}
