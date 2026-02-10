package com.nuwa.mesh.data

import android.content.Context
import android.util.Base64
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.nuwa.mesh.security.KeyManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.dataStore by preferencesDataStore(name = "nuwa_identity")

object IdentityKeys {
    val NODE_ID = stringPreferencesKey("node_id")
    val DISPLAY_NAME = stringPreferencesKey("display_name")
    val SOS_ENABLED = booleanPreferencesKey("sos_enabled")
    val PUBLIC_KEY = stringPreferencesKey("public_key")
    val PRIVATE_KEY = stringPreferencesKey("private_key")
    val PERMISSIONS_DONE = booleanPreferencesKey("permissions_done")
    val LIMITED_MODE = booleanPreferencesKey("limited_mode")
    val NETWORK_MODE = stringPreferencesKey("network_mode")
}

class IdentityDataStore(private val context: Context) {

    suspend fun createIdentity(displayName: String, sosEnabled: Boolean) {
        val keyPair = KeyManager.generate()
        val publicKeyString = Base64.encodeToString(keyPair.public.encoded, Base64.DEFAULT)
        val privateKeyString = Base64.encodeToString(keyPair.private.encoded, Base64.DEFAULT)

        context.dataStore.edit { prefs ->
            prefs[IdentityKeys.NODE_ID] = UUID.randomUUID().toString()
            prefs[IdentityKeys.DISPLAY_NAME] = displayName
            prefs[IdentityKeys.SOS_ENABLED] = sosEnabled
            prefs[IdentityKeys.PUBLIC_KEY] = publicKeyString
            prefs[IdentityKeys.PRIVATE_KEY] = privateKeyString
            prefs[IdentityKeys.PERMISSIONS_DONE] = false
            prefs[IdentityKeys.LIMITED_MODE] = false
            prefs[IdentityKeys.NETWORK_MODE] = NetworkMode.LIMITED.name
        }
    }

    val identityFlow: Flow<Identity?> = context.dataStore.data.map { prefs ->
        val id = prefs[IdentityKeys.NODE_ID] ?: return@map null
        val publicKeyString = prefs[IdentityKeys.PUBLIC_KEY] ?: return@map null
        val publicKeyBytes = Base64.decode(publicKeyString, Base64.DEFAULT)
        
        Identity(
            nodeId = id,
            displayName = prefs[IdentityKeys.DISPLAY_NAME] ?: "NUWA User",
            sosEnabled = prefs[IdentityKeys.SOS_ENABLED] ?: false,
            publicKey = publicKeyBytes,
            permissionsDone = prefs[IdentityKeys.PERMISSIONS_DONE] ?: false
        )
    }

    fun permissionsDoneFlow(): Flow<Boolean> {
        return context.dataStore.data.map { prefs ->
            prefs[IdentityKeys.PERMISSIONS_DONE] ?: false
        }
    }

    suspend fun setPermissionsDone() {
        context.dataStore.edit { prefs ->
            prefs[IdentityKeys.PERMISSIONS_DONE] = true
        }
    }

    suspend fun setLimitedMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[IdentityKeys.LIMITED_MODE] = enabled
        }
    }

    fun limitedModeFlow(): Flow<Boolean> {
        return context.dataStore.data.map { prefs ->
            prefs[IdentityKeys.LIMITED_MODE] ?: false
        }
    }

    suspend fun setNetworkMode(mode: NetworkMode) {
        context.dataStore.edit { prefs ->
            prefs[IdentityKeys.NETWORK_MODE] = mode.name
        }
    }

    fun networkModeFlow(): Flow<NetworkMode> {
        return context.dataStore.data.map { prefs ->
            val modeName = prefs[IdentityKeys.NETWORK_MODE] ?: NetworkMode.LIMITED.name
            NetworkMode.valueOf(modeName)
        }
    }
}
