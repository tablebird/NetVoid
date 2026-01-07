package com.tb.netvoid.protocol

import java.net.InetAddress
import java.nio.ByteBuffer

/**
 * A helper class to parse the IP header from a raw ByteBuffer.
 * It supports both IPv4 and IPv6.
 *
 * @param buffer The ByteBuffer containing the raw IP packet. The buffer's
 *               position should be at the start of the IP header.
 */
class PacketHeader(private val buffer: ByteBuffer) {

    // Read the first byte to determine the IP version (first 4 bits)
    val version: Int = (buffer.get(0).toInt() shr 4) and 0x0F
    val protocol: Int
    val sourceAddress: InetAddress?
    val destinationAddress: InetAddress?

    init {

        when (version) {
            4 -> { // IPv4
                // Protocol is at offset 9
                protocol = buffer.get(9).toInt() and 0xFF
                // Source Address is at offset 12 (4 bytes)
                sourceAddress = getAddress(12, 4)
                // Destination Address is at offset 16 (4 bytes)
                destinationAddress = getAddress(16, 4)
            }
            6 -> { // IPv6
                // Protocol (Next Header) is at offset 6
                protocol = buffer.get(6).toInt() and 0xFF
                // Source Address is at offset 8 (16 bytes)
                sourceAddress = getAddress(8, 16)
                // Destination Address is at offset 24 (16 bytes)
                destinationAddress = getAddress(24, 16)
            }
            else -> {
                // Not a valid IPv4 or IPv6 packet
                protocol = -1
                sourceAddress = null
                destinationAddress = null
            }
        }
    }

    private fun getAddress(offset: Int, size: Int): InetAddress? {
        return try {
            val addressBytes = ByteArray(size)
            // Temporarily move to the correct offset to read the address
            buffer.position(offset)
            buffer.get(addressBytes)
            InetAddress.getByAddress(addressBytes)
        } catch (e: Exception) { // Catches IndexOutOfBounds or UnknownHost
            null
        }
    }

    override fun toString(): String {
        val protocolType = ProtocolType.of(protocol)
        return "Packet: ${sourceAddress?.toString()} -> ${destinationAddress?.toString()}," +
                " version: $version," +
                " protocol: ${if (protocolType == ProtocolType.OTHER) protocolType.name + "(" + protocol + ")" else protocolType.name}"
    }
}