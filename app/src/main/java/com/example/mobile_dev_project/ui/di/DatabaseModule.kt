package com.example.mobile_dev_project.ui.di
import android.content.Context
import com.example.mobile_dev_project.ui.data.Book
import com.example.mobile_dev_project.ui.data.BookDao
import com.example.mobile_dev_project.ui.data.ChapterDao
import com.example.mobile_dev_project.ui.data.MetadataDao
import com.example.mobile_dev_project.ui.data.BookRepository
import com.example.mobile_dev_project.ui.data.BookRoomDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideBookRoomDatabase(@ApplicationContext context: Context):
            BookRoomDatabase {
        return BookRoomDatabase.getInstance(context)
    }

    @Provides
    fun provideBookDao(database: BookRoomDatabase): BookDao {
        return database.bookDao()
    }
    @Provides
    fun provideChapterDao(database: BookRoomDatabase): ChapterDao {
        return database.chapterDao()
    }
    @Provides
    fun provideMetadataDao(database: BookRoomDatabase): MetadataDao {
        return database.metadataDao()
    }
}