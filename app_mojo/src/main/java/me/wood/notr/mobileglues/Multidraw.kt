package me.wood.notr.mobileglues

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.unit.dp
import git.artdeell.mojo.R

@Composable
fun multidrawSummary(settings: MultidrawSettings): String {
    val exceptionCount = settings.exceptions.size
    if (!settings.globalCustomized && exceptionCount == 0) {
        return stringResource(R.string.md_summary_default)
    }
    val global = if (settings.globalCustomized) {
        stringResource(R.string.md_summary_global_custom)
    } else {
        stringResource(R.string.md_summary_global_default)
    }
    return if (exceptionCount == 0) {
        global
    } else {
        "$global · ${stringResource(R.string.md_summary_exception_count, exceptionCount)}"
    }
}

@Composable
fun ColumnScope.MultidrawContent(settings: MultidrawSettings, onChange: (MultidrawSettings) -> Unit) {
    val context = LocalContext.current
    fun <T> List<T>.moved(from: Int, to: Int) = toMutableList().apply { add(to, removeAt(from)) }
    SectionHint(stringResource(R.string.md_order_hint))

    DragReorderColumn(
        items = settings.globalOrder,
        onMove = { from, to -> onChange(settings.withGlobalOrder(settings.globalOrder.moved(from, to))) },
    ) { index, item, dragging, handle ->
        OrderRow(
            position = index + 1,
            label = item.label(context).toString(),
            sublabel = if (item == MultidrawOrderItem.Native) {
                stringResource(R.string.md_item_native_desc)
            } else {
                null
            },
            dragging = dragging,
            handle = handle,
        )
    }

    AnimatedVisibility(visible = settings.globalCustomized, enter = fadeIn(), exit = fadeOut()) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
            Spacer(Modifier.weight(1f))
            OutlinedButton(onClick = { onChange(settings.withGlobalOrder(MultidrawOrderItem.DefaultOrder)) }) {
                Text(stringResource(R.string.md_reset_default))
            }
        }
    }

    // ---- 例外函数 ----

    Text(
        text = stringResource(R.string.md_exceptions_group),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 20.dp, top = 12.dp),
    )

    // 跑分只测得出「这个函数上哪个方案快」，那就把结果按函数交出去，别硬合成一份全局顺序。
    MultidrawEntry.entries.forEach { entry ->
        val hasException = settings.hasException(entry)
        SwitchPreferenceRow(
            title = entry.glFunction,
            summary = if (hasException) {
                stringResource(R.string.md_exception_on)
            } else {
                stringResource(R.string.md_exception_off)
            },
            checked = hasException,
            onCheckedChange = { onChange(settings.withException(entry, it)) },
        )
        AnimatedVisibility(
            visible = hasException,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(start = 12.dp)) {
                DragReorderColumn(
                    items = settings.effectiveOrderFor(entry),
                    onMove = { from, to ->
                        onChange(settings.withExceptionOrder(entry, settings.effectiveOrderFor(entry).moved(from, to)))
                    },
                ) { index, backend, dragging, handle ->
                    OrderRow(
                        position = index + 1,
                        label = backend.label(context).toString(),
                        sublabel = null,
                        dragging = dragging,
                        handle = handle,
                    )
                }
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                    Spacer(Modifier.weight(1f))
                    AnimatedVisibility(
                        visible = settings.exceptionCustomized(entry),
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        OutlinedButton(onClick = { onChange(settings.withExceptionOrder(entry, settings.globalOrderFor(entry))) }) {
                            Text(stringResource(R.string.md_reset_default))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHint(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
    )
}

@Composable
private fun OrderRow(
    position: Int,
    label: String,
    sublabel: String?,
    dragging: Boolean,
    handle: Modifier,
) {
    val elevation by animateDpAsState(if (dragging) 6.dp else 0.dp, label = "drag-elevation")
    val background by animateColorAsState(
        targetValue = if (dragging) {
            MaterialTheme.colorScheme.surfaceContainerHighest
        } else {
            Color.Transparent
        },
        label = "drag-background",
    )
    Surface(
        color = background,
        shadowElevation = elevation,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(start = 12.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.size(24.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = position.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }
            Column(modifier = Modifier.weight(1f).padding(start = 12.dp, top = 6.dp, bottom = 6.dp)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (sublabel != null) {
                    Text(
                        text = sublabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = handle.size(48.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_drag_handle),
                    contentDescription = stringResource(R.string.md_order_drag_handle),
                    tint = if (dragging) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}
