package jp.aperture.signal

import android.app.Activity
import android.os.Bundle

class SignalActivity : Activity() {
    private lateinit var scope: ScopeView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        scope = ScopeView(this, SignalField(savedInstanceState?.getInt("pass", 1) ?: 1,
            savedInstanceState?.getInt("mask") ?: 0))
        setContentView(scope)
    }
    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("pass", scope.field.pass)
        outState.putInt("mask", scope.field.mask)
        super.onSaveInstanceState(outState)
    }
}
