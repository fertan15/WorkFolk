package com.example.workfolk

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.workfolk.core.database.AppDatabase
import com.example.workfolk.core.database.dao.SavedGigDao
import com.example.workfolk.core.database.dao.SearchHistoryDao
import com.example.workfolk.core.database.entity.SavedGigEntity
import com.example.workfolk.core.database.entity.SearchHistoryEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomDatabaseTest {

    private lateinit var database: AppDatabase
    private lateinit var savedGigDao: SavedGigDao
    private lateinit var searchHistoryDao: SearchHistoryDao

    private val gig = SavedGigEntity(
        userId = "user1",
        gigId = "gig1",
        title = "Logo Design",
        freelancerName = "Dimas",
        priceBasic = 150000.0,
        thumbnailUrl = null,
        deliveryDays = 3
    )

    @Before
    fun setup() {

        val context =
            InstrumentationRegistry.getInstrumentation().targetContext

        database = Room.inMemoryDatabaseBuilder(
            context,
            AppDatabase::class.java
        ).build()

        savedGigDao = database.savedGigDao()
        searchHistoryDao = database.searchHistoryDao()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun testSaveGig() {

        runBlocking {

            savedGigDao.saveGig(gig)

            assertEquals(
                1,
                savedGigDao.getSavedGigCount("user1")
            )
        }
    }

    @Test
    fun testDuplicateBookmark() {

        runBlocking {

            savedGigDao.saveGig(gig)
            savedGigDao.saveGig(gig)

            assertEquals(
                1,
                savedGigDao.getSavedGigCount("user1")
            )
        }
    }

    @Test
    fun testRemoveGig() {

        runBlocking {

            savedGigDao.saveGig(gig)
            savedGigDao.removeGig("user1", "gig1")

            assertEquals(
                0,
                savedGigDao.getSavedGigCount("user1")
            )
        }
    }

    @Test
    fun testDifferentUserBookmarks() {

        runBlocking {

            savedGigDao.saveGig(gig)

            assertEquals(
                0,
                savedGigDao.getSavedGigCount("user2")
            )
        }
    }

    @Test
    fun testClearBookmarks() {

        runBlocking {

            savedGigDao.saveGig(gig)
            savedGigDao.saveGig(gig.copy(gigId = "gig2"))

            savedGigDao.clearSavedGigs("user1")

            assertEquals(
                0,
                savedGigDao.getSavedGigCount("user1")
            )
        }
    }

    @Test
    fun testSaveSearchHistory() {

        runBlocking {

            val history = SearchHistoryEntity(
                userId = "user1",
                keyword = "Logo Design"
            )

            searchHistoryDao.saveSearch(history)

            assertEquals(
                1,
                searchHistoryDao.getHistoryCount("user1")
            )
        }
    }

    @Test
    fun testDuplicateSearchHistory() {

        runBlocking {

            val history = SearchHistoryEntity(
                userId = "user1",
                keyword = "Logo Design"
            )

            searchHistoryDao.saveSearch(history)
            searchHistoryDao.saveSearch(history)

            assertEquals(
                1,
                searchHistoryDao.getHistoryCount("user1")
            )
        }
    }

    @Test
    fun testClearSearchHistory() {

        runBlocking {

            val history = SearchHistoryEntity(
                userId = "user1",
                keyword = "Website Development"
            )

            searchHistoryDao.saveSearch(history)

            searchHistoryDao.clearHistory("user1")

            assertEquals(
                0,
                searchHistoryDao.getHistoryCount("user1")
            )
        }
    }
}