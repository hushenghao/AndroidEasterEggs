@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalFoundationApi::class,
)

package com.dede.android_eggs.cat_editor.gallery

import android.content.pm.PackageManager
import android.net.Uri
import android.os.Parcel
import android.os.Parcelable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.print.PrintHelper
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewModelScope
import androidx.navigation3.runtime.NavKey
import com.dede.android_eggs.cat_editor.R
import com.dede.android_eggs.cat_editor.editor.rememberCatPainter
import com.dede.android_eggs.cat_editor.editor.renderToBitmap
import com.dede.android_eggs.cat_editor.ui.CatShareSheet
import com.dede.android_eggs.cat_editor.util.CatShareCode
import com.dede.android_eggs.cat_editor.util.Utilities.toPrintBitmap
import com.dede.android_eggs.cat_editor.util.buildCommunityPostUrl
import com.dede.android_eggs.composable.appbar.HazeScaffold
import com.dede.android_eggs.composable.only
import com.dede.android_eggs.composable.plus
import com.dede.android_eggs.composable.rememberPermissionRequester
import com.dede.android_eggs.navigation.EasterEggsDestination
import com.dede.android_eggs.navigation.LocalNavigator
import com.dede.android_eggs.navigation.LocalResultStore
import com.dede.android_eggs.ui.composes.icons.rounded.Cat
import com.dede.basic.copy
import com.dede.basic.toast
import com.dede.basic.utils.ShareCatUtils
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import com.dede.android_eggs.resources.R as StringR

private const val EXPORT_BITMAP_SIZE = 600
private const val CONTEXT_ACTIONS_TIMEOUT_MS = 5_000L

internal data class CatGalleryResult(
    val seed: Long,
    val favoriteId: Long? = null,
) : Parcelable {

    override fun describeContents(): Int = 0

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeLong(seed)
        if (favoriteId != null) {
            dest.writeByte(1)
            dest.writeLong(favoriteId)
        } else {
            dest.writeByte(0)
        }
    }

    companion object {
        const val RESULT_KEY = "cat_gallery_result"

        @JvmField
        val CREATOR: Parcelable.Creator<CatGalleryResult> = object : Parcelable.Creator<CatGalleryResult> {
            override fun createFromParcel(source: Parcel): CatGalleryResult {
                val seed = source.readLong()
                val favoriteId = if (source.readByte() != 0.toByte()) {
                    source.readLong()
                } else {
                    null
                }
                return CatGalleryResult(seed = seed, favoriteId = favoriteId)
            }

            override fun newArray(size: Int): Array<CatGalleryResult?> {
                return arrayOfNulls(size)
            }
        }
    }
}

@Module
@InstallIn(SingletonComponent::class)
object CatGalleryScreen : EasterEggsDestination, EasterEggsDestination.Provider {
    override val route: NavKey = EasterEggsDestination.CatGallery()

    @Composable
    override fun Content(route: NavKey) {
        val galleryRoute = route as? EasterEggsDestination.CatGallery
        CatGalleryScreen(
            pickMode = galleryRoute?.pickMode ?: false,
            initialFilter = galleryRoute?.initialFilter,
        )
    }

    @IntoSet
    @Provides
    override fun provider(): EasterEggsDestination = this
}

internal data class CatGalleryUiState(
    val isLoading: Boolean = true,
    val totalCount: Int = 0,
    val countMap: Map<CatGallerySource, Int> = emptyMap(),
    val filteredCats: List<NekoGalleryCat> = emptyList(),
)

