package io.appfactory.spoolledger.platform

import android.content.Context

object PlatformFactory {
    fun createEntitlementRepository(context: Context): EntitlementRepository =
        LocalPreviewEntitlementRepository(context)
}
