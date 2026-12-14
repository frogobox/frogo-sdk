package com.frogobox.composeui.fireworks

import android.graphics.drawable.AnimationDrawable
import android.graphics.drawable.BitmapDrawable

class AnimatedParticle(
    private val mAnimationDrawable: AnimationDrawable,
) : Particle() {

    private var mTotalTime: Int

    init {
        val frameCount = mAnimationDrawable.numberOfFrames
        if (frameCount > 0) {
            mImage = (mAnimationDrawable.getFrame(0) as? BitmapDrawable)?.bitmap
        }
        // If it is a repeating animation, calculate the time
        mTotalTime = 0
        for (i in 0 until frameCount) {
            mTotalTime += mAnimationDrawable.getDuration(i)
        }
    }

    override fun update(miliseconds: Long): Boolean {
        val active = super.update(miliseconds)
        val frameCount = mAnimationDrawable.numberOfFrames
        if (active && mTotalTime > 0 && frameCount > 0) {
            var animationElapsedTime: Long = 0
            var realMiliseconds = miliseconds - mStartingMilisecond
            if (realMiliseconds > mTotalTime) {
                realMiliseconds = if (mAnimationDrawable.isOneShot) {
                    return false
                } else {
                    realMiliseconds % mTotalTime
                }
            }
            for (i in 0 until frameCount) {
                animationElapsedTime += mAnimationDrawable.getDuration(i).toLong()
                if (animationElapsedTime > realMiliseconds) {
                    (mAnimationDrawable.getFrame(i) as? BitmapDrawable)?.bitmap?.let {
                        mImage = it
                    }
                    break
                }
            }
        }
        return active
    }
}