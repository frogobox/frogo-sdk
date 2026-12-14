package com.frogobox.sdk.util

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FrogoMusicTest {

    @Test
    fun testReleaseAfterLazyPlaybackAttemptCompletesCleanly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val music = FrogoMusic(context, 0)

        music.playMusic()
        music.pauseMusic()
        music.release()
    }

    @Test
    fun testReleaseWithoutPlaybackCompletesCleanly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val music = FrogoMusic(context, 0)

        music.release()
    }
}
