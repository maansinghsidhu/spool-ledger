package io.appfactory.spoolledger

import android.app.Application

class SpoolLedgerApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
