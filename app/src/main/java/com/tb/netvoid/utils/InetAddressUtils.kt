package com.tb.netvoid.utils

import java.net.Inet4Address
import java.net.Inet6Address
import java.net.InetAddress
import java.net.UnknownHostException

object InetAddressUtils {

    fun isValidAddressApi(ip: String?): Boolean {
        return isValidIpv4AddressApi(ip) || isValidIpv6AddressApi(ip)
    }

    fun isValidIpv4AddressApi(ip: String?): Boolean {
        if (ip.isNullOrEmpty()) return false

        return try {
            val inetAddress = InetAddress.getByName(ip)
            inetAddress is Inet4Address && inetAddress.hostAddress == ip
        } catch (_: UnknownHostException) {
            false
        }
    }

    fun isValidIpv6AddressApi(ip: String?): Boolean {
        if (ip.isNullOrEmpty()) return false

        return try {
            val inetAddress = InetAddress.getByName(ip)
            inetAddress is Inet6Address && inetAddress.hostAddress == ip
        } catch (_: UnknownHostException) {
            false
        }
    }

    fun isValidCidrApi(cidr: String?): Boolean {
        return isValidIpv4CidrApi(cidr) || isValidIpv6CidrApi(cidr)
    }

    fun isValidIpv4CidrApi(cidr: String?): Boolean {
        if (cidr.isNullOrEmpty()) return false

        val parts = cidr.split("/")
        if (parts.size != 2) return false

        val (ipPart, prefixPart) = parts
        if (!isValidIpv4AddressApi(ipPart)) return false

        return try {
            val prefix = prefixPart.toInt()
            prefix in 0..32
        } catch (_: NumberFormatException) {
            false
        }
    }

    fun isValidIpv6CidrApi(cidr: String?): Boolean {
        if (cidr.isNullOrEmpty()) return false

        val parts = cidr.split("/")
        if (parts.size != 2) return false

        val (ipPart, prefixPart) = parts
        if (!isValidIpv6AddressApi(ipPart)) return false

        return try {
            val prefix = prefixPart.toInt()
            prefix in 0..128
        } catch (_: NumberFormatException) {
            false
        }
    }

}