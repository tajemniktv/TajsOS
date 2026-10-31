package com.tajemniktv.tajos.data

import kotlin.test.Test
import kotlin.test.assertEquals

class UserProfileTest {

    @Test
    fun testToUserProfile_mapsCorrectly() {
        val entity = UserEntity(
            id = 10L,
            firstName = "Alice",
            lastName = "Smith",
            nickname = "Ali",
            email = "alice@example.com",
            avatarRef = "avatar.png",
            bio = "Hello",
            phoneNumber = "123456",
            birthDate = "2000-01-01",
            city = "New York",
            country = "USA",
            timezone = "UTC",
            occupation = "Engineer",
            website = "example.com",
            preferredGreeting = "Hi",
            displayNameFormat = "FIRST_NAME",
            createdAt = 1000L,
            updatedAt = 2000L
        )
        val profile = entity.toUserProfile()

        assertEquals(10L, profile.id)
        assertEquals("Alice", profile.firstName)
        assertEquals("Smith", profile.lastName)
        assertEquals("Ali", profile.nickname)
        assertEquals("alice@example.com", profile.email)
        assertEquals("avatar.png", profile.avatarRef)
        assertEquals("Hello", profile.bio)
        assertEquals("123456", profile.phoneNumber)
        assertEquals("2000-01-01", profile.birthDate)
        assertEquals("New York", profile.city)
        assertEquals("USA", profile.country)
        assertEquals("UTC", profile.timezone)
        assertEquals("Engineer", profile.occupation)
        assertEquals("example.com", profile.website)
        assertEquals("Hi", profile.preferredGreeting)
        assertEquals(UserDisplayNameFormat.FIRST_NAME, profile.displayNameFormat)
        assertEquals(1000L, profile.createdAt)
        assertEquals(2000L, profile.updatedAt)
    }

    @Test
    fun testToUserProfile_handlesInvalidDisplayNameFormat() {
        val entity = UserEntity(
            id = 1L,
            displayNameFormat = "INVALID_FORMAT",
            createdAt = 1000L,
            updatedAt = 2000L
        )
        val profile = entity.toUserProfile()
        assertEquals(UserDisplayNameFormat.NICKNAME, profile.displayNameFormat)
    }

    @Test
    fun testToEntity_withoutExisting_mapsCorrectly() {
        val profile = UserProfile(
            id = 10L,
            firstName = "  Alice  ",
            lastName = " Smith ",
            nickname = " Ali ",
            email = " alice@example.com ",
            avatarRef = "avatar.png",
            bio = " Hello ",
            phoneNumber = " 123456 ",
            birthDate = " 2000-01-01 ",
            city = " New York ",
            country = " USA ",
            timezone = " UTC ",
            occupation = " Engineer ",
            website = " example.com ",
            preferredGreeting = " Hi ",
            displayNameFormat = UserDisplayNameFormat.FIRST_NAME,
            createdAt = 1000L,
            updatedAt = 2000L
        )
        val entity = profile.toEntity(existing = null)

        assertEquals(10L, entity.id)
        assertEquals("Alice", entity.firstName)
        assertEquals("Smith", entity.lastName)
        assertEquals("Ali", entity.nickname)
        assertEquals("alice@example.com", entity.email)
        assertEquals("avatar.png", entity.avatarRef)
        assertEquals("Hello", entity.bio)
        assertEquals("123456", entity.phoneNumber)
        assertEquals("2000-01-01", entity.birthDate)
        assertEquals("New York", entity.city)
        assertEquals("USA", entity.country)
        assertEquals("UTC", entity.timezone)
        assertEquals("Engineer", entity.occupation)
        assertEquals("example.com", entity.website)
        assertEquals("Hi", entity.preferredGreeting)
        assertEquals("FIRST_NAME", entity.displayNameFormat)
        assertEquals(1000L, entity.createdAt)
        // updatedAt should be updated
        kotlin.test.assertTrue(entity.updatedAt >= 2000L)
    }

    @Test
    fun testToEntity_withExisting_preservesMetadata() {
        val existing = UserEntity(
            id = 55L,
            createdAt = 500L,
            updatedAt = 600L
        )
        val profile = UserProfile(
            id = 10L, // should be ignored
            nickname = "New Nick",
            createdAt = 1000L, // should be ignored
            updatedAt = 2000L
        )
        val entity = profile.toEntity(existing = existing)

        assertEquals(55L, entity.id)
        assertEquals("New Nick", entity.nickname)
        assertEquals(500L, entity.createdAt)
        kotlin.test.assertTrue(entity.updatedAt >= 2000L)
    }

