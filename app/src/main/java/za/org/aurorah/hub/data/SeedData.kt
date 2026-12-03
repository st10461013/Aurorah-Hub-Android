package za.org.aurorah.hub.data

/** Simulated records (10 per collection) used to populate Firestore for the demo and testing. */
object SeedData {
    private val first = listOf("Thandi", "Sipho", "Aisha", "Pieter", "Naledi", "Imran", "Zanele", "Chantel", "Lwazi", "Fatima")
    private val last = listOf("Dlamini", "Jacobs", "Naidoo", "Botha", "Khumalo", "Adams", "Mokoena", "Petersen", "Ncube", "Davids")
    private val suburbs = listOf("Kuils River", "Blue Downs", "Eerste River", "Brackenfell", "Delft")
    private val skills = listOf("cooking", "logistics", "admin", "tutoring", "driving", "fundraising", "first aid", "sorting donations", "gardening", "communication")
    private val categories = listOf("Food parcel", "Clothing", "Education", "Logistics", "Household items")

    private fun name(i: Int) = "${first[i]} ${last[i]}"

    fun users() = (0 until 10).map {
        UserProfile(fullName = name(it), email = "${first[it].lowercase()}.${last[it].lowercase()}@example.com", role = "member")
    }

    fun volunteers() = (0 until 10).map {
        Volunteer(
            ownerUid = "seed", fullName = name(it), email = "${first[it].lowercase()}@example.com",
            phone = "08" + (2..9).random() + (1000000..9999999).random(),
            skills = "${skills[it]}, ${skills[(it + 3) % 10]}",
            availability = listOf("Weekends", "Weekday evenings", "Saturdays", "Flexible")[it % 4],
            suburb = suburbs[it % 5]
        )
    }

    fun needs() = (0 until 10).map {
        Need(
            ownerUid = "seed", fullName = name((it + 4) % 10), phone = "07" + (2..9).random() + (1000000..9999999).random(),
            suburb = suburbs[it % 5], category = categories[it % 5],
            description = "Household needs help with ${categories[it % 5].lowercase()} this month.",
            urgency = listOf("Low", "Medium", "High")[it % 3], householdSize = 2 + it % 6,
            status = if (it % 4 == 0) "Matched" else "Open"
        )
    }

    fun donations() = (0 until 10).map {
        Donation(
            ownerUid = "seed", donorName = name((it + 2) % 10),
            type = listOf("Money", "Food", "Clothing")[it % 3],
            amount = if (it % 3 == 0) 100.0 * (it + 1) else 0.0,
            paymentMethod = listOf("EFT", "Card", "Cash")[it % 3], status = "Received"
        )
    }

    fun news() = listOf(
        "Winter food parcel drive", "Volunteers needed this Saturday", "Thank you to our donors",
        "New community kitchen hours", "School uniform collection", "Meals served: monthly update",
        "Cape Town Together network meeting", "Blanket drive success", "Garden project launch", "Join the Aurorah app"
    ).map { NewsItem(title = it, body = "Aurorah Kuils River CAN update: $it. Contact us to get involved.") }
}
