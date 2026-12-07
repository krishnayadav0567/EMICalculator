package com.emicalculator.app.presentation.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.emicalculator.app.core.theme.AppPalette
import com.emicalculator.app.domain.model.CalculatorMode
import com.emicalculator.app.domain.model.LoanType
import com.emicalculator.app.presentation.components.GlassCard
import com.emicalculator.app.presentation.components.Stepper

@Composable
internal fun LoanTypeChips(selected: LoanType, onSelect: (LoanType) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LoanType.entries.forEach { type ->
            val isSelected = type == selected
            Text(
                "${type.displayName} Loan",
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (isSelected) AppPalette.Primary else MaterialTheme.colorScheme.surfaceContainer)
                    .clickable { onSelect(type) }
                    .padding(horizontal = 16.dp, vertical = 9.dp),
                style = MaterialTheme.typography.labelLarge,
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
internal fun ModeSelector(selected: CalculatorMode, onSelect: (CalculatorMode) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CalculatorMode.entries.forEach { mode ->
            val isSelected = mode == selected
            Text(
                mode.displayName,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isSelected) AppPalette.Primary.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceContainer)
                    .clickable { onSelect(mode) }
                    .padding(vertical = 12.dp),
                style = MaterialTheme.typography.labelMedium,
                color = if (isSelected) AppPalette.Primary else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
internal fun InputCard(
    label: String,
    value: String,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Stepper(value = value, onIncrement = onIncrement, onDecrement = onDecrement)
        }
    }
}
