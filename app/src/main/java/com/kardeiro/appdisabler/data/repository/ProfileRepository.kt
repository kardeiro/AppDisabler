package com.kardeiro.appdisabler.data.repository

import com.kardeiro.appdisabler.data.db.dao.ProfileDao
import com.kardeiro.appdisabler.data.db.entity.ProfileEntity
import com.kardeiro.appdisabler.data.db.entity.ProfileWithApps
import com.kardeiro.appdisabler.domain.model.Profile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProfileRepository(private val dao: ProfileDao) {

    fun getAllProfiles(): Flow<List<Profile>> {
        return dao.getAllProfilesWithApps().map { list ->
            list.map { (profile, apps) ->
                Profile(id = profile.id, name = profile.name, packageNames = apps.map { it.packageName })
            }
        }
    }

    suspend fun getProfileById(id: Long): Profile? {
        val entity = dao.getProfileById(id) ?: return null
        val packages = dao.getPackageNamesForProfile(id)
        return Profile(id = entity.id, name = entity.name, packageNames = packages)
    }

    suspend fun saveProfile(name: String, packageNames: List<String>): Long {
        return dao.saveProfileWithApps(ProfileEntity(name = name), packageNames)
    }

    suspend fun updateProfile(id: Long, name: String, packageNames: List<String>) {
        dao.renameProfile(id, name)
        dao.updateProfileApps(id, packageNames)
    }

    suspend fun renameProfile(id: Long, name: String) {
        dao.renameProfile(id, name)
    }

    suspend fun deleteProfile(id: Long) {
        dao.deleteProfile(id)
    }
}
