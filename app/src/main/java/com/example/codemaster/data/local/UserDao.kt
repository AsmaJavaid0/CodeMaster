package com.example.codemaster.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

/**
 * Room DAO for querying and persisting user accounts in SQLite.
 */
@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Query("SELECT * FROM users WHERE email = :normalizedEmail LIMIT 1")
    suspend fun findByEmail(normalizedEmail: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun findById(userId: Long): UserEntity?

    @Query(
        "UPDATE users SET password_hash = :passwordHash, password_salt = :passwordSalt " +
            "WHERE email = :normalizedEmail"
    )
    suspend fun updatePasswordByEmail(
        normalizedEmail: String,
        passwordHash: String,
        passwordSalt: String
    ): Int
}
