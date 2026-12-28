package com.a1h2m3ed.minbar.v2

/** أرقام عربية-هندية للعرض. */
fun ar(s: String): String = s.map { c ->
    if (c in '0'..'9') '٠' + (c - '0') else c
}.joinToString("")
