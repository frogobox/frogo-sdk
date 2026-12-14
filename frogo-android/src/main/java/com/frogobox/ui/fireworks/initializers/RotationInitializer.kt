package com.frogobox.ui.fireworks.initializers

import com.frogobox.ui.fireworks.Particle
import java.util.Random

class RotationInitializer(
    private val mMinAngle: Int,
    private val mMaxAngle: Int,
) : ParticleInitializer {

    override fun initParticle(p: Particle?, r: Random?) {
        if (p == null || r == null) return
        val minAngle = minOf(mMinAngle, mMaxAngle)
        val maxAngle = maxOf(mMinAngle, mMaxAngle)
        p.mInitialRotation =
            if (minAngle == maxAngle) minAngle.toFloat() else (r.nextInt(maxAngle - minAngle) + minAngle).toFloat()
    }

}