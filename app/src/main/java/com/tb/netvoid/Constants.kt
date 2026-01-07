package com.tb.netvoid

object Constants {

    const val VPN_STOP_ACTION = "ACTION_STOP"

    const val ACTION_VPN_STATE_CHANGED = "com.tb.netvoid.VPN_STATE_CHANGED"
    const val EXTRA_VPN_STATE = "com.tb.netvoid.VPN_STATE"

    const val ACTION_CONTROL = "android.tb.netvoid.ACTION_CONTROL";
    const val ACTION_CONTROL_COMMAND = "command";

    const val INET_CIDR_SEPARATOR = "/"

    const val VPN_ADDRESS = "10.0.0.2/24\nfd00:1:2:3::2/64"
    const val VPN_ROUTE = "0.0.0.0/0\n::/0"
    const val VPN_DNS = "8.8.8.8\n2001:4860:4860::8888"

    const val BYTE_BUFFER_CAPACITY = 16 * 1024

    const val APPLICATION_MODE_DISALLOWED = "disallowed"
    const val APPLICATION_MODE_ALLOWED = "allowed"


    object Preference {
        const val KEY_BOOT_STARTUP = "boot_startup"

        const val KEY_ADDRESS = "address"

        const val KEY_ROUTES = "routes"

        const val KEY_DNS_SERVERS = "dns_servers"

        const val KEY_APPLICATION_MODE = "application_mode"

        const val KEY_APPLICATION_SELF = "application_self"

        const val KEY_APPLICATION_PACKAGES = "application_packages"

    }

    object Command {
        const val START = "start"

        const val STOP = "stop"

        const val SET_PREFERENCE = "set_preference"
    }
}