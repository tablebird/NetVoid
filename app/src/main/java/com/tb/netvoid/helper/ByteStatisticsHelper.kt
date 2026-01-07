package com.tb.netvoid.helper

import java.util.concurrent.atomic.AtomicLong

object ByteStatisticsHelper {

    private val upByte: AtomicLong = AtomicLong(0)

    fun reset() {
        upByte.set(0)
    }

    fun getUpByte(): Long {
        return upByte.get()
    }

    fun addAndGetUpByte(int: Int): Long {
        return addAndGetUpByte(int.toLong())
    }

    fun addAndGetUpByte(long: Long): Long {
        return upByte.addAndGet(long)
    }

}