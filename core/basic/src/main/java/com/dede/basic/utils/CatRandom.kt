package com.dede.basic.utils

import java.security.SecureRandom

/**
 * Cat Eggs Random impl
 *
 * @author shhu
 * @since 2022/8/23
 */
object CatRandom {

    // SecureRandom is thread-safe and avoids a single fixed-seed PRNG per process.
    private val random: SecureRandom = SecureRandom()

    @JvmStatic
    fun nextSeed(): Long {
        // Mix monotonic nanoTime and wall-clock currentTimeMillis (shifted so it still varies
        // within the lower 48 bits used by java.util.Random.setSeed) to cover reboots,
        // deep sleep, snapshot-restored emulators, and low-entropy devices.
        val timeMix = System.nanoTime() xor (System.currentTimeMillis() shl 16)
        // AOSP uses Math.abs(ThreadLocalRandom.current().nextInt()).
        // Mask the sign bit instead of abs(): keeps the seed non-negative without folding
        // +x/-x into one value and without the abs(Long.MIN_VALUE) negative edge case.
        return (random.nextLong() xor timeMix) and Long.MAX_VALUE
    }

}