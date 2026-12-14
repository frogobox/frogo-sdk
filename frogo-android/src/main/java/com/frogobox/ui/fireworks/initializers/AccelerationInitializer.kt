package com.frogobox.ui.fireworks.initializers

import com.frogobox.ui.fireworks.Particle
import java.util.Random

class AccelerationInitializer(
    private val mMinValue: Float,
    private val mMaxValue: Float,
    private val mMinAngle: Int,
    private val mMaxAngle: Int
) : ParticleInitializer {

    override fun initParticle(p: Particle?, r: Random?) {
        if (p == null || r == null) return
        val minAngle = minOf(mMinAngle, mMaxAngle)
        val maxAngle = maxOf(mMinAngle, mMaxAngle)
        val angle = if (maxAngle == minAngle) {
            minAngle.toFloat()
        } else {
            (r.nextInt(maxAngle - minAngle) + minAngle).toFloat()
        }
        val angleInRads = (angle * Math.PI / 180f).toFloat()
        val value = r.nextFloat() * (mMaxValue - mMinValue) + mMinValue
        p.mAccelerationX = (value * Math.cos(angleInRads.toDouble())).toFloat()
        p.mAccelerationY = (value * Math.sin(angleInRads.toDouble())).toFloat()
    }

}