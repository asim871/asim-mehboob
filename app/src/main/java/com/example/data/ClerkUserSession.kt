package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ClerkUser(
    val id: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val avatarUrl: String,
    val clerkToken: String,
    val gamesPlayed: Int = 0,
    val totalWinnings: Long = 0, // In Rupees
    val highestLevelReached: Int = 0,
    val dailyStreak: Int = 1
) {
    val fullName: String get() = "$firstName $lastName".trim()
}

object ClerkAuthManager {
    private const val PREFS_NAME = "clerk_auth_prefs"
    private const val KEY_IS_LOGGED_IN = "is_logged_in"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_EMAIL = "email"
    private const val KEY_FIRST_NAME = "first_name"
    private const val KEY_LAST_NAME = "last_name"
    private const val KEY_AVATAR_URL = "avatar_url"
    private const val KEY_CLERK_TOKEN = "clerk_token"
    private const val KEY_GAMES_PLAYED = "games_played"
    private const val KEY_TOTAL_WINNINGS = "total_winnings"
    private const val KEY_HIGHEST_LEVEL = "highest_level"
    private const val KEY_STREAK = "streak"

    private val _currentUser = MutableStateFlow<ClerkUser?>(null)
    val currentUser: StateFlow<ClerkUser?> = _currentUser.asStateFlow()

    fun initialize(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val isLoggedIn = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
        if (isLoggedIn) {
            val user = ClerkUser(
                id = prefs.getString(KEY_USER_ID, "user_clerk_01") ?: "user_clerk_01",
                email = prefs.getString(KEY_EMAIL, "itsasim017@gmail.com") ?: "itsasim017@gmail.com",
                firstName = prefs.getString(KEY_FIRST_NAME, "Asim") ?: "Asim",
                lastName = prefs.getString(KEY_LAST_NAME, "Khan") ?: "Khan",
                avatarUrl = prefs.getString(KEY_AVATAR_URL, "https://api.dicebear.com/7.x/bottts/svg?seed=Asim") ?: "https://api.dicebear.com/7.x/bottts/svg?seed=Asim",
                clerkToken = prefs.getString(KEY_CLERK_TOKEN, "clerk_session_live_t92h83z") ?: "clerk_session_live_t92h83z",
                gamesPlayed = prefs.getInt(KEY_GAMES_PLAYED, 0),
                totalWinnings = prefs.getLong(KEY_TOTAL_WINNINGS, 0L),
                highestLevelReached = prefs.getInt(KEY_HIGHEST_LEVEL, 0),
                dailyStreak = prefs.getInt(KEY_STREAK, 1)
            )
            _currentUser.value = user
        } else {
            signInWithClerk(context, "itsasim017@gmail.com", "عاصم", "خان", "Asim")
        }
    }

    fun signInWithClerk(
        context: Context,
        email: String,
        firstName: String,
        lastName: String,
        avatarSeed: String = "Asim"
    ): ClerkUser {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val id = "clerk_usr_" + System.currentTimeMillis().toString().takeLast(6)
        val token = "sess_clerk_jwt_" + System.currentTimeMillis().toString().takeLast(8)
        val avatarUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=$avatarSeed"

        val user = ClerkUser(
            id = id,
            email = email,
            firstName = firstName,
            lastName = lastName,
            avatarUrl = avatarUrl,
            clerkToken = token,
            gamesPlayed = 0,
            totalWinnings = 0L,
            highestLevelReached = 0,
            dailyStreak = (1..5).random()
        )

        prefs.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putString(KEY_USER_ID, user.id)
            putString(KEY_EMAIL, user.email)
            putString(KEY_FIRST_NAME, user.firstName)
            putString(KEY_LAST_NAME, user.lastName)
            putString(KEY_AVATAR_URL, user.avatarUrl)
            putString(KEY_CLERK_TOKEN, user.clerkToken)
            putInt(KEY_GAMES_PLAYED, user.gamesPlayed)
            putLong(KEY_TOTAL_WINNINGS, user.totalWinnings)
            putInt(KEY_HIGHEST_LEVEL, user.highestLevelReached)
            putInt(KEY_STREAK, user.dailyStreak)
            apply()
        }

        _currentUser.value = user
        return user
    }

    fun updateGameStats(context: Context, winnings: Long, levelReached: Int) {
        val current = _currentUser.value ?: return
        val updatedGames = current.gamesPlayed + 1
        val updatedWinnings = current.totalWinnings + winnings
        val updatedHighest = maxOf(current.highestLevelReached, levelReached)
        
        val updatedUser = current.copy(
            gamesPlayed = updatedGames,
            totalWinnings = updatedWinnings,
            highestLevelReached = updatedHighest
        )

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().apply {
            putInt(KEY_GAMES_PLAYED, updatedGames)
            putLong(KEY_TOTAL_WINNINGS, updatedWinnings)
            putInt(KEY_HIGHEST_LEVEL, updatedHighest)
            apply()
        }
        
        _currentUser.value = updatedUser
    }

    fun signOut(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
        _currentUser.value = null
    }
}
