package com.naveenapps.expensemanager.feature.dashboard.notifications

import com.naveenapps.expensemanager.feature.dashboard.resources.Res
import com.naveenapps.expensemanager.feature.dashboard.resources.whats_new_1_4_26
import com.naveenapps.expensemanager.feature.dashboard.resources.whats_new_1_4_28
import com.naveenapps.expensemanager.feature.dashboard.resources.whats_new_1_4_29
import com.naveenapps.expensemanager.feature.dashboard.resources.whats_new_1_4_30
import com.naveenapps.expensemanager.feature.dashboard.resources.whats_new_1_4_31
import com.naveenapps.expensemanager.feature.dashboard.resources.whats_new_1_4_34
import com.naveenapps.expensemanager.feature.dashboard.resources.whats_new_1_4_35
import com.naveenapps.expensemanager.feature.dashboard.resources.whats_new_1_4_36
import com.naveenapps.expensemanager.feature.dashboard.resources.whats_new_1_4_39
import com.naveenapps.expensemanager.feature.dashboard.resources.whats_new_1_4_41
import com.naveenapps.expensemanager.feature.dashboard.resources.whats_new_1_4_43
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.StringArrayResource

/** One release's highlights: the version, when it came out, and its items in every language. */
data class WhatsNewRelease(
    val version: String,
    /** Places the notes among the insights in the notification centre. */
    val releasedOn: LocalDate,
    val items: StringArrayResource,
)

/**
 * Every release's "What's new", newest first; the notification centre shows them all.
 *
 * For a new release with notes: add a `whats_new_<version>` string-array (all 16 languages,
 * usually the same lines as `app/src/main/play/release-notes`) and put it at the top here. The
 * bell then shows a dot again for everyone who updated. A release without notes adds nothing,
 * so nobody gets a dot for nothing.
 */
val WHATS_NEW_RELEASES: List<WhatsNewRelease> = listOf(
    WhatsNewRelease(version = "1.4.43", releasedOn = LocalDate(2026, 12, 31), items = Res.array.whats_new_1_4_43),
    WhatsNewRelease(version = "1.4.41", releasedOn = LocalDate(2026, 12, 28), items = Res.array.whats_new_1_4_41),
    WhatsNewRelease(version = "1.4.39", releasedOn = LocalDate(2026, 12, 13), items = Res.array.whats_new_1_4_39),
    WhatsNewRelease(version = "1.4.36", releasedOn = LocalDate(2026, 12, 3), items = Res.array.whats_new_1_4_36),
    WhatsNewRelease(version = "1.4.35", releasedOn = LocalDate(2026, 12, 2), items = Res.array.whats_new_1_4_35),
    WhatsNewRelease(version = "1.4.34", releasedOn = LocalDate(2026, 11, 29), items = Res.array.whats_new_1_4_34),
    WhatsNewRelease(version = "1.4.31", releasedOn = LocalDate(2026, 11, 20), items = Res.array.whats_new_1_4_31),
    WhatsNewRelease(version = "1.4.30", releasedOn = LocalDate(2026, 11, 13), items = Res.array.whats_new_1_4_30),
    WhatsNewRelease(version = "1.4.29", releasedOn = LocalDate(2026, 11, 12), items = Res.array.whats_new_1_4_29),
    WhatsNewRelease(version = "1.4.28", releasedOn = LocalDate(2026, 11, 8), items = Res.array.whats_new_1_4_28),
    WhatsNewRelease(version = "1.4.26", releasedOn = LocalDate(2026, 11, 7), items = Res.array.whats_new_1_4_26),
)

/**
 * Whether this platform shows [WHATS_NEW_RELEASES]. The notes describe Android releases (widgets,
 * Google Play), so the iOS app shows none until it has its own (OpenSpec change add-ios-release-fixes).
 */
internal expect val showsReleaseNotes: Boolean

/** The newest notes; the bell's dot shows until this version has been opened. */
val LATEST_WHATS_NEW_VERSION: String = WHATS_NEW_RELEASES.first().version
