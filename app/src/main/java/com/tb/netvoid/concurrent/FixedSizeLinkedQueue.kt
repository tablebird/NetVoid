package com.tb.netvoid.concurrent

import java.util.concurrent.LinkedBlockingDeque

class FixedSizeLinkedQueue<E>(val fixedCapacity: Int) : LinkedBlockingDeque<E & Any>(fixedCapacity) {

    override fun add(e: E?): Boolean {
        if (size >= fixedCapacity) {
            pollFirst()
        }
        return super.add(e)
    }

    override fun addAll(c: Collection<E?>): Boolean {
        return super.addAll(c)
    }
}