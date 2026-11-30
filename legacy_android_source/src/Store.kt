package com.zuryat.chickens

import android.content.Context

class Store(ctx: Context) {
    private val p = ctx.getSharedPreferences("zuryat", Context.MODE_PRIVATE)

    var price: String
        get() = p.getString("price", "") ?: ""
        set(v) { p.edit().putString("price", v).apply() }

    var sim: String
        get() = p.getString("sim", "") ?: ""
        set(v) { p.edit().putString("sim", v).apply() }
}
