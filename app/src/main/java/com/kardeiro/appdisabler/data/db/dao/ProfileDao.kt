package com.kardeiro.appdisabler.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.kardeiro.appdisabler.data.db.entity.ProfileAppEntity
import com.kardeiro.appdisabler.data.db.entity.ProfileEntity
import com.kardeiro.appdisabler.data.db.entity.ProfileWithApps
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {

    @Query("SELECT * FROM profiles ORDER BY name ASC")
    fun getAllProfiles(): Flow<List<ProfileEntity>>

    @Transaction
    @Query("SELECT * FROM profiles ORDER BY name ASC")
    fun getAllProfilesWithApps(): Flow<List<ProfileWithApps>>

    @Query("SELECT * FROM profiles WHERE id = :id")
    suspend fun getProfileById(id: Long): ProfileEntity?

    @Query("SELECT packageName FROM profile_apps WHERE profileId = :profileId")
    suspend fun getPackageNamesForProfile(profileId: Long): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ProfileEntity): Long

    @Query("UPDATE profiles SET name = :name WHERE id = :id")
    suspend fun renameProfile(id: Long, name: String)

    @Query("DELETE FROM profiles WHERE id = :id")
    suspend fun deleteProfile(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfileApps(apps: List<ProfileAppEntity>)

    @Query("DELETE FROM profile_apps WHERE profileId = :profileId")
    suspend fun deleteProfileApps(profileId: Long)

    @Transaction
    suspend fun saveProfileWithApps(profile: ProfileEntity, packageNames: List<String>): Long {
        val profileId = insertProfile(profile)
        deleteProfileApps(profileId)
        insertProfileApps(packageNames.map { ProfileAppEntity(profileId, it) })
        return profileId
    }

    @Transaction
    suspend fun updateProfileApps(profileId: Long, packageNames: List<String>) {
        deleteProfileApps(profileId)
        insertProfileApps(packageNames.map { ProfileAppEntity(profileId, it) })
    }
}