@HiltViewModel
internal class CatGalleryViewModel @Inject constructor(
    private val repository: NekoGalleryRepository,
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedSource = MutableStateFlow<CatGallerySource?>(null)

    private val catsWithCounts = repository.observeCats()
        .map { cats ->
            cats to cats.groupingBy { it.source }.eachCount()
        }
        .flowOn(Dispatchers.Default)

    val uiState: StateFlow<CatGalleryUiState> = combine(
        catsWithCounts,
        searchQuery,
        selectedSource,
    ) { (allCats, countMap), query, source ->
        CatGalleryUiState(
            isLoading = false,
            totalCount = allCats.size,
            countMap = countMap,
            filteredCats = filterNekoCats(allCats, query, source),
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CatGalleryUiState(),
        )

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun updateSelectedSource(source: CatGallerySource?) {
        selectedSource.value = source
    }

    fun deleteFavorite(favoriteId: Long) {
        viewModelScope.launch {
            repository.deleteFavorite(favoriteId)
        }
    }
}

@Composable
internal fun CatGalleryScreen(
    pickMode: Boolean = false,
    initialFilter: String? = null,
    viewModel: CatGalleryViewModel = hiltViewModel(),
) {
    val navigator = LocalNavigator.current
    val resultStore = LocalResultStore.current
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedFilterKey by rememberSaveable(initialFilter) { mutableStateOf(initialFilter) }
    var activeActionsKey by remember { mutableStateOf<String?>(null) }
    var shareSheetTarget by remember { mutableStateOf<NekoGalleryCat?>(null) }
    val exportActions = rememberGalleryCatExportActions()

    LaunchedEffect(activeActionsKey) {
        if (activeActionsKey != null) {
            delay(CONTEXT_ACTIONS_TIMEOUT_MS)
            activeActionsKey = null
        }
    }
    val selectedSource: CatGallerySource? = remember(selectedFilterKey) {
        when (selectedFilterKey) {
            null -> null
            EasterEggsDestination.CatGallery.FILTER_FAVORITES -> CatGallerySource.Favorite
            else -> NekoCatSource.entries.firstOrNull { it.name == selectedFilterKey }
                ?.let { CatGallerySource.Egg(it) }
        }
    }

    LaunchedEffect(searchQuery) {
        viewModel.updateSearchQuery(searchQuery)
    }
    LaunchedEffect(selectedSource) {
        viewModel.updateSelectedSource(selectedSource)
    }

    HazeScaffold(
        title = stringResource(StringR.string.cat_gallery),
        onBackClick = dropUnlessResumed(block = navigator::goBack),
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    contentPadding.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
                ),
        ) {
            CatGallerySearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                onSearch = { keyboardController?.hide() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )

            CatGalleryFilterRow(
                selectedSource = selectedSource,
                totalCount = uiState.totalCount,
                countMap = uiState.countMap,
                onSelectSource = { source ->
                    selectedFilterKey = when (source) {
                        null -> null
                        CatGallerySource.Favorite -> EasterEggsDestination.CatGallery.FILTER_FAVORITES
                        is CatGallerySource.Egg -> source.source.name
                    }
                },
            )

            val filteredCats = uiState.filteredCats
            when {
                uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize())
                }

                uiState.totalCount == 0 || filteredCats.isEmpty() -> {
                    val emptyMessage = stringResource(
                        if (uiState.totalCount == 0) {
                            StringR.string.cat_gallery_empty_title
                        } else {
                            StringR.string.cat_gallery_no_results
                        }
                    )
                    CatGalleryEmptyState(
                        message = emptyMessage,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(contentPadding.only(WindowInsetsSides.Bottom)),
                    )
                }

                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 108.dp),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = contentPadding.only(WindowInsetsSides.Bottom) +
                            PaddingValues(
                                start = 16.dp,
                                top = 8.dp,
                                end = 16.dp,
                                bottom = 16.dp,
                            ),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(
                            items = filteredCats,
                            key = { it.itemKey },
                            contentType = { "gallery_cat" },
                        ) { item ->
                            val itemKey = item.itemKey
                            val actionsVisible = activeActionsKey == itemKey
                            CatGalleryCard(
                                item = item,
                                actionsVisible = actionsVisible,
                                modifier = Modifier.animateItem(),
                                onClick = dropUnlessResumed {
                                    if (actionsVisible) {
                                        activeActionsKey = null
                                    } else if (pickMode) {
                                        keyboardController?.hide()
                                        resultStore.setResult(
                                            CatGalleryResult.RESULT_KEY,
                                            CatGalleryResult(
                                                seed = item.seed,
                                                favoriteId = item.favoriteId,
                                            ),
                                        )
                                        navigator.goBack()
                                    } else {
                                        keyboardController?.hide()
                                        navigator.navigate(
                                            EasterEggsDestination.CatEditor(
                                                seed = item.seed,
                                                favoriteId = item.favoriteId,
                                            )
                                        )
                                    }
                                },
                                onLongClick = {
                                    if (item.favoriteId != null) {
                                        activeActionsKey = if (actionsVisible) null else itemKey
                                    } else {
                                        activeActionsKey = null
                                        shareSheetTarget = item
                                    }
                                },
                                onShareClick = {
                                    activeActionsKey = null
                                    shareSheetTarget = item
                                },
                                onDeleteClick = item.favoriteId?.let { favoriteId ->
                                    {
                                        activeActionsKey = null
                                        viewModel.deleteFavorite(favoriteId)
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    val target = shareSheetTarget
    if (target != null) {
        CatShareSheet(
            visible = true,
            cat = target.cat,
            catName = target.name,
            onDismiss = { shareSheetTarget = null },
            onShareClick = { exportActions.share(target) },
            onSaveClick = { exportActions.save(target) },
            onPostToCommunityClick = { exportActions.postToCommunity(target) },
            onCopyShareLinkClick = {
                val shareLink = CatShareCode.encode(target.seed, target.cat.colors)
                context.copy(shareLink)
            },
            onCopySeedClick = {
                context.copy(target.seed.toString())
            },
            onPrintClick = { exportActions.print(target) },
        )
    }
}

@Composable
private fun CatGallerySearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = colorScheme.surfaceContainerHigh,
    ) {
        TextField(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            value = query,
            onValueChange = onQueryChange,
            placeholder = {
                Text(
                    text = stringResource(StringR.string.cat_gallery_search_hint),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Rounded.Clear,
                            contentDescription = null,
                        )
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearch() }),
            shape = CircleShape,
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                errorIndicatorColor = Color.Transparent,
                errorContainerColor = Color.Transparent,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
            ),
        )
    }
}

