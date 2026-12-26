package me.wood.notr.mobileglues

import android.app.ActivityManager
import android.text.format.Formatter
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import git.artdeell.mojo.R

private class Choice(val title: String, val labels: List<String>, val selected: Int, val pick: (Int) -> Unit)

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val store = remember { MGConfigFile() }
    val loaded = remember { runCatching { store.load() } }
    var config by remember { mutableStateOf(loaded.getOrDefault(MGConfig.Default)) }
    var error by remember { mutableStateOf(loaded.exceptionOrNull()?.message) }
    var readable by remember { mutableStateOf(loaded.isSuccess) }
    var choice by remember { mutableStateOf<Choice?>(null) }
    var warning by remember { mutableStateOf<Pair<Int, () -> Unit>?>(null) }
    var hasCache by remember { mutableStateOf(store.cache.isFile) }

    fun update(next: MGConfig) {
        if (!readable) return
        config = next
        error = runCatching { store.save(next) }.exceptionOrNull()?.message
    }

    fun <T : SpinnerOption> choose(title: String, options: List<T>, current: T, set: (T) -> Unit) {
        choice = Choice(title, options.map { it.label(context).toString() }, options.indexOf(current)) {
            set(options[it])
        }
    }

    val totalRam = remember {
        val info = ActivityManager.MemoryInfo()
        context.getSystemService(ActivityManager::class.java).getMemoryInfo(info)
        info.totalMem
    }
    var expanded by remember { mutableStateOf(false) }

    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            PageTitle(stringResource(R.string.nav_settings))
            error?.let { Text(it, Modifier.padding(ScreenPadding), color = MaterialTheme.colorScheme.error) }
            if (!readable) {
                Button(onClick = { readable = true; update(MGConfig.Default) }, Modifier.padding(ScreenPadding)) {
                    Text(stringResource(R.string.mg_reset_config))
                }
                return@Column
            }

            PreferenceGroup(stringResource(R.string.settings_group_render)) {
                val angle = stringResource(R.string.option_angle)
                TextPreferenceRow(angle, config.angle.label(context).toString(), onClick = {
                    choose(angle, AngleConfig.entries, config.angle) { update(config.copy(angle = it)) }
                })
                val noError = stringResource(R.string.option_no_error)
                TextPreferenceRow(noError, config.noError.label(context).toString(), onClick = {
                    choose(noError, NoErrorConfig.entries, config.noError) { update(config.copy(noError = it)) }
                })
                val depth = stringResource(R.string.option_angle_clear_workaround)
                TextPreferenceRow(depth, config.depthClearFix.label(context).toString(), onClick = {
                    choose(depth, DepthClearFixMode.entries, config.depthClearFix) {
                        val apply = { update(config.copy(depthClearFix = it)) }
                        if (it == DepthClearFixMode.Disabled) apply()
                        else warning = R.string.warning_enabling_angle_clear_workaround to apply
                    }
                })
                SwitchPreferenceRow(stringResource(R.string.option_enable_fsr1), config.fsr1Enabled, { on ->
                    val apply = { update(config.copy(fsr1 = if (on) Fsr1Preset.UltraQuality else Fsr1Preset.Disabled)) }
                    if (on) warning = R.string.warning_fsr1_enable to apply else apply()
                })
            }

            PreferenceGroup(stringResource(R.string.settings_group_cache)) {
                val size = config.glslCache.mebibytesOrZero
                val ceiling = maxOf(GlslCacheScale.baseCeiling(totalRam), size)
                var drag by remember { mutableStateOf<Int?>(null) }
                SliderPreferenceRow(
                    title = stringResource(R.string.option_glsl_cache),
                    valueLabel = if (size > 0) stringResource(R.string.option_glsl_cache_value, size)
                        else stringResource(R.string.option_glsl_cache_off),
                    position = drag ?: GlslCacheScale.positionFor(size, ceiling),
                    steps = GlslCacheScale.STEPS,
                    onPositionChange = {
                        drag = it
                        update(config.copy(glslCache = GlslCacheSize.ofMebibytes(GlslCacheScale.mebibytesAt(it, ceiling))))
                    },
                    onDragFinished = { drag = null },
                )
                if (hasCache) TextPreferenceRow(
                    title = stringResource(R.string.option_glsl_cache_delete, Formatter.formatFileSize(context, store.cache.length())),
                    titleColor = MaterialTheme.colorScheme.error,
                    onClick = { store.cache.delete(); hasCache = store.cache.isFile },
                )
            }

            PreferenceGroup(stringResource(R.string.settings_group_ext)) {
                SwitchPreferenceRow(stringResource(R.string.option_ext_cs), config.extComputeShader, { on ->
                    val apply = { update(config.copy(extComputeShader = on)) }
                    if (on) warning = R.string.warning_ext_cs_enable to apply else apply()
                })
                SwitchPreferenceRow(stringResource(R.string.option_ext_timer_query), !config.extTimerQuery,
                    { update(config.copy(extTimerQuery = !it)) })
                SwitchPreferenceRow(stringResource(R.string.option_ext_direct_state_access), config.extDirectStateAccess,
                    { update(config.copy(extDirectStateAccess = it)) })
            }

            PreferenceGroup(stringResource(R.string.settings_group_advanced)) {
                val gl = stringResource(R.string.option_custom_gl_version)
                TextPreferenceRow(gl, config.glVersion.label(context).toString(), onClick = {
                    choose(gl, GlVersion.entries, config.glVersion) {
                        val apply = { update(config.copy(glVersion = it)) }
                        if (it == GlVersion.Default) apply() else warning = R.string.mg_warning_gl_version to apply
                    }
                })
                ExpandableSection(
                    title = stringResource(R.string.option_multidraw),
                    summary = multidrawSummary(config.multidraw),
                    expanded = expanded,
                    onToggle = { expanded = !expanded },
                ) {
                    MultidrawContent(config.multidraw) { update(config.copy(multidraw = it)) }
                }
            }
            BottomSpacer()
        }
    }

    choice?.let { c ->
        AlertDialog(
            onDismissRequest = { choice = null },
            title = { Text(c.title) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    c.labels.forEachIndexed { i, label ->
                        Row(
                            Modifier.fillMaxWidth().clickable { choice = null; c.pick(i) },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = i == c.selected, onClick = null, Modifier.padding(12.dp))
                            Text(label)
                        }
                    }
                }
            },
            confirmButton = {},
        )
    }

    warning?.let { (message, apply) ->
        AlertDialog(
            onDismissRequest = { warning = null },
            text = { Text(stringResource(message)) },
            confirmButton = { TextButton(onClick = { warning = null; apply() }) { Text(stringResource(android.R.string.ok)) } },
            dismissButton = { TextButton(onClick = { warning = null }) { Text(stringResource(android.R.string.cancel)) } },
        )
    }
}

