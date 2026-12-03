package io.appfactory.spoolledger.platform

import android.app.Activity

class PlatformInAppReviewHelper : InAppReviewHelper {
    override fun requestReviewIfEligible(activity: Activity) = Unit
}
