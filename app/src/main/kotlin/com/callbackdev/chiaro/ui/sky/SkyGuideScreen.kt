package com.callbackdev.chiaro.ui.sky

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.domain.sky.SkyJob
import com.callbackdev.chiaro.domain.sky.SkyJobCatalog
import com.callbackdev.chiaro.ui.icons.WeatherIconSize
import com.callbackdev.chiaro.ui.theme.ChiaroTheme
import com.callbackdev.chiaro.ui.theme.GroupTop
import com.callbackdev.chiaro.ui.theme.SectionBottom
import com.callbackdev.chiaro.ui.components.rowShapes

/**
 * The guide to the sky events: the index of all sixty-two, and a page for each.
 *
 * It has three doors, and none is redundant. The **catalog sheet** carries it per
 * event, where the question actually arrives — you are about to add something called
 * a zodiacal light and you would like to know what that is — and the sheet keeps its
 * page inside itself, so reading about an event does not throw away the list you were
 * halfway down. **A row of the agenda** opens the same page in a sheet of its own
 * (`AgendaPageSheet`), because most of what the agenda shows was never picked from the
 * catalog. The **index** is the door for a reader who came to learn rather than to
 * add, and it is reachable from the Sky screen and from the guide in Settings.
 *
 * A screen and not a tooltip, for the same reason `HELP.md` became a guide rather
 * than a paragraph: there is room here to explain, and an app that answers "what is
 * a blue hour" in a caption is answering a different question.
 */
@Composable
fun SkyGuideIndexRoute(
    onBack: () -> Unit,
    onOpen: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    SkyGuideScaffold(
        title = stringResource(R.string.sky_guide_title),
        onBack = onBack,
        modifier = modifier
    ) { content ->
        SkyGuideIndex(onOpen = onOpen, modifier = content)
    }
}

/**
 * One event's page, opened from the index. A page and the index are two entries of the
 * shell's back stack (22 set 2026), so back from a page is a predictive pop onto the
 * index it came from; a related event opened here takes this page's place rather than
 * piling on top of it, which keeps that promise however far the reader wanders.
 */
@Composable
fun SkyEventRoute(
    jobId: String,
    onBack: () -> Unit,
    onOpenRelated: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val job = SkyJobCatalog.byId(jobId)
    if (job == null) {
        // A page restored for an id the catalog no longer carries (an update between a
        // process death and its return): there is nothing true to draw, so the page
        // closes itself rather than showing an empty one.
        LaunchedEffect(jobId) { onBack() }
        return
    }
    SkyGuideScaffold(
        title = stringResource(SkyText.nameRes(job.id)),
        onBack = onBack,
        modifier = modifier
    ) { content ->
        SkyEventPage(job = job, onOpenRelated = onOpenRelated, modifier = content)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SkyGuideScaffold(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (Modifier) -> Unit
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                }
            )
        }
    ) { padding ->
        content(
            Modifier
                .fillMaxSize()
                .padding(padding)
        )
    }
}

/**
 * The index: every event the app can follow, in the groups the catalog uses, each
 * with the same one line the catalog shows. Grouped by what the event is about rather
 * than by when it next happens — this is a table of contents, not an agenda.
 */
@Composable
private fun SkyGuideIndex(onOpen: (String) -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(modifier = modifier) {
        item {
            Text(
                text = stringResource(R.string.sky_guide_intro),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        SkyGuide.groups.forEach { group ->
            item {
                Text(
                    text = stringResource(group.titleRes),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(
                        start = 16.dp, top = GroupTop, bottom = SectionBottom
                    )
                )
            }
            items(group.jobs.size) { index ->
                val job = group.jobs[index]
                val name = stringResource(SkyText.nameRes(job.id))
                ListItem(
                    shapes = rowShapes(),
                    leadingContent = {
                        Icon(
                            imageVector = jobIcon(job),
                            contentDescription = null, // the name is right beside it
                            // Its own colors, like every weather icon (§13.1): tinted
                            // flat, the full moon and the new moon were the same disc.
                            tint = Color.Unspecified,
                            modifier = Modifier.size(WeatherIconSize.Sky)
                        )
                    },
                    content = { Text(name) },
                    supportingContent = {
                        Text(stringResource(SkyText.explanationRes(job.id)))
                    },
                    modifier = Modifier.clickable { onOpen(job.id) }
                )
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

/**
 * One event's page: what it is, when it happens, and what to read next.
 *
 * [onBack] and [action] are the two things the sheet needs and the screen does not —
 * a back affordance of its own (a bottom sheet has no app bar) and the button that
 * adds the event you have just read about. Reading and adding in the same place is
 * the whole point of the catalog door: the answer to "what is this" is worth nothing
 * if you have to remember the name and go back for it.
 */
@Composable
internal fun SkyEventPage(
    job: SkyJob,
    onOpenRelated: (String) -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    /** What goes right under the name, before the prose: the agenda's «where to look». */
    header: @Composable (() -> Unit)? = null,
    action: @Composable (() -> Unit)? = null
) {
    val resources = LocalContext.current.resources
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack, modifier = Modifier.padding(top = 4.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = stringResource(R.string.action_back)
                )
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = if (onBack == null) 8.dp else 0.dp)
        ) {
            Icon(
                imageVector = jobIcon(job),
                contentDescription = null, // the name is right beside it
                // The page's one glyph: the family's largest rung, in its own colors.
                tint = Color.Unspecified,
                modifier = Modifier.size(WeatherIconSize.Page)
            )
            Column {
                Text(
                    text = stringResource(SkyText.nameRes(job.id)),
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = stringResource(SkyText.explanationRes(job.id)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        header?.invoke()

        // Prose is bodyLarge (DESIGN §5): 16/24, made to be read rather than scanned,
        // which is the same size the guide in Settings sets its paragraphs in.
        resources.getString(SkyGuide.pageRes(job.id))
            .split("\n\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .forEach { paragraph ->
                Text(text = paragraph, style = MaterialTheme.typography.bodyLarge)
            }

        SectionTitle(stringResource(R.string.sky_guide_section_when))
        SkyGuide.whenLines(resources, job).forEach { sentence ->
            Text(
                text = sentence,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        val related = SkyGuide.seeAlso(job.id)
        if (related.isNotEmpty()) {
            SectionTitle(stringResource(R.string.sky_guide_section_related))
            RelatedEvents(related, onOpenRelated)
        }

        action?.invoke()
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = GroupTop)
    )
}

/** The neighbours, as chips: a short list of names to tap, not a second index. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RelatedEvents(ids: List<String>, onOpen: (String) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        ids.forEach { id ->
            val job = SkyJobCatalog.byId(id) ?: return@forEach
            AssistChip(
                onClick = { onOpen(id) },
                label = { Text(stringResource(SkyText.nameRes(id))) },
                leadingIcon = {
                    // A Meteocon draws inside about three quarters of its box, so at the
                    // chip's default 18dp it was 13dp of ink; 24 keeps it a chip icon
                    // and legible, in its own colors like the rest of the family.
                    Icon(
                        imageVector = jobIcon(job),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(24.dp)
                    )
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SkyGuideIndexPreview() {
    ChiaroTheme(dynamicColor = false) {
        SkyGuideIndexRoute(onBack = {}, onOpen = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun SkyEventPagePreview() {
    ChiaroTheme(dynamicColor = false) {
        SkyEventRoute(
            jobId = SkyJobCatalog.DarknessWindow.id,
            onBack = {},
            onOpenRelated = {}
        )
    }
}
