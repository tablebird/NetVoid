package com.tb.netvoid.protocol

enum class ProtocolType(val i: Int) {

    ICMP(1),
    TCP(6),
    UDP(17),
    ICMP6(58),
    OTHER(0xff);


    companion object {

        fun of(i: Int): ProtocolType {
            for (pt in ProtocolType.entries) {
                if (pt.i == i) {
                    return pt
                }
            }
            return OTHER
        }
    }
}