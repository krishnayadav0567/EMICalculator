package com.emicalculator.app.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.emicalculator.app.core.theme.AppPalette
import com.emicalculator.app.core.util.Formatters
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.roundToLong

/**
 * Input card used by every calculator screen:
 *
 *   Label                          [ ₹ 30,00,000 ]
 *   ───────────●─────────────────────────────────
 *   ₹1L                                     ₹5Cr
 *   helper text (e.g. "30 Lakh")
 *
 * The text box accepts direct typing (numeric keyboard, live digit grouping);
 * the slider gives quick coarse adjustment. Typed values may exceed the slider
 * range up to [maxAllowed]; the slider then simply pins at its end.
 */
@Composable
fun SliderInputCard(
    label: String,
    value: Double,
    onValueChange: (Double) -> Unit,
    sliderRange: ClosedFloatingPointRange<Double>,
    modifier: Modifier = Modifier,
    prefix: String = "",
    suffix: String = "",
    decimals: Int = 0,
    sliderStep: Double = 1.0,
    minAllowed: Double = 0.0,
    maxAllowed: Double = sliderRange.endInclusive,
    minLabel: String? = null,
    maxLabel: String? = null,
    helper: String? = null,
    indianGrouping: Boolean = false,
    grouping: Boolean = true,
    accent: Color = AppPalette.Primary,
    headerExtra: (@Composable () -> Unit)? = null
) {
    GlassCard(modifier = modifier) {
        SliderInputContent(
            label = label,
            value = value,
            onValueChange = onValueChange,
            sliderRange = sliderRange,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 10.dp),
            prefix = prefix,
            suffix = suffix,
            decimals = decimals,
            sliderStep = sliderStep,
            minAllowed = minAllowed,
            maxAllowed = maxAllowed,
            minLabel = minLabel,
            maxLabel = maxLabel,
            helper = helper,
            indianGrouping = indianGrouping,
            grouping = grouping,
            accent = accent,
            headerExtra = headerExtra
        )
    }
}

