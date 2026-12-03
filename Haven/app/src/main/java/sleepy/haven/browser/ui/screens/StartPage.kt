package sleepy.haven.browser.ui.screens

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import sleepy.haven.browser.R
import sleepy.haven.browser.ui.components.EyesIcons
import sleepy.haven.browser.data.BrowserHistory
import sleepy.haven.browser.data.PinnedPage
import sleepy.haven.browser.data.PinnedPages
import sleepy.haven.browser.ui.components.Favicon
import sleepy.haven.browser.ui.theme.LocalZenColors
import sleepy.haven.browser.ui.theme.ZenType

/**
 * The new-tab sheet overlays the current page or tab overview. A tap opens a
 * pinned or recent page directly in a new tab.
 */
@Composable
internal fun StartPage(
    onOpen: (String) -> Unit,
    onSubmit: (String) -> Unit,
    isPrivate: Boolean,
    onTogglePrivate: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val zen = LocalZenColors.current
    val pins by PinnedPages.pins.collectAsState()
    val visits by BrowserHistory.visits.collectAsState()
    val recent = remember(visits, isPrivate) { if (isPrivate) emptyList() else visits.take(30) }
    var query by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val dismissThreshold = with(LocalDensity.current) { 72.dp.toPx() }
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(onDismiss) {
                detectTapGestures { tap ->
                    if (tap.y < size.height * 0.28f) onDismiss()
                }
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(maxHeight * 0.72f)
                .align(Alignment.BottomCenter)
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .background(zen.background)
                .pointerInput(onDismiss, dismissThreshold, listState) {
                    var dragDistance = 0f
                    var beganAtTop = false
                    detectVerticalDragGestures(
                        onDragStart = {
                            dragDistance = 0f
                            beganAtTop = !listState.canScrollBackward
                        },
                        onVerticalDrag = { change, dragAmount ->
                            if (beganAtTop && (dragAmount > 0f || dragDistance > 0f)) {
                                dragDistance = (dragDistance + dragAmount).coerceAtLeast(0f)
                                change.consume()
                            }
                        },
                        onDragEnd = {
                            if (dragDistance >= dismissThreshold) onDismiss()
                        },
                        onDragCancel = { dragDistance = 0f },
                    )
                },
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp,
                    bottom = 24.dp,
                ),
            ) {
                item(key = "new-tab-search") {
                    StartPageSearchField(
                        query = query,
                        onQueryChange = { query = it },
                        onSubmit = onSubmit,
                        isPrivate = isPrivate,
                        onTogglePrivate = onTogglePrivate,
                    )
                }
                item(key = "search-gap") {
                    Spacer(Modifier.height(20.dp))
                }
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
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
    }
}

@Composable
private fun StartPageSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSubmit: (String) -> Unit,
    isPrivate: Boolean,
    onTogglePrivate: () -> Unit,
) {
    val zen = LocalZenColors.current
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val placeholder = stringResource(R.string.browser_search_placeholder)

    androidx.compose.runtime.LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(150L)
        focusRequester.requestFocus()
        keyboard?.show()
    }

    // The system speech recognizer (Google's, on Gboard devices) returns the
    // words; they land in the field so they can be fixed before searching.
    val dictation = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spoken.isNullOrEmpty()) {
                onQueryChange(spoken)
                focusRequester.requestFocus()
            }
        }
    }

    fun startDictation() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        try {
            dictation.launch(intent)
        } catch (_: ActivityNotFoundException) {
            // No recognizer on this device: the keyboard's own mic is still one tap away.
            focusRequester.requestFocus()
            keyboard?.show()
        }
    }

    fun submit() {
        val text = query.trim()
        if (text.isNotEmpty()) {
            onSubmit(text)
            focusManager.clearFocus()
            keyboard?.hide()
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = CircleShape,
        color = zen.lift,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .clickable { focusRequester.requestFocus() }
                .padding(start = 18.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = ZenType.rounded(16, FontWeight.Normal),
                        color = zen.ink.copy(alpha = 0.58f),
                        maxLines = 1,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                    textStyle = ZenType.rounded(16, FontWeight.Normal).copy(color = zen.ink),
                    cursorBrush = SolidColor(zen.ink),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { submit() }),
                )
            }
            IconButton(onClick = ::startDictation) {
                Icon(
                    imageVector = Icons.Outlined.Mic,
                    contentDescription = stringResource(R.string.browser_voice_input),
                    tint = zen.ink.copy(alpha = 0.55f),
                    modifier = Modifier.size(22.dp),
                )
            }
            IconButton(onClick = onTogglePrivate) {
                Icon(
                    painter = if (isPrivate) {
                        androidx.compose.ui.res.painterResource(R.drawable.ic_incognito)
                    } else {
                        rememberVectorPainter(EyesIcons.Open)
                    },
                    contentDescription = stringResource(R.string.browser_incognito),
                    tint = zen.ink.copy(alpha = 0.55f),
                    modifier = Modifier.size(22.dp),
                )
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