@Composable
private fun CatGalleryFilterRow(
    selectedSource: CatGallerySource?,
    totalCount: Int,
    countMap: Map<CatGallerySource, Int>,
    onSelectSource: (CatGallerySource?) -> Unit,
) {
    val allLabel = stringResource(StringR.string.cat_gallery_filter_all)
    val favoriteLabel = stringResource(StringR.string.cat_editor_action_favorite)
    val favoriteCount = countMap[CatGallerySource.Favorite] ?: 0
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 40.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilterChip(
                selected = selectedSource == null,
                onClick = { onSelectSource(null) },
                label = {
                    Text(
                        text = if (totalCount > 0) "$allLabel ($totalCount)" else allLabel,
                    )
                },
            )
            FilterChip(
                selected = selectedSource == CatGallerySource.Favorite,
                onClick = {
                    onSelectSource(
                        if (selectedSource == CatGallerySource.Favorite) null else CatGallerySource.Favorite
                    )
                },
                label = {
                    Text(
                        text = if (favoriteCount > 0) "$favoriteLabel ($favoriteCount)" else favoriteLabel,
                    )
                },
            )
            NekoCatSource.entries.forEach { source ->
                val eggSource = CatGallerySource.Egg(source)
                val count = countMap[eggSource] ?: 0
                FilterChip(
                    selected = selectedSource == eggSource,
                    onClick = {
                        onSelectSource(if (selectedSource == eggSource) null else eggSource)
                    },
                    label = {
                        Text(
                            text = if (count > 0) {
                                "${source.versionLabel} ($count)"
                            } else {
                                source.versionLabel
                            },
                        )
                    },
                )
            }
        }
    }
}

private class GalleryCatExportActions(
    val save: (NekoGalleryCat) -> Unit,
    val share: (NekoGalleryCat) -> Unit,
    val postToCommunity: (NekoGalleryCat) -> Unit,
    val print: (NekoGalleryCat) -> Unit,
)

