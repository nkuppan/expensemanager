package com.naveenapps.expensemanager.feature.about

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.naveenapps.expensemanager.core.designsystem.em.EmCard
import com.naveenapps.expensemanager.core.designsystem.em.EmDivider
import com.naveenapps.expensemanager.core.designsystem.em.EmIconButton
import com.naveenapps.expensemanager.core.designsystem.em.EmScaffold
import com.naveenapps.expensemanager.core.designsystem.em.EmSettingItem
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTopBar
import com.naveenapps.expensemanager.core.designsystem.em.EmTopBarNavigation
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.repository.ShareRepository
import com.naveenapps.expensemanager.feature.about.resources.Res
import com.naveenapps.expensemanager.feature.about.resources.about_email
import com.naveenapps.expensemanager.feature.about.resources.about_github
import com.naveenapps.expensemanager.feature.about.resources.about_instagram
import com.naveenapps.expensemanager.feature.about.resources.about_twitter
import com.naveenapps.expensemanager.feature.about.resources.about_us
import com.naveenapps.expensemanager.feature.about.resources.app_version
import com.naveenapps.expensemanager.feature.about.resources.developed_by
import com.naveenapps.expensemanager.feature.about.resources.ic_github
import com.naveenapps.expensemanager.feature.about.resources.ic_instagram
import com.naveenapps.expensemanager.feature.about.resources.ic_mail
import com.naveenapps.expensemanager.feature.about.resources.ic_twitter
import com.naveenapps.expensemanager.feature.about.resources.licenses
import com.naveenapps.expensemanager.feature.about.resources.privacy_policy
import com.naveenapps.expensemanager.feature.about.resources.terms_and_conditions
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun AboutScreen(
    shareRepository: ShareRepository,
    viewModel: AboutUsViewModel = org.koin.compose.viewmodel.koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    AboutUsScreenScaffoldView(appVersion = state.appVersion) {
        when (it) {
            AboutUsOption.ABOUT_US -> {
                shareRepository.openAboutUs()
            }

            AboutUsOption.TERMS -> {
                shareRepository.openTerms()
            }

            AboutUsOption.PRIVACY_POLICY -> {
                shareRepository.openPrivacy()
            }

            AboutUsOption.GITHUB -> {
                shareRepository.openGithub()
            }

            AboutUsOption.TWITTER -> {
                shareRepository.openTwitter()
            }

            AboutUsOption.INSTAGRAM -> {
                shareRepository.openInstagram()
            }

            AboutUsOption.MAIL -> {
                shareRepository.sendEmail(null)
            }

            AboutUsOption.LICENSES -> {
                viewModel.processAction(AboutAction.OpenLicense)
            }

            AboutUsOption.BACK -> {
                viewModel.processAction(AboutAction.ClosePage)
            }
        }
    }
}

@Composable
internal fun AboutUsScreenScaffoldView(
    appVersion: String = "",
    settingOptionSelected: ((AboutUsOption) -> Unit)? = null,
) {
    EmScaffold(
        topBar = {
            EmTopBar(
                title = stringResource(Res.string.about_us),
                navigation = EmTopBarNavigation.Back,
                onNavigationClick = {
                    settingOptionSelected?.invoke(AboutUsOption.BACK)
                },
            )
        },
    ) { innerPadding ->
        AboutUsScreenContent(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding),
            appVersion = appVersion,
            settingOptionSelected = settingOptionSelected,
        )
    }
}

@Composable
private fun AboutUsScreenContent(
    appVersion: String,
    modifier: Modifier = Modifier,
    settingOptionSelected: ((AboutUsOption) -> Unit)? = null,
) {
    Column(modifier = modifier) {
        EmCard(
            modifier = Modifier.padding(
                horizontal = EmTheme.spacing.lg,
                vertical = EmTheme.spacing.sm,
            ),
        ) {
            EmSettingItem(
                icon = Icons.Outlined.Info,
                title = stringResource(Res.string.about_us),
                onClick = {
                    settingOptionSelected?.invoke(AboutUsOption.ABOUT_US)
                },
            )
            EmDivider()
            EmSettingItem(
                icon = Icons.Outlined.Policy,
                title = stringResource(Res.string.terms_and_conditions),
                onClick = {
                    settingOptionSelected?.invoke(AboutUsOption.TERMS)
                },
            )
            EmDivider()
            EmSettingItem(
                icon = Icons.Outlined.PrivacyTip,
                title = stringResource(Res.string.privacy_policy),
                onClick = {
                    settingOptionSelected?.invoke(AboutUsOption.PRIVACY_POLICY)
                },
            )
            EmDivider()
            EmSettingItem(
                icon = Icons.Outlined.FolderOpen,
                title = stringResource(Res.string.licenses),
                onClick = {
                    settingOptionSelected?.invoke(AboutUsOption.LICENSES)
                },
            )
        }
        EmCard(
            modifier = Modifier.padding(
                horizontal = EmTheme.spacing.lg,
                vertical = EmTheme.spacing.sm,
            ),
        ) {
            DeveloperInfoView(appVersion, settingOptionSelected)
        }
    }
}

@Composable
private fun DeveloperInfoView(
    appVersion: String,
    settingOptionSelected: ((AboutUsOption) -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(EmTheme.spacing.lg),
    ) {
        EmText(
            text = stringResource(Res.string.developed_by),
            modifier = Modifier
                .wrapContentSize()
                .align(Alignment.CenterHorizontally),
        )
        Row(
            modifier = Modifier
                .wrapContentSize()
                .align(Alignment.CenterHorizontally)
                .padding(top = EmTheme.spacing.lg),
        ) {
            EmIconButton(
                painter = painterResource(Res.drawable.ic_github),
                contentDescription = stringResource(Res.string.about_github),
                onClick = { settingOptionSelected?.invoke(AboutUsOption.GITHUB) },
            )
            EmIconButton(
                painter = painterResource(Res.drawable.ic_twitter),
                contentDescription = stringResource(Res.string.about_twitter),
                onClick = { settingOptionSelected?.invoke(AboutUsOption.TWITTER) },
            )
            EmIconButton(
                painter = painterResource(Res.drawable.ic_instagram),
                contentDescription = stringResource(Res.string.about_instagram),
                onClick = { settingOptionSelected?.invoke(AboutUsOption.INSTAGRAM) },
            )
            EmIconButton(
                painter = painterResource(Res.drawable.ic_mail),
                contentDescription = stringResource(Res.string.about_email),
                onClick = { settingOptionSelected?.invoke(AboutUsOption.MAIL) },
            )
        }
        EmText(
            text = stringResource(Res.string.app_version, appVersion.ifBlank { "1.0.0" }),
            modifier = Modifier
                .wrapContentSize()
                .align(Alignment.CenterHorizontally)
                .padding(top = EmTheme.spacing.lg),
        )
    }
}

internal enum class AboutUsOption {
    BACK,
    ABOUT_US,
    TERMS,
    PRIVACY_POLICY,
    LICENSES,
    GITHUB,
    TWITTER,
    INSTAGRAM,
    MAIL,
}
