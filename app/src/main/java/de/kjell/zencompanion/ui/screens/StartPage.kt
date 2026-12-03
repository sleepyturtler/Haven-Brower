package de.kjell.zencompanion.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import de.kjell.zencompanion.R
import de.kjell.zencompanion.data.BrowserHistory
import de.kjell.zencompanion.data.PinnedPage
import de.kjell.zencompanion.data.PinnedPages
import de.kjell.zencompanion.ui.components.Favicon
import de.kjell.zencompanion.ui.theme.LocalZenColors
import de.kjell.zencompanion.ui.theme.ZenType

/**
 * What a new page shows until something loads in it: the pages pinned on this
 * phone, then the recent history. A tap opens one; a long press on a pinned
 * page lets it go.
 */
@Composable
internal fun StartPage(
    onOpen: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val zen = LocalZenColors.current
    val pins by PinnedPages.pins.collectAsState()
    val visits by BrowserHistory.visits.collectAsState()
    val recent = remember(visits) { visits.take(30) }
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(zen.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 72.dp, bottom = 150.dp),
    ) {
        item(key = "pinned-label") {
            SectionLabel(stringResource(R.string.arc_pinned))
        }
        item(key = "pinned") {
            if (pins.isEmpty()) {
                Text(
                    text = stringResource(R.string.arc_pinned_empty),
                    style = ZenType.rounded(14, FontWeight.Medium),
                    color = zen.ink.copy(alpha = 0.55f),
                    modifier = Modifier.padding(bottom = 20.dp),
                )
            } else {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(bottom = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    pins.forEach { pin -> PinnedTile(pin, onOpen) }
                }
            }
        }
        if (recent.isNotEmpty()) {
            item(key = "history-label") {
                SectionLabel(stringResource(R.string.history_title))
            }
            items(recent, key = { it.url }) { visit ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpen(visit.url) }
                        .padding(vertical = 10.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Favicon(urlString = visit.url, size = 22.dp)
                    Spacer(Modifier.width(14.dp))
                    Text(
                        text = visit.title.ifEmpty { visit.displayAddress },
                        style = ZenType.rounded(16, FontWeight.Medium),
                        color = zen.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    val zen = LocalZenColors.current
    Text(
        text = text,
        style = ZenType.rounded(13, FontWeight.SemiBold),
        color = zen.ink.copy(alpha = 0.6f),
        modifier = Modifier.padding(bottom = 10.dp, start = 4.dp),
    )
}

@Composable
private fun PinnedTile(pin: PinnedPage, onOpen: (String) -> Unit) {
    val zen = LocalZenColors.current
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .width(84.dp)
            .clip(shape)
            .background(zen.lift)
            .pointerInput(pin.url) {
                detectTapGestures(
                    onTap = { onOpen(pin.url) },
                    onLongPress = { PinnedPages.remove(pin.url) },
                )
            }
            .padding(vertical = 12.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(32.dp), contentAlignment = Alignment.Center) {
            Favicon(urlString = pin.url, size = 28.dp)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = pin.title.ifEmpty { pin.url.substringAfter("://").removePrefix("www.").substringBefore('/') },
            style = ZenType.rounded(12, FontWeight.Medium),
            color = zen.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
