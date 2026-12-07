package net.thunderbird.app.common.feature.account

import androidx.work.WorkerParameters
import app.k9mail.feature.account.setup.ui.autodiscovery.AppLanguageSwitcher
import com.fsck.k9.ui.base.AppLanguageManager
import net.thunderbird.app.common.account.data.DefaultLegacyAccountManager
import net.thunderbird.app.common.feature.account.usecase.DefaultDeleteAccount
import net.thunderbird.app.common.feature.account.usecase.DefaultGetDefaultAccountId
import net.thunderbird.feature.account.AccountRepository
import net.thunderbird.feature.account.settings.api.BackgroundAccountRemover
import net.thunderbird.feature.account.usecase.DeleteAccount
import net.thunderbird.feature.account.usecase.GetDefaultAccountId
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

internal val appCommonFeatureAccountDiModule = module {
    factory<GetDefaultAccountId> {
        DefaultGetDefaultAccountId(
            accountManager = get(),
        )
    }

    factory<DeleteAccount> {
        DefaultDeleteAccount(
            accountRepository = get(),
        )
    }

    factory<AccountRepository> {
        DefaultAccountRepository(
            accountManager = get<DefaultLegacyAccountManager>(),
        )
    }

    factory {
        AccountRemover(
            localStoreProvider = get(),
            messagingController = get(),
            backendManager = get(),
            localKeyStoreManager = get(),
            accountManager = get(),
            accountRepository = get(),
            unifiedInboxConfigurator = get(),
            avatarImageRepository = get(),
            messageStoreManager = get(),
            logger = get(),
        )
    }
    factory { (parameters: WorkerParameters) ->
        AccountRemoverWorker(
            accountRemover = get(),
            notificationController = get(),
            context = androidContext(),
            workerParams = parameters,
        )
    }
    factory<AppLanguageSwitcher> {
        val appLanguageManager = get<AppLanguageManager>()
        object : AppLanguageSwitcher {
            override fun currentLanguage(): String = appLanguageManager.getAppLanguage()
            override fun setLanguage(code: String) = appLanguageManager.setAppLanguage(code)
        }
    }
    factory<BackgroundAccountRemover> {
        DefaultBackgroundAccountRemover(
            context = androidContext(),
            accountManager = get(),
        )
    }
}
