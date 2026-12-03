package sleepy.haven.browser.ui.sheets

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SettingsBrightness
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import sleepy.haven.browser.ui.theme.ZenType
import androidx.compose.ui.unit.sp
import sleepy.haven.browser.data.BrowserHistory
import sleepy.haven.browser.data.searchVisits
import sleepy.haven.browser.ui.screens.dayOf
import sleepy.haven.browser.ui.theme.liftBorder
import sleepy.haven.browser.ui.theme.liftRim
import java.text.DateFormat
import java.util.Calendar
import java.util.Date
import android.app.DownloadManager
import android.content.Intent
import sleepy.haven.browser.ui.browser.BrowserDownloadCentre
import sleepy.haven.browser.ui.browser.DownloadState
import sleepy.haven.browser.ui.browser.combinedDownloadFraction
import sleepy.haven.browser.ui.browser.downloadPercent
import sleepy.haven.browser.data.Bookmarks
import sleepy.haven.browser.ui.components.Favicon
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import sleepy.haven.browser.R
import sleepy.haven.browser.data.EssentialsColumns
import sleepy.haven.browser.data.KeptPageLifetime
import sleepy.haven.browser.data.SearchEngine
import sleepy.haven.browser.data.SearchEngines
import sleepy.haven.browser.data.ThemeMode
import sleepy.haven.browser.ui.PreferencesState
import sleepy.haven.browser.ui.components.DefaultBrowser
import sleepy.haven.browser.ui.components.rememberIsDefaultBrowser
import sleepy.haven.browser.ui.theme.LocalZenColors
import sleepy.haven.browser.ui.theme.ZenListGroup
import sleepy.haven.browser.ui.theme.ZenListItem
import sleepy.haven.browser.ui.theme.ZenListValue
import sleepy.haven.browser.ui.theme.ZenMenu
import sleepy.haven.browser.ui.theme.ZenMenuCheck
import sleepy.haven.browser.ui.theme.ZenMenuGroup
import sleepy.haven.browser.ui.theme.ZenSelectableMenuItem
import sleepy.haven.browser.ui.theme.ZenSwitchListItem

/** Small uppercase label above a card. */
@Composable
internal fun SettingsSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = LocalZenColors.current.ink.copy(alpha = 0.4f),
        modifier = Modifier.padding(start = 4.dp),
    )
}

/**
 * "Browser": three rows, each opening its own sub-screen. No values on the
 * right: the choices are made on the page, not previewed here.
 */
@Composable
internal fun SettingsBrowserSection(
    onOpenHistory: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenPages: () -> Unit,
    onOpenPrivacy: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SettingsSectionLabel(stringResource(R.string.settings_browser_section))

        ZenListGroup {
            SettingsNavRow(
                title = stringResource(R.string.history_title),
                icon = Icons.Outlined.History,
                onClick = onOpenHistory,
            )
            SettingsNavRow(
                title = stringResource(R.string.bookmarks_title),
                icon = Icons.Outlined.BookmarkBorder,
                onClick = onOpenBookmarks,
            )
            SettingsNavRow(
                title = stringResource(R.string.whats_new_item_downloads),
                icon = Icons.Outlined.Download,
                onClick = onOpenDownloads,
            )
            SettingsNavRow(
                title = stringResource(R.string.settings_search),
                icon = Icons.Outlined.Search,
                onClick = onOpenSearch,
            )
            SettingsNavRow(
                title = stringResource(R.string.settings_pages_tabs),
                icon = Icons.Outlined.BookmarkBorder,
                onClick = onOpenPages,
            )
            SettingsNavRow(
                title = stringResource(R.string.settings_privacy_blocking),
                icon = Icons.Outlined.Shield,
                onClick = onOpenPrivacy,
            )
        }
    }
}

