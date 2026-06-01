package com.efoy.money.di

import android.content.Context
import androidx.room.Room
import com.efoy.money.data.local.EfoyDatabase
import com.efoy.money.data.local.dao.FinanceDao
import com.efoy.money.data.repository.FinanceRepositoryImpl
import com.efoy.money.domain.repository.AuthRepository
import com.efoy.money.domain.repository.FinanceRepository
import com.efoy.money.domain.repository.SettingsRepository
import com.efoy.money.data.repository.SettingsRepositoryImpl
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): EfoyDatabase {
        return Room.databaseBuilder(
            context,
            EfoyDatabase::class.java,
            "efoy_db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideFinanceDao(db: EfoyDatabase): FinanceDao = db.financeDao

    @Provides
    @Singleton
    fun provideFinanceRepository(
        firestore: com.google.firebase.firestore.FirebaseFirestore,
        auth: com.google.firebase.auth.FirebaseAuth?,
        dao: FinanceDao
    ): FinanceRepository {
        return if (auth != null) {
            com.efoy.money.data.repository.FirestoreFinanceRepositoryImpl(firestore, auth)
        } else {
            com.efoy.money.data.repository.FinanceRepositoryImpl(dao)
        }
    }

    @Provides
    @Singleton
    fun provideFirebaseAuth(): com.google.firebase.auth.FirebaseAuth? {
        return try {
            com.google.firebase.auth.FirebaseAuth.getInstance()
        } catch (e: Exception) {
            null
        }
    }

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance()
    }

    @Provides
    @Singleton
    fun provideFirebaseStorage(): FirebaseStorage {
        return FirebaseStorage.getInstance()
    }

    @Provides
    @Singleton
    fun provideAuthRepository(
        @ApplicationContext context: Context,
        firebaseAuth: FirebaseAuth?,
        storage: FirebaseStorage
    ): AuthRepository {
        return if (firebaseAuth != null) {
            com.efoy.money.data.repository.AuthRepositoryImpl(context, firebaseAuth, storage)
        } else {
            com.efoy.money.data.repository.MockAuthRepositoryImpl()
        }
    }

    @Provides
    @Singleton
    fun provideSettingsRepository(@ApplicationContext context: Context): SettingsRepository {
        return SettingsRepositoryImpl(context)
    }
}
