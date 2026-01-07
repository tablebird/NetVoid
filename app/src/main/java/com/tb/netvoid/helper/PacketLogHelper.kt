package com.tb.netvoid.helper

import android.util.Log
import com.tb.netvoid.concurrent.FixedSizeLinkedQueue
import com.tb.netvoid.protocol.PacketHeader

object PacketLogHelper {
    val queue: FixedSizeLinkedQueue<PacketHeader> = FixedSizeLinkedQueue(20)

    fun logPacket(header: PacketHeader) {
        Log.d("PacketLogHelper", "logPacket: $header")
        queue.add(header)
    }

    fun getPackets(): List<PacketHeader> {
        return queue.toList()
    }

    fun clearPackets() {
        queue.clear()
    }
}
