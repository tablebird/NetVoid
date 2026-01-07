package com.tb.netvoid.run

import com.tb.netvoid.helper.ByteStatisticsHelper
import com.tb.netvoid.Constants
import com.tb.netvoid.helper.PacketLogHelper
import com.tb.netvoid.protocol.PacketHeader
import java.io.FileDescriptor
import java.io.FileInputStream
import java.nio.ByteBuffer

class VpnRunnable(val vpnFileDescriptor: FileDescriptor): Runnable {

    override fun run() {
        ByteStatisticsHelper.reset()
        PacketLogHelper.clearPackets()
        val input = FileInputStream(vpnFileDescriptor).channel
        try {
            var bufferToNetwork: ByteBuffer?
            while (!Thread.interrupted()) {
                bufferToNetwork = ByteBuffer.allocate(Constants.BYTE_BUFFER_CAPACITY)
                val read = input.read(bufferToNetwork)
                if (read > 0) {
                    val packetHeader = PacketHeader(bufferToNetwork)
                    PacketLogHelper.logPacket(packetHeader)

                    ByteStatisticsHelper.addAndGetUpByte(read)
                    bufferToNetwork.rewind()
                } else {
                    try {
                        Thread.sleep(10)
                    } catch (e: Exception) {
                    }
                }
            }
        } catch (e: Exception) {

        }
    }
}