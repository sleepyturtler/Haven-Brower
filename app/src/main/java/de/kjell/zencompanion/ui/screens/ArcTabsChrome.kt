package de.kjell.zencompanion.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import de.kjell.zencompanion.R
import de.kjell.zencompanion.data.EssentialsColumns
import de.kjell.zencompanion.sync.ZenSpaces
import de.kjell.zencompanion.ui.components.EssentialsGrid
import de.kjell.zencompanion.ui.components.ZenIconView
import de.kjell.zencompanion.ui.sheets.ZenSheet
import de.kjell.zencompanion.ui.sheets.settingsSheetPage
import de.kjell.zencompanion.ui.theme.LocalZenColors
import de.kjell.zencompanion.ui.theme.ZenType
import de.kjell.zencompanion.ui.theme.liftBorder
import kotlinx.coroutines.delay

/** What the tabs view can do to the desktop's tabs, handed down from the view model. */
class SpaceTabActions(
    val onDeleteTab: (String) -> Unit,
    val onRenameTab: (String, String) -> Unit,
    val onMoveTab: (String, String, String?) -> Unit,
    val onPinTab: (String, String) -> Unit,
    val onSelectSpace: (Int) -> Unit,
    val onRefresh: () -> Unit,
)

/**
 * The top of the tabs view: a small button that holds the spaces, and the
 * switch between normal and incognito tabs. Pressing the button shoots the
 * spaces out as chips. While a tab waits to be sent, a chip sends it.
 */
@Composable
internal fun TabsTopBar(
    spaces: List<ZenSpaces.ZenSpace>,
    selectedSpaceId: String,
    incognito: Boolean,
    showIncognitoSwitch: Boolean,
    chipsExpanded: Boolean,
    /** A tab is waiting for a chip. */
    sending: Boolean,
    onToggleChips: () -> Unit,
    onIncognitoChange: (Boolean) -> Unit,
    onChip: (ZenSpaces.ZenSpace) -> Unit,
    modifier: Modifier = Modifier,
) {
    val zen = LocalZenColors.current
    Column(modifier.fillMaxWidth().statusBarsPadding()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (!incognito && spaces.isNotEmpty()) {
                SpaceChipButton(
                    icon = spaces.firstOrNull { it.id == selectedSpaceId }?.icon,
                    onClick = onToggleChips,
                )
            }
            Spacer(Modifier.weight(1f))
            if (showIncognitoSwitch) {
                IncognitoSwitch(incognito = incognito, onChange = onIncognitoChange)
            }
        }
        AnimatedVisibility(
            visible = chipsExpanded && !incognito && spaces.isNotEmpty(),
            enter = EnterTransition.None,
            exit = fadeOut(tween(120)),
        ) {
            Column {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    spaces.forEachIndexed { index, space ->
                        SpaceChip(
                            space = space,
                            index = index,
                            selected = space.id == selectedSpaceId,
                            sending = sending,
                            onClick = { onChip(space) },
                        )
                    }
                }
                if (sending) {
                    Text(
                        text = stringResource(R.string.arc_send_hint),
                        style = ZenType.rounded(13, FontWeight.Medium),
                        color = zen.ink.copy(alpha = 0.7f),
                        modifier = Modifier.padding(start = 20.dp, top = 8.dp),
                    )
                }
            }
        }
    }
}