    @Test
    fun testToEntity_blankNicknameFallback() {
        val profile = UserProfile(
            id = 1L,
            nickname = "   ",
            createdAt = 1000L,
            updatedAt = 2000L
        )
        val entity = profile.toEntity(existing = null)
        assertEquals("OPERATOR", entity.nickname)
    }

    @Test fun displayNameFormatsPreserveTheirFallbackAndWhitespaceContracts() {
        for ((case, expected, profile) in listOf(
            Triple("testResolveDisplayName_NicknameFormat", "Johnny", UserProfile( firstName = "John", lastName = "Doe", nickname = "Johnny", displayNameFormat = UserDisplayNameFormat.NICKNAME )),
            Triple("testResolveDisplayName_NicknameFallbackToFirstName", "John", UserProfile( firstName = "John", lastName = "Doe", nickname = "", displayNameFormat = UserDisplayNameFormat.NICKNAME )),
            Triple("testResolveDisplayName_NicknameFallbackToOperator", "OPERATOR", UserProfile( firstName = "", lastName = "Doe", nickname = "", displayNameFormat = UserDisplayNameFormat.NICKNAME )),
            Triple("testResolveDisplayName_FirstNameFormat", "John", UserProfile( firstName = "John", lastName = "Doe", nickname = "Johnny", displayNameFormat = UserDisplayNameFormat.FIRST_NAME )),
            Triple("testResolveDisplayName_FirstNameFallbackToNickname", "Johnny", UserProfile( firstName = "", lastName = "Doe", nickname = "Johnny", displayNameFormat = UserDisplayNameFormat.FIRST_NAME )),
            Triple("testResolveDisplayName_FirstNameFallbackToOperator", "OPERATOR", UserProfile( firstName = "", lastName = "Doe", nickname = "", displayNameFormat = UserDisplayNameFormat.FIRST_NAME )),
            Triple("testResolveDisplayName_FirstLastFormat", "John Doe", UserProfile( firstName = "John", lastName = "Doe", nickname = "Johnny", displayNameFormat = UserDisplayNameFormat.FIRST_LAST )),
            Triple("testResolveDisplayName_FirstLastFormat_MissingLastName", "John", UserProfile( firstName = "John", lastName = "", nickname = "Johnny", displayNameFormat = UserDisplayNameFormat.FIRST_LAST )),
            Triple("testResolveDisplayName_FirstLastFormat_MissingFirstName", "Doe", UserProfile( firstName = "", lastName = "Doe", nickname = "Johnny", displayNameFormat = UserDisplayNameFormat.FIRST_LAST )),
            Triple("testResolveDisplayName_FirstLastFallbackToNickname", "Johnny", UserProfile( firstName = "", lastName = "", nickname = "Johnny", displayNameFormat = UserDisplayNameFormat.FIRST_LAST )),
            Triple("testResolveDisplayName_FirstLastFallbackToOperator", "OPERATOR", UserProfile( firstName = "", lastName = "", nickname = "", displayNameFormat = UserDisplayNameFormat.FIRST_LAST )),
            Triple("testResolveDisplayName_FullNameFormat", "John Doe", UserProfile( firstName = "John", lastName = "Doe", nickname = "Johnny", displayNameFormat = UserDisplayNameFormat.FULL_NAME )),
            Triple("testResolveDisplayName_FullNameFallbackToNickname", "Johnny", UserProfile( firstName = "", lastName = "", nickname = "Johnny", displayNameFormat = UserDisplayNameFormat.FULL_NAME )),
            Triple("testResolveDisplayName_FullNameFallbackToOperator", "OPERATOR", UserProfile( firstName = "", lastName = "", nickname = "", displayNameFormat = UserDisplayNameFormat.FULL_NAME )),
            Triple("testResolveDisplayName_TrimsWhitespace", "John Doe", UserProfile( firstName = " John ", lastName = " Doe ", nickname = " Johnny ", displayNameFormat = UserDisplayNameFormat.FULL_NAME )),
            Triple("testResolveDisplayName_DefaultProfile", "OPERATOR", UserProfile())
        )) assertEquals(expected, profile.resolveDisplayName(), case)
    }
}