@Composable
private fun rememberGalleryCatExportActions(): GalleryCatExportActions {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val newDiscussionUrl = context.getString(R.string.url_cat_community_new)
    val scope = rememberCoroutineScope()
    var isProcessing by remember { mutableStateOf(false) }

    fun executeSave(
        item: NekoGalleryCat,
        onCatSaved: ((uri: Uri, item: NekoGalleryCat) -> Unit)? = null,
    ) {
        if (isProcessing) {
            return
        }
        isProcessing = true
        scope.launch {
            try {
                val bitmap = withContext(Dispatchers.Default) {
                    item.cat.renderToBitmap(EXPORT_BITMAP_SIZE)
                }
                val uri = ShareCatUtils.saveCat(context, bitmap, item.name)
                if (uri != null) {
                    context.toast("🐱")
                    onCatSaved?.invoke(uri, item)
                } else {
                    context.toast("🚫")
                }
            } finally {
                isProcessing = false
            }
        }
    }

    val permissionRequester = rememberPermissionRequester(
        permissions = ShareCatUtils.storagePermissions,
        isNotRequire = ShareCatUtils.isNotRequireStoragePermissions,
        onDenied = { context.toast("🚫") },
    )

    fun runAfterSave(
        item: NekoGalleryCat,
        onCatSaved: ((uri: Uri, item: NekoGalleryCat) -> Unit)? = null,
    ) {
        if (!isProcessing) {
            permissionRequester.request { executeSave(item, onCatSaved) }
        }
    }

    val currentPrint: (NekoGalleryCat) -> Unit = { item ->
        if (!isProcessing) {
            if (!context.packageManager.hasSystemFeature(PackageManager.FEATURE_PRINTING)) {
                context.toast("🚫")
            } else {
                isProcessing = true
                scope.launch {
                    try {
                        val bitmap = withContext(Dispatchers.Default) {
                            item.cat.renderToBitmap(EXPORT_BITMAP_SIZE).toPrintBitmap()
                        }
                        PrintHelper(context).apply {
                            scaleMode = PrintHelper.SCALE_MODE_FIT
                        }.printBitmap(item.name, bitmap)
                    } catch (_: RuntimeException) {
                        context.toast("🚫")
                    } finally {
                        isProcessing = false
                    }
                }
            }
        }
    }

    return remember(context, uriHandler, newDiscussionUrl, isProcessing) {
        GalleryCatExportActions(
            save = { item -> runAfterSave(item) },
            share = { item ->
                val shareLink = CatShareCode.encode(item.seed, item.cat.colors)
                runAfterSave(item) { uri, target ->
                    ShareCatUtils.shareCatOnly(context, uri, target.name, shareLink)
                }
            },
            postToCommunity = { item ->
                val shareLink = CatShareCode.encode(item.seed, item.cat.colors)
                runAfterSave(item) { _, target ->
                    val postUrl = buildCommunityPostUrl(
                        baseUrl = newDiscussionUrl,
                        catName = target.name,
                        shareLink = shareLink,
                    )
                    uriHandler.openUri(postUrl)
                }
            },
            print = currentPrint,
        )
    }
}

@Composable
private fun CatGalleryCard(
    item: NekoGalleryCat,
    actionsVisible: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onShareClick: () -> Unit,
    onDeleteClick: (() -> Unit)? = null,
) {
    val cardShape = RoundedCornerShape(16.dp)
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            ),
        shape = cardShape,
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .padding(4.dp),
                    painter = rememberCatPainter(item.cat),
                    contentDescription = item.name,
                )
                when (val source = item.source) {
                    CatGallerySource.Favorite -> {
                        Surface(
                            modifier = Modifier.align(Alignment.TopEnd),
                            shape = RoundedCornerShape(8.dp),
                            color = colorScheme.tertiaryContainer,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = stringResource(StringR.string.cat_editor_action_favorite),
                                tint = colorScheme.onTertiaryContainer,
                                modifier = Modifier
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                                    .size(12.dp),
                            )
                        }
                    }

                    is CatGallerySource.Egg -> {
                        Surface(
                            modifier = Modifier.align(Alignment.TopEnd),
                            shape = RoundedCornerShape(8.dp),
                            color = colorScheme.secondaryContainer,
                        ) {
                            Text(
                                text = source.source.versionLabel,
                                style = typography.labelSmall,
                                color = colorScheme.onSecondaryContainer,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                if (actionsVisible && onDeleteClick != null) {
                    Surface(
                        modifier = Modifier.align(Alignment.BottomCenter),
                        shape = RoundedCornerShape(14.dp),
                        color = colorScheme.surfaceContainerHighest.copy(alpha = 0.92f),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(
                                onClick = onShareClick,
                                modifier = Modifier.size(40.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = stringResource(StringR.string.label_share),
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            IconButton(
                                onClick = onDeleteClick,
                                modifier = Modifier.size(40.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = stringResource(StringR.string.cat_editor_action_unfavorite),
                                    tint = colorScheme.error,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.name,
                style = typography.titleSmall,
                color = colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.label_cat_seed, item.seed),
                style = typography.labelSmall,
                color = colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun CatGalleryEmptyState(
    message: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            modifier = Modifier.size(64.dp),
            imageVector = Icons.Rounded.Cat,
            contentDescription = null,
            tint = colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = message,
            style = typography.titleMedium,
            color = colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
