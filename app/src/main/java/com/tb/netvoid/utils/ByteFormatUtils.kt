package com.tb.netvoid.utils

import com.tb.netvoid.ext.twoDecimal

object ByteFormatUtils {

    const val KILOBYTE = 1024

    fun parseByte(byte: Long, decimal: Int = 2): String {
        if (byte < KILOBYTE) {
            return byte.toString() + "B"
        }
        val kb = byte * 1.0 / KILOBYTE
        if (kb < KILOBYTE) {
            return kb.twoDecimal(decimal) + "KB"
        }
        val mb = kb / KILOBYTE
        if (mb < KILOBYTE) {
            return mb.twoDecimal(decimal) + "MB"
        }

        val gb = mb / KILOBYTE
        if (gb < KILOBYTE) {
            return gb.twoDecimal(decimal) + "GB"
        }

        val tb = gb / KILOBYTE
        if (tb < KILOBYTE) {
            return tb.twoDecimal(decimal) + "TB"
        }
        val pb = tb / KILOBYTE
        return pb.twoDecimal(decimal) + "PB"
    }

}
