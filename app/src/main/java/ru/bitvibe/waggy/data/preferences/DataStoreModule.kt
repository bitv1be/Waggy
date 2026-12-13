package ru.bitvibe.waggy.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier
import javax.inject.Singleton

private const val WIDGET_PREFS = "widget_prefs"

private val Context.themeDataStore by preferencesDataStore(name = "theme_prefs")
private val Context.widgetDataStore by preferencesDataStore(
    name = WIDGET_PREFS,
    produceMigrations = { context -> listOf(SharedPreferencesMigration(context, WIDGET_PREFS)) },
)

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {

    @Provides
    @Singleton
    @ThemeDataStore
    fun provideThemeDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> = context.themeDataStore

    @Provides
    @Singleton
    @WidgetDataStore
    fun provideWidgetDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> = context.widgetDataStore
}

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ThemeDataStore

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class WidgetDataStore