@Composable
fun SliderInputContent(
    label: String,
    value: Double,
    onValueChange: (Double) -> Unit,
    sliderRange: ClosedFloatingPointRange<Double>,
    modifier: Modifier = Modifier,
    prefix: String = "",
    suffix: String = "",
    decimals: Int = 0,
    sliderStep: Double = 1.0,
    minAllowed: Double = 0.0,
    maxAllowed: Double = sliderRange.endInclusive,
    minLabel: String? = null,
    maxLabel: String? = null,
    helper: String? = null,
    indianGrouping: Boolean = false,
    grouping: Boolean = true,
    accent: Color = AppPalette.Primary,
    headerExtra: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            NumberField(
                value = value,
                onValueChange = { onValueChange(it.coerceIn(minAllowed, maxAllowed)) },
                prefix = prefix,
                suffix = suffix,
                decimals = decimals,
                maxAllowed = maxAllowed,
                minAllowed = minAllowed,
                indianGrouping = indianGrouping,
                grouping = grouping,
                accent = accent
            )
            headerExtra?.invoke()
        }

        val lo = sliderRange.start
        val hi = sliderRange.endInclusive
        Slider(
            value = value.coerceIn(lo, hi).toFloat(),
            onValueChange = { raw ->
                val snapped = snap(raw.toDouble(), lo, sliderStep).coerceIn(lo, hi)
                onValueChange(snapped.coerceIn(minAllowed, maxAllowed))
            },
            valueRange = lo.toFloat()..hi.toFloat(),
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(minLabel ?: "", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (helper != null) {
                Text(helper, style = MaterialTheme.typography.labelMedium, color = accent, fontWeight = FontWeight.SemiBold)
            }
            Text(maxLabel ?: "", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun snap(v: Double, origin: Double, step: Double): Double {
    if (step <= 0.0) return v
    return origin + ((v - origin) / step).roundToLong() * step
}

/** Formats [value] for the edit box (no grouping — grouping is a visual transformation). */
private fun toEditText(value: Double, decimals: Int): String {
    if (decimals <= 0) return value.roundToLong().toString()
    return BigDecimal(value).setScale(decimals, RoundingMode.HALF_UP).stripTrailingZeros()
        .toPlainString().let { if (it.contains('E')) value.toString() else it }
}

@Composable
fun NumberField(
    value: Double,
    onValueChange: (Double) -> Unit,
    prefix: String,
    suffix: String,
    decimals: Int,
    minAllowed: Double,
    maxAllowed: Double,
    indianGrouping: Boolean,
    grouping: Boolean,
    accent: Color
) {
    var text by remember { mutableStateOf(toEditText(value, decimals)) }
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val focusManager = LocalFocusManager.current

    // Sync from outside (slider / mode switch / clamping) without fighting the user's typing:
    // only overwrite when the text no longer represents the current value.
    LaunchedEffect(value, focused) {
        val parsed = text.toDoubleOrNull()
        val tolerance = if (decimals <= 0) 0.5 else 0.5 * Math.pow(10.0, -decimals.toDouble())
        if (parsed == null && !focused || parsed != null && kotlin.math.abs(parsed - value) > tolerance) {
            text = toEditText(value, decimals)
        } else if (!focused && parsed != null && parsed < minAllowed) {
            text = toEditText(value, decimals)
        }
    }

    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(accent.copy(alpha = 0.10f))
            .border(1.dp, if (focused) accent else accent.copy(alpha = 0.25f), shape)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val style = MaterialTheme.typography.titleMedium.copy(
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End
        )
        if (prefix.isNotEmpty()) Text(prefix, style = style.copy(color = accent))
        BasicTextField(
            value = text,
            onValueChange = { input ->
                val cleaned = sanitize(input, decimals) ?: return@BasicTextField
                text = cleaned
                val parsed = cleaned.toDoubleOrNull()
                if (parsed != null) onValueChange(parsed.coerceAtMost(maxAllowed))
                else if (cleaned.isEmpty()) onValueChange(minAllowed)
            },
            singleLine = true,
            textStyle = style,
            cursorBrush = SolidColor(accent),
            interactionSource = interaction,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (decimals > 0) KeyboardType.Decimal else KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            visualTransformation = if (grouping) GroupingTransformation(indianGrouping) else VisualTransformation.None,
            modifier = Modifier.widthIn(min = 40.dp, max = 150.dp)
        )
        if (suffix.isNotEmpty()) Text(" $suffix", style = style.copy(color = accent))
    }
}

/** Keeps only digits and (if allowed) a single '.', limiting decimals and length. Returns null to reject. */
private fun sanitize(input: String, decimals: Int): String? {
    val filtered = input.filter { it.isDigit() || (decimals > 0 && it == '.') }
    if (filtered.count { it == '.' } > 1) return null
    val intPart = filtered.substringBefore('.')
    if (intPart.length > 12) return null
    if (filtered.contains('.') && filtered.substringAfter('.').length > decimals) return null
    // Drop leading zeros ("007" → "7") but keep "0" and "0.x".
    val trimmedInt = intPart.trimStart('0').ifEmpty { if (intPart.isNotEmpty()) "0" else "" }
    return trimmedInt + filtered.substring(intPart.length)
}

/** Inserts grouping commas into the integer part while typing (cursor-safe). */
private class GroupingTransformation(private val indian: Boolean) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val intPart = raw.substringBefore('.')
        val rest = raw.substring(intPart.length)
        val grouped = Formatters.groupDigits(intPart, indian)
        val out = grouped + rest
        val commas = grouped.length - intPart.length

        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                if (offset >= intPart.length) return offset + commas
                var digits = 0
                grouped.forEachIndexed { i, c ->
                    if (digits == offset) return i
                    if (c != ',') digits++
                }
                return grouped.length
            }

            override fun transformedToOriginal(offset: Int): Int {
                if (offset >= grouped.length) return (offset - commas).coerceIn(0, raw.length)
                return grouped.take(offset).count { it != ',' }
            }
        }
        return TransformedText(AnnotatedString(out), mapping)
    }
}

/** Compact segmented control (e.g. Years | Months). */
@Composable
fun SegmentedToggle(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = AppPalette.Primary
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        options.forEachIndexed { i, label ->
            val selected = i == selectedIndex
            Text(
                label,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) accent else Color.Transparent)
                    .then(Modifier.padding(0.dp))
                    .clickableNoRipple { onSelect(i) }
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) AppPalette.OnPrimary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun Modifier.clickableNoRipple(onClick: () -> Unit): Modifier =
    this.clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = onClick
    )
