package com.leilani.bolsillo.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.leilani.bolsillo.feature.movements.domain.PaymentMethod
import com.leilani.bolsillo.feature.movements.domain.Profile
import com.leilani.bolsillo.feature.movements.domain.ProfileFilter
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "preferencias")

data class UserPrefs(
    val profileFilter: ProfileFilter = ProfileFilter.ALL,
    val lastPaymentMethod: PaymentMethod = PaymentMethod.CASH,
    val lastProfile: Profile = Profile.PERSONAL,
)

@Singleton
class UserPreferences @Inject constructor(@ApplicationContext context: Context) {

    private val store = context.dataStore

    val prefs: Flow<UserPrefs> = store.data.map { p ->
        UserPrefs(
            profileFilter = p[PROFILE_FILTER].toEnum(ProfileFilter.ALL),
            lastPaymentMethod = p[LAST_PAYMENT].toEnum(PaymentMethod.CASH),
            lastProfile = p[LAST_PROFILE].toEnum(Profile.PERSONAL),
        )
    }

    suspend fun setProfileFilter(filter: ProfileFilter) = store.edit { it[PROFILE_FILTER] = filter.name }

    suspend fun rememberLastUsed(method: PaymentMethod, profile: Profile) = store.edit {
        it[LAST_PAYMENT] = method.name
        it[LAST_PROFILE] = profile.name
    }

    private companion object {
        val PROFILE_FILTER = stringPreferencesKey("profile_filter")
        val LAST_PAYMENT = stringPreferencesKey("last_payment_method")
        val LAST_PROFILE = stringPreferencesKey("last_profile")
    }
}

private inline fun <reified T : Enum<T>> String?.toEnum(default: T): T =
    this?.let { runCatching { enumValueOf<T>(it) }.getOrNull() } ?: default
