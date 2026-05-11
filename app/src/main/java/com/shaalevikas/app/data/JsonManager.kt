package com.shaalevikas.app.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.shaalevikas.app.data.model.Need
import com.shaalevikas.app.data.model.NeedsResponse
import com.shaalevikas.app.data.model.User
import com.shaalevikas.app.data.model.UsersResponse
import java.io.File

/**
 * JsonManager handles all local JSON persistence.
 * On first launch, copies needs.json from assets → internal storage.
 * All subsequent reads/writes use the internal file only.
 * Crash safety: all operations are wrapped in try-catch with fallback values.
 * Never uses !! operator.
 */
object JsonManager {

    private const val NEEDS_FILE_NAME = "needs.json"
    private const val USERS_FILE_NAME = "users.json"
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    private fun getInternalFile(context: Context, fileName: String): File {
        return File(context.filesDir, fileName)
    }

    /**
     * Ensures the JSON files exist in internal storage.
     * Copies from assets on first run.
     */
    private fun ensureFileExists(context: Context, fileName: String, defaultEmptyJson: String) {
        val file = getInternalFile(context, fileName)
        if (!file.exists()) {
            try {
                val assetContent = context.assets.open(fileName).bufferedReader().readText()
                file.writeText(assetContent)
            } catch (e: Exception) {
                // Create empty structure if asset is missing
                try {
                    file.writeText(defaultEmptyJson)
                } catch (ex: Exception) {
                    // ignore
                }
            }
        }
    }

    /**
     * Load all needs from internal storage.
     * Returns empty list on any error.
     */
    fun loadNeeds(context: Context): List<Need> {
        return try {
            ensureFileExists(context, NEEDS_FILE_NAME, gson.toJson(NeedsResponse(mutableListOf())))
            val file = getInternalFile(context, NEEDS_FILE_NAME)
            val json = file.readText()
            val response = gson.fromJson(json, NeedsResponse::class.java)
            response?.needs ?: mutableListOf()
        } catch (e: Exception) {
            mutableListOf()
        }
    }

    /**
     * Save the full list of needs to internal storage.
     */
    fun saveNeeds(context: Context, needs: List<Need>): Boolean {
        return try {
            val file = getInternalFile(context, NEEDS_FILE_NAME)
            val response = NeedsResponse(needs.toMutableList())
            file.writeText(gson.toJson(response))
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Add a new need. Assigns a new unique ID.
     */
    fun addNeed(context: Context, need: Need): Boolean {
        return try {
            val needs = loadNeeds(context).toMutableList()
            val newId = (needs.maxOfOrNull { it.id } ?: 0) + 1
            val newNeed = need.copy(id = newId)
            needs.add(newNeed)
            saveNeeds(context, needs)
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Update an existing need by ID.
     */
    fun updateNeed(context: Context, need: Need): Boolean {
        return try {
            val needs = loadNeeds(context).toMutableList()
            val index = needs.indexOfFirst { it.id == need.id }
            if (index >= 0) {
                needs[index] = need
                saveNeeds(context, needs)
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Delete a need by ID.
     */
    fun deleteNeed(context: Context, id: Int): Boolean {
        return try {
            val needs = loadNeeds(context).toMutableList()
            val removed = needs.removeAll { it.id == id }
            if (removed) saveNeeds(context, needs) else false
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Get a single need by ID. Returns null if not found.
     */
    fun getNeedById(context: Context, id: Int): Need? {
        return try {
            loadNeeds(context).firstOrNull { it.id == id }
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Get all completed needs.
     */
    fun getCompletedNeeds(context: Context): List<Need> {
        return try {
            loadNeeds(context).filter { it.isCompleted }
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Get all active needs.
     */
    fun getActiveNeeds(context: Context): List<Need> {
        return try {
            loadNeeds(context).filter { !it.isCompleted }
        } catch (e: Exception) {
            emptyList()
        }
    }

    // --- User Operations ---

    fun loadUsers(context: Context): List<User> {
        return try {
            ensureFileExists(context, USERS_FILE_NAME, gson.toJson(UsersResponse(mutableListOf())))
            val file = getInternalFile(context, USERS_FILE_NAME)
            val json = file.readText()
            val response = gson.fromJson(json, UsersResponse::class.java)
            response?.users ?: mutableListOf()
        } catch (e: Exception) {
            mutableListOf()
        }
    }

    fun saveUsers(context: Context, users: List<User>): Boolean {
        return try {
            val file = getInternalFile(context, USERS_FILE_NAME)
            val response = UsersResponse(users.toMutableList())
            file.writeText(gson.toJson(response))
            true
        } catch (e: Exception) {
            false
        }
    }

    fun addUser(context: Context, user: User): User? {
        return try {
            val users = loadUsers(context).toMutableList()
            // Check if email already exists
            if (users.any { it.email.equals(user.email, ignoreCase = true) }) {
                return null
            }
            val newId = (users.maxOfOrNull { it.id } ?: 0) + 1
            val newUser = user.copy(id = newId)
            users.add(newUser)
            if (saveUsers(context, users)) newUser else null
        } catch (e: Exception) {
            null
        }
    }

    fun getUser(context: Context, email: String): User? {
        return try {
            loadUsers(context).firstOrNull { it.email.equals(email, ignoreCase = true) }
        } catch (e: Exception) {
            null
        }
    }

    fun getUserById(context: Context, id: Int): User? {
        return try {
            loadUsers(context).firstOrNull { it.id == id }
        } catch (e: Exception) {
            null
        }
    }
}
