package net.thunderbird.app.common.startup

import android.app.Activity
import app.k9mail.feature.launcher.FeatureLauncherActivity
import app.k9mail.feature.launcher.FeatureLauncherTarget
import com.fsck.k9.activity.MessageHomeActivity
import net.thunderbird.core.android.account.LegacyAccount
import net.thunderbird.core.android.account.LegacyAccountManager
import net.thunderbird.core.common.provider.BrandNameProvider
import net.thunderbird.feature.account.settings.api.BackgroundAccountRemover

interface StartupRouter {
    fun routeToNextScreen(activity: Activity)
}

class DefaultStartupRouter(
    private val accountManager: LegacyAccountManager,
    private val accountRemover: BackgroundAccountRemover,
    private val brandNameProvider: BrandNameProvider,
) : StartupRouter {
    override fun routeToNextScreen(activity: Activity) {
        val accounts = accountManager.findAll()
        deleteIncompleteAccounts(accounts)

        val hasAccountSetup = accounts.any { it.isFinishedSetup }
        if (!hasAccountSetup) {
            val target = if (brandNameProvider.brandName == "MPN Mail") {
                FeatureLauncherTarget.AccountSetup
            } else {
                FeatureLauncherTarget.Onboarding
            }
            FeatureLauncherActivity.launch(activity, target)
        } else {
            MessageHomeActivity.launch(activity)
        }
    }

    private fun deleteIncompleteAccounts(accounts: List<LegacyAccount>) {
        accounts.filter { !it.isFinishedSetup }.forEach {
            accountRemover.removeAccountAsync(it.id)
        }
    }
}
