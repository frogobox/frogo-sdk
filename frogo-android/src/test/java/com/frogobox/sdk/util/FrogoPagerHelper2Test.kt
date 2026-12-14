package com.frogobox.sdk.util

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FrogoPagerHelper2Test {

    @Test
    fun testAddFragmentWithoutTitleKeepsTitlesAligned() {
        val activity = Robolectric.buildActivity(FragmentActivity::class.java).setup().get()
        val helper = FrogoPagerHelper2(activity.supportFragmentManager, activity.lifecycle)

        val fragment1 = Fragment()
        val fragment2 = Fragment()
        val fragment3 = Fragment()

        helper.addFragment(fragment1)
        helper.addFragment(fragment2, "Second Tab")
        helper.addFragment(fragment3)

        assertEquals(3, helper.itemCount)
        assertEquals(3, helper.getFragments().size)
        assertEquals(3, helper.getTitles().size)

        assertEquals("", helper.getTitles()[0])
        assertEquals("Second Tab", helper.getTitles()[1])
        assertEquals("", helper.getTitles()[2])

        assertSame(fragment1, helper.createFragment(0))
        assertSame(fragment2, helper.createFragment(1))
        assertSame(fragment3, helper.createFragment(2))
    }
}