/** The compact button the chips come out of. Shows the current space's icon. */
@Composable
private fun SpaceChipButton(icon: String?, onClick: () -> Unit) {
    val zen = LocalZenColors.current
    val label = stringResource(R.string.arc_spaces_button)
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(zen.lift)
            .border(liftBorder(), CircleShape)
            .semantics { contentDescription = label }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (!icon.isNullOrEmpty()) {
            ZenIconView(icon = icon, size = 22.dp, foreground = zen.ink)
        } else {
            Icon(
                imageVector = Icons.Outlined.GridView,
                contentDescription = null,
                tint = zen.ink.copy(alpha = 0.8f),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/**
 * One space. Each chip springs out of the button: it starts small, pulled back
 * toward the button's edge, and the chips after it follow a beat later.
 */
@Composable
private fun SpaceChip(
    space: ZenSpaces.ZenSpace,
    index: Int,
    selected: Boolean,
    sending: Boolean,
    onClick: () -> Unit,
) {
    val zen = LocalZenColors.current
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(index * 40L)
        progress.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 380f))
    }
    val pullBackPx = with(LocalDensity.current) { (index * 104).dp.toPx() }
    val shape = RoundedCornerShape(50)
    val name = space.name.ifEmpty { stringResource(R.string.share_workspace) }
    val description = if (sending) stringResource(R.string.arc_send_to, name) else name
    Row(
        modifier = Modifier
            .graphicsLayer {
                val p = progress.value
                alpha = p.coerceIn(0f, 1f)
                val scale = 0.4f + 0.6f * p
                scaleX = scale
                scaleY = scale
                translationX = -(1f - p) * pullBackPx
            }
            .clip(shape)
            .background(if (selected && !sending) zen.ink.copy(alpha = 0.16f) else zen.lift)
            .border(liftBorder(), shape)
            .semantics { contentDescription = description }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (!space.icon.isNullOrEmpty()) {
            ZenIconView(icon = space.icon, size = 16.dp, foreground = zen.ink)
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = name,
            style = ZenType.rounded(14, FontWeight.SemiBold),
            color = zen.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Normal tabs or incognito tabs: two lists, one switch. */
@Composable
private fun IncognitoSwitch(incognito: Boolean, onChange: (Boolean) -> Unit) {
    val zen = LocalZenColors.current
    val shape = RoundedCornerShape(50)
    val incognitoLabel = stringResource(R.string.browser_incognito)
    Row(
        Modifier
            .clip(shape)
            .background(zen.lift)
            .border(liftBorder(), shape)
            .padding(3.dp),
    ) {
        SwitchSegment(selected = !incognito, onClick = { onChange(false) }) {
            Text(
                text = stringResource(R.string.arc_normal_tabs),
                style = ZenType.rounded(14, FontWeight.SemiBold),
                color = zen.ink,
            )
        }
        SwitchSegment(
            selected = incognito,
            onClick = { onChange(true) },
            modifier = Modifier.semantics { contentDescription = incognitoLabel },
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_incognito),
                contentDescription = null,
                tint = zen.ink,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun SwitchSegment(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val zen = LocalZenColors.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) zen.ink.copy(alpha = 0.16f) else Color.Transparent)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

/**
 * A space's desktop tabs: its essentials, pinned tabs and folders, and the
 * normal tabs when Zen syncs them. A tap opens a tab as a new page here; the
 * rows keep their own rename, move and close menus.
 */
@Composable
internal fun SpacePanel(
    space: ZenSpaces.ZenSpace,
    essentials: List<ZenSpaces.ZenTab>,
    essentialsColumns: EssentialsColumns,
    actions: SpaceTabActions,
    onOpenUrl: (String, String?) -> Unit,
    onDismiss: () -> Unit,
) {
    ZenSheet(onDismiss = onDismiss, skipPartiallyExpanded = true) {
        Column(Modifier.settingsSheetPage()) {
            SpacePageView(
                space = space,
                onDeleteTab = actions.onDeleteTab,
                onRenameTab = actions.onRenameTab,
                onMoveTab = { id, folderId -> actions.onMoveTab(id, space.id, folderId) },
                onPinTab = { id -> actions.onPinTab(id, space.id) },
                onOpenUrl = onOpenUrl,
                header = {
                    if (essentials.isNotEmpty()) {
                        EssentialsGrid(
                            tabs = essentials,
                            columns = essentialsColumns,
                            onOpenUrl = onOpenUrl,
                            onRenameTab = actions.onRenameTab,
                            modifier = Modifier.padding(bottom = 10.dp),
                        )
                    }
                },
            )
        }
    }
}