@Composable
internal fun SettingsDownloadsBody() {
    val context = LocalContext.current
    val tasks by BrowserDownloadCentre.tasks.collectAsState()

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ZenListGroup {
            SettingsNavRow(
                title = stringResource(R.string.system_downloads),
                icon = Icons.Outlined.Folder,
                onClick = {
                    val intent = Intent(DownloadManager.ACTION_VIEW_DOWNLOADS)
                    runCatching { context.startActivity(intent) }
                },
            )
        }

        if (tasks.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsSectionLabel(stringResource(R.string.whats_new_item_downloads))
                ZenListGroup {
                    tasks.forEach { task ->
                        ZenListItem(
                            headline = task.name,
                            supportingText = when (task.state) {
                                is DownloadState.Downloading -> "Downloading... (${downloadPercent(combinedDownloadFraction(listOf(task))) ?: 0}%)"
                                is DownloadState.ChoosingLocation -> "Choosing location..."
                                is DownloadState.Saved -> "Saved"
                                is DownloadState.Failed -> "Failed"
                            },
                            leadingContent = {
                                Icon(
                                    imageVector = Icons.Outlined.Download,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp),
                                )
                            },
                            trailingContent = {
                                if (task.state is DownloadState.Downloading) {
                                    IconButton(onClick = { BrowserDownloadCentre.cancel(task.id) }) {
                                        Icon(Icons.Outlined.Close, contentDescription = "Cancel")
                                    }
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun SettingsBookmarksBody(onOpenUrl: (String) -> Unit) {
    val context = LocalContext.current
    val bookmarks by Bookmarks.bookmarks.collectAsState()

    if (bookmarks.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.bookmarks_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = LocalZenColors.current.ink.copy(alpha = 0.5f),
            )
        }
    } else {
        ZenListGroup {
            bookmarks.forEach { item ->
                ZenListItem(
                    headline = item.title.ifBlank { item.url },
                    supportingText = item.url,
                    onClick = { onOpenUrl(item.url) },
                    leadingContent = {
                        Favicon(urlString = item.url, size = 22.dp)
                    },
                    trailingContent = {
                        IconButton(onClick = { Bookmarks.removeBookmark(context, item.id) }) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Delete bookmark",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    },
                )
            }
        }
    }
}

@Composable
internal fun SettingsAppearanceSection(
    preferences: PreferencesState,
    onOpenTheme: () -> Unit,
) {
    val dark = preferences.themeMode.isDark(isSystemInDarkTheme())
    val mode = stringResource(preferences.themeMode.labelRes())
    val summary = if (dark && preferences.oledMode) {
        stringResource(R.string.settings_theme_summary_oled, mode)
    } else {
        mode
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SettingsSectionLabel(stringResource(R.string.settings_appearance_section))
        ZenListGroup {
            SettingsNavRow(
                title = stringResource(R.string.settings_theme),
                icon = Icons.Outlined.DarkMode,
                supportingText = summary,
                onClick = onOpenTheme,
            )
        }
    }
}

/**
 * The Theme sub-screen: device theme, light or dark, and, whenever the app
 * ends up dark, whether its surfaces are OLED black.
 */
@Composable
internal fun SettingsThemeBody(
    preferences: PreferencesState,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetOledMode: (Boolean) -> Unit,
) {
    val dark = preferences.themeMode.isDark(isSystemInDarkTheme())
    val selectedMark: @Composable () -> Unit = {
        Icon(
            imageVector = Icons.Outlined.Check,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
        )
    }
    ZenListGroup {
        for (mode in ThemeMode.entries) {
            val selected = mode == preferences.themeMode
            ZenListItem(
                headline = stringResource(mode.labelRes()),
                supportingText = when (mode) {
                    ThemeMode.SYSTEM -> stringResource(R.string.settings_theme_device_subtitle)
                    ThemeMode.LIGHT -> null
                    ThemeMode.DARK -> stringResource(R.string.settings_dark_mode_subtitle)
                },
                modifier = Modifier.semantics { this.selected = selected },
                onClick = { onSetThemeMode(mode) },
                leadingContent = {
                    Icon(
                        imageVector = when (mode) {
                            ThemeMode.SYSTEM -> Icons.Outlined.SettingsBrightness
                            ThemeMode.LIGHT -> Icons.Outlined.LightMode
                            ThemeMode.DARK -> Icons.Outlined.DarkMode
                        },
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                },
                trailingContent = if (selected) selectedMark else null,
            )
        }
    }
    if (dark) {
        ZenListGroup {
            ZenSwitchListItem(
                headline = stringResource(R.string.settings_oled_mode),
                supportingText = stringResource(R.string.settings_oled_mode_subtitle),
                icon = Icons.Outlined.DarkMode,
                checked = preferences.oledMode,
                onCheckedChange = onSetOledMode,
            )
        }
    }
}

private fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.SYSTEM -> R.string.settings_theme_device
    ThemeMode.LIGHT -> R.string.settings_theme_light
    ThemeMode.DARK -> R.string.settings_theme_dark
}

/**
 * The Search sub-screen: every engine in one list (custom ones with a delete
 * button), adding a new one, and whether the app opens into a search tab.
 */
@Composable
internal fun SettingsSearchBody(
    preferences: PreferencesState,
    onSetSearchEngine: (SearchEngine) -> Unit,
    onDeleteSearchEngine: (String) -> Unit,
    onOpenAddSearchEngine: () -> Unit,
    onSetOpenIntoSearch: (Boolean) -> Unit,
) {
    val customIds = preferences.customSearchEngines.map { it.id }.toSet()
    val engines = SearchEngines.builtIn + preferences.customSearchEngines

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SettingsSectionLabel(stringResource(R.string.settings_search_engine))

        ZenListGroup {
            engines.forEach { engine ->
                val isSelected = engine.id == preferences.searchEngine.id
                ZenListItem(
                    headline = engine.displayName,
                    onClick = { onSetSearchEngine(engine) },
                    modifier = Modifier.semantics { selected = isSelected },
                    leadingContent = {
                        Box(modifier = Modifier.size(22.dp), contentAlignment = Alignment.Center) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    },
                    trailingContent = if (engine.id in customIds) {
                        {
                            IconButton(
                                onClick = { onDeleteSearchEngine(engine.id) },
                                shapes = IconButtonDefaults.shapes(),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = stringResource(R.string.settings_search_engine_delete),
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    } else {
                        null
                    },
                )
            }

            ZenListItem(
                headline = stringResource(R.string.settings_search_engine_add_action),
                onClick = onOpenAddSearchEngine,
                leadingContent = {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                },
            )
        }
    }

    ZenListGroup {
        ZenSwitchListItem(
            headline = stringResource(R.string.settings_open_into_search),
            supportingText = stringResource(R.string.settings_open_into_search_subtitle),
            icon = Icons.Outlined.Keyboard,
            checked = preferences.openIntoSearch,
            onCheckedChange = onSetOpenIntoSearch,
        )
    }
}

/**
 * The Pages & tabs sub-screen: which pages survive, how long kept pages live,
 * whether tabs open in the default browser instead, and the system's browser
 * role.
 */
@Composable
internal fun SettingsPagesBody(
    preferences: PreferencesState,
    onSetKeepOnlyChosenPages: (Boolean) -> Unit,
    onSetKeptPageLifetime: (KeptPageLifetime) -> Unit,
    onSetAlwaysOpenExternally: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    // Asked in the role dialog or in the Settings app, so the rows update as
    // soon as the screen comes back.
    var isDefaultBrowser by rememberIsDefaultBrowser()
    val browserRoleLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        // The system granted or kept the role; read it back once it is gone.
        isDefaultBrowser = DefaultBrowser.isDefault(context)
    }

    ZenListGroup {
        ZenSwitchListItem(
            headline = stringResource(R.string.settings_keep_only_chosen),
            supportingText = stringResource(R.string.settings_keep_only_chosen_subtitle),
            icon = Icons.Outlined.BookmarkBorder,
            checked = preferences.keepOnlyChosenPages,
            onCheckedChange = onSetKeepOnlyChosenPages,
        )

        var lifetimeExpanded by remember { mutableStateOf(false) }
        Box(modifier = Modifier.fillMaxWidth()) {
            SettingsMenuRow(
                title = stringResource(R.string.settings_kept_lifetime),
                value = preferences.keptPageLifetime.label(),
                icon = Icons.Outlined.Schedule,
                onClick = { lifetimeExpanded = true },
            )
            Box(modifier = Modifier.align(Alignment.BottomEnd)) {
                ZenMenu(
                    expanded = lifetimeExpanded,
                    onDismissRequest = { lifetimeExpanded = false },
                ) {
                    val options = KeptPageLifetime.entries
                    ZenMenuGroup(index = 0, count = 1, transparent = true) {
                        options.forEachIndexed { index, option ->
                            ZenSelectableMenuItem(
                                selected = option == preferences.keptPageLifetime,
                                onClick = {
                                    onSetKeptPageLifetime(option)
                                    lifetimeExpanded = false
                                },
                                text = { Text(option.label()) },
                                index = index,
                                count = options.size,
                                selectedLeadingIcon = { ZenMenuCheck() },
                            )
                        }
                    }
                }
            }
        }
    }

    ZenListGroup {
        // As the default browser, "open in the default browser" would only
        // open Z-Sync again, so the row goes. The stored choice stays and
        // comes back with the row once another app takes the role.
        if (!isDefaultBrowser) {
            ZenSwitchListItem(
                headline = stringResource(R.string.settings_external_browser),
                icon = Icons.AutoMirrored.Outlined.OpenInNew,
                checked = preferences.alwaysOpenExternally,
                onCheckedChange = onSetAlwaysOpenExternally,
            )
        }

        DefaultBrowserRow(
            isDefault = isDefaultBrowser,
            onRequestDefault = { browserRoleLauncher.launch(DefaultBrowser.requestIntent(context)) },
        )
    }
}

/**
 * The Privacy & blocking sub-screen: the blocking switches for every site,
 * and clearing what websites stored.
 */
@Composable
internal fun SettingsPrivacyBody(onClearWebsiteData: () -> Unit) {
    var confirmClearData by remember { mutableStateOf(false) }
    if (confirmClearData) {
        AlertDialog(
            onDismissRequest = { confirmClearData = false },
            title = { Text(stringResource(R.string.settings_clear_website_data)) },
            text = { Text(stringResource(R.string.settings_clear_website_data_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmClearData = false
                        onClearWebsiteData()
                    },
                    shapes = ButtonDefaults.shapes(),
                ) { Text(stringResource(R.string.settings_clear_website_data)) }
            },
            dismissButton = {
                TextButton(
                    onClick = { confirmClearData = false },
                    shapes = ButtonDefaults.shapes(),
                ) {
                    Text(stringResource(R.string.common_cancel))
                }
            },
        )
    }

    SettingsContentBlockingBody()

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SettingsSectionLabel(stringResource(R.string.settings_website_data_section))

        ZenListGroup {
            SettingsActionRow(
                title = stringResource(R.string.settings_clear_website_data),
                icon = Icons.Outlined.DeleteOutline,
                onClick = { confirmClearData = true },
            )
        }
    }
}

/** Row that opens a sub-screen: icon, title, chevron. */
@Composable
private fun SettingsNavRow(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    supportingText: String? = null,
) {
    ZenListItem(
        headline = title,
        supportingText = supportingText,
        onClick = onClick,
        leadingContent = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
            )
        },
        trailingContent = {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        },
    )
}

/** "Layout": how the essentials grid looks. */
@Composable
internal fun SettingsLayoutSection(
    signedIn: Boolean,
    preferences: PreferencesState,
    onSetEssentialsColumns: (EssentialsColumns) -> Unit,
) {
    if (!AccountOnlySettings.showsEssentialsColumns(signedIn)) return

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SettingsSectionLabel(stringResource(R.string.settings_layout_section))

        ZenListGroup {
            var columnsExpanded by remember { mutableStateOf(false) }
            val columns = preferences.essentialsColumns

            Box(modifier = Modifier.fillMaxWidth()) {
                SettingsMenuRow(
                    title = stringResource(R.string.settings_essentials_columns),
                    value = columns.label(),
                    icon = Icons.Outlined.GridView,
                    onClick = { columnsExpanded = true },
                )
                Box(modifier = Modifier.align(Alignment.BottomEnd)) {
                    ZenMenu(
                        expanded = columnsExpanded,
                        onDismissRequest = { columnsExpanded = false },
                    ) {
                        val options = EssentialsColumns.entries
                        ZenMenuGroup(index = 0, count = 1, transparent = true) {
                            options.forEachIndexed { index, option ->
                                ZenSelectableMenuItem(
                                    selected = option == columns,
                                    onClick = {
                                        onSetEssentialsColumns(option)
                                        columnsExpanded = false
                                    },
                                    text = { Text(option.label()) },
                                    index = index,
                                    count = options.size,
                                    selectedLeadingIcon = { ZenMenuCheck() },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Row that opens a menu: icon, title, current value, drop-down caret. */
@Composable
private fun SettingsMenuRow(
    title: String,
    value: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    ZenListItem(
        headline = title,
        onClick = onClick,
        leadingContent = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
            )
        },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ZenListValue(value)
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Outlined.ArrowDropDown,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            }
        },
    )
}

/** "Default browser": the system's browser role, or the way to ask for it. */
@Composable
private fun DefaultBrowserRow(isDefault: Boolean, onRequestDefault: () -> Unit) {
    ZenListItem(
        headline = stringResource(R.string.settings_default_browser),
        supportingText = stringResource(R.string.settings_default_browser_subtitle),
        // Once held, the system decides; the row is a statement, not a button.
        onClick = if (isDefault) null else onRequestDefault,
        leadingContent = {
            Icon(
                imageVector = Icons.Outlined.Public,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
            )
        },
        trailingContent = {
            if (isDefault) {
                ZenListValue(stringResource(R.string.settings_default_browser_value))
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            }
        },
    )
}

/** Row that acts at once: icon, title, no value. */
@Composable
private fun SettingsActionRow(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    ZenListItem(
        headline = title,
        onClick = onClick,
        leadingContent = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
            )
        },
    )
}

/** "Automatic", or the bare number of essentials per row. */
@Composable
private fun KeptPageLifetime.label(): String = stringResource(
    when (this) {
        KeptPageLifetime.NEVER -> R.string.settings_kept_lifetime_never
        KeptPageLifetime.DAY -> R.string.settings_kept_lifetime_day
        KeptPageLifetime.WEEK -> R.string.settings_kept_lifetime_week
        KeptPageLifetime.MONTH -> R.string.settings_kept_lifetime_month
    },
)

@Composable
private fun EssentialsColumns.label(): String = when (this) {
    EssentialsColumns.AUTOMATIC -> stringResource(R.string.settings_essentials_columns_automatic)
    else -> storageValue
}

@Composable
internal fun SettingsHistoryBody(onOpenUrl: (String) -> Unit) {
    val zen = LocalZenColors.current
    val visits by BrowserHistory.visits.collectAsState()
    var query by remember { mutableStateOf("") }
    val found = remember(visits, query) { searchVisits(visits, query) }
    val days = remember(found) {
        val calendar = Calendar.getInstance()
        found.groupBy { dayOf(it.lastVisited, calendar) }.toList()
    }
    val dayFormat = remember { DateFormat.getDateInstance(DateFormat.FULL) }
    val timeFormat = remember { DateFormat.getTimeInstance(DateFormat.SHORT) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            leadingIcon = {
                Icon(Icons.Outlined.Search, contentDescription = null, tint = zen.ink.copy(alpha = 0.5f))
            },
            placeholder = {
                Text(
                    text = stringResource(R.string.history_search),
                    style = ZenType.rounded(15, FontWeight.Normal),
                    color = zen.ink.copy(alpha = 0.4f),
                )
            },
            textStyle = ZenType.rounded(15, FontWeight.Normal),
            shape = RoundedCornerShape(16.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = zen.lift,
                unfocusedContainerColor = zen.lift,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                cursorColor = zen.coral,
                focusedTextColor = zen.ink,
                unfocusedTextColor = zen.ink,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .border(liftBorder(), RoundedCornerShape(16.dp)),
        )

        if (found.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 48.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(
                        if (query.isBlank()) R.string.history_empty else R.string.history_no_results,
                    ),
                    style = ZenType.rounded(15, FontWeight.Medium),
                    color = zen.ink.copy(alpha = 0.55f),
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                days.forEach { (day, group) ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = dayFormat.format(Date(day)),
                            style = ZenType.rounded(12, FontWeight.SemiBold).copy(letterSpacing = 0.8.sp),
                            color = zen.ink.copy(alpha = 0.4f),
                            modifier = Modifier.padding(start = 4.dp, bottom = 4.dp),
                        )
                        val shape = RoundedCornerShape(16.dp)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .background(zen.lift)
                                .liftRim(shape),
                        ) {
                            group.forEachIndexed { index, visit ->
                                ZenListItem(
                                    headline = visit.title.ifEmpty { visit.host },
                                    supportingText = "${timeFormat.format(Date(visit.lastVisited))} · ${visit.displayAddress}",
                                    singleLine = true,
                                    onClick = { onOpenUrl(visit.url) },
                                    modifier = Modifier.background(zen.lift),
                                    leadingContent = { Favicon(urlString = visit.url, size = 26.dp) },
                                )
                                if (index < group.lastIndex) {
                                    HorizontalDivider(
                                        color = zen.ink.copy(alpha = 0.08f),
                                        thickness = 0.5.dp,
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


