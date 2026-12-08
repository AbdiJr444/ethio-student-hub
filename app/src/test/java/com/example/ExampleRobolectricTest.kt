package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.StudentHubSeedData
import com.example.domain.SecurityUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read app name from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Student Hub", appName)
  }

  @Test
  fun `password hashing is never plaintext and verifies accurately`() {
    val raw = "student123"
    val hashed = SecurityUtils.hashPassword(raw)
    assertNotEquals(raw, hashed)
    assertTrue(SecurityUtils.verifyPassword(raw, hashed))
    assertFalse(SecurityUtils.verifyPassword("wrongpass", hashed))
  }

  @Test
  fun `only freshman track is activated initially`() {
    val tracks = StudentHubSeedData.defaultAcademicTracks()
    val activeTracks = tracks.filter { it.isActivated }
    assertEquals(1, activeTracks.size)
    assertEquals("FRESHMAN", activeTracks.first().trackId)
  }
}
