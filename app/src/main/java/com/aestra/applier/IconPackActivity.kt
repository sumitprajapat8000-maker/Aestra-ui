package com.aestra.applier

import android.app.Activity
import android.os.Bundle

// Launchers (Nova, Lawnchair, ADW) find the icon pack through this activity's intent filters.
class IconPackActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)
        finish()
    }
}
