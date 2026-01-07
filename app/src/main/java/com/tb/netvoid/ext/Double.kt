package com.tb.netvoid.ext


fun Double.twoDecimal(decimal: Int = 2): String {
    return String.format("%.${decimal}f", this)
}