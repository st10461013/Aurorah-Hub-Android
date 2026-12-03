package za.org.aurorah.hub.data

/*
 * Data classes mirror the ERD from Task 1 (Volunteers, CommunityNeeds, Donations, NewsFeed, Users).
 * Every property has a default value so Firestore can deserialise them (needs a no-arg constructor).
 */
data class UserProfile(
    val fullName: String = "",
    val email: String = "",
    val role: String = "member" // "member" or "admin"
)

data class Volunteer(
    val ownerUid: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val skills: String = "",        // comma separated, e.g. "cooking, logistics"
    val availability: String = "",
    val suburb: String = "",
    val status: String = "Active"
)

data class Need(
    val ownerUid: String = "",
    val fullName: String = "",
    val phone: String = "",
    val suburb: String = "",
    val category: String = "",      // Food parcel, Clothing, Education, Logistics ...
    val description: String = "",
    val urgency: String = "Medium", // Low / Medium / High
    val householdSize: Int = 1,
    val status: String = "Open",
    val dateSubmitted: Long = System.currentTimeMillis()
)

data class Donation(
    val ownerUid: String = "",
    val donorName: String = "",
    val type: String = "Money",     // Money / Food / Clothing
    val amount: Double = 0.0,
    val paymentMethod: String = "EFT",
    val status: String = "Pending",
    val date: Long = System.currentTimeMillis()
)

data class NewsItem(
    val title: String = "",
    val body: String = "",
    val date: Long = System.currentTimeMillis()
)
