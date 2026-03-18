package pl.matiu.keycloakconnectiontest.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class KeyCloakDi {

    @Provides
    @Singleton
    fun provideQuarkusApi(): KeyCloakApi {
        return Retrofit.Builder().baseUrl("http://10.0.2.2:8080/")
            .addConverterFactory(GsonConverterFactory.create())
            .build().create(KeyCloakApi::class.java)
    }

    @Provides
    @Singleton
    fun keycloakApiRepository(keyCloakApi: KeyCloakApi): KeyCloakRepository {
        return KeyCloakRepositoryImpl(keyCloakApi)
    }
}