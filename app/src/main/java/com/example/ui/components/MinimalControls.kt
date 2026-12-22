package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CopperAccent
import com.example.ui.theme.DeepSlateInk
import com.example.ui.theme.IznikTeal
import com.example.ui.theme.MutedSlateInk
import com.example.ui.theme.PorcelainHairline
import com.example.ui.theme.RecessedSlate
import com.example.ui.theme.TileWhite

@Composable
fun TevhidHairlineCard(
  modifier: Modifier = Modifier,
  highlighted: Boolean = false,
  containerColor: Color = TileWhite,
  content: @Composable ColumnScope.() -> Unit,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(22.dp),
    color = containerColor,
    tonalElevation = 0.dp,
    shadowElevation = 0.dp,
    border = BorderStroke(
      width = if (highlighted) 1.5.dp else 1.dp,
      color = if (highlighted) CopperAccent else PorcelainHairline,
    ),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      content = content,
    )
  }
}

@Composable
fun TevhidSwitch(
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  Switch(
    checked = checked,
    onCheckedChange = onCheckedChange,
    modifier = modifier,
    colors = SwitchDefaults.colors(
      checkedThumbColor = Color.White,
      checkedTrackColor = IznikTeal,
      checkedBorderColor = Color.Transparent,
      uncheckedThumbColor = Color.White,
      uncheckedTrackColor = RecessedSlate,
      uncheckedBorderColor = PorcelainHairline,
    ),
  )
}

@Composable
fun TevhidThinSlider(
  value: Float,
  onValueChange: (Float) -> Unit,
  valueRange: ClosedFloatingPointRange<Float>,
  modifier: Modifier = Modifier,
) {
  Slider(
    value = value,
    onValueChange = onValueChange,
    valueRange = valueRange,
    modifier = modifier,
    colors = SliderDefaults.colors(
      thumbColor = CopperAccent,
      activeTrackColor = IznikTeal,
      inactiveTrackColor = PorcelainHairline,
      activeTickColor = Color.Transparent,
      inactiveTickColor = Color.Transparent,
    ),
  )
}

@Composable
fun <T> TevhidSegmentedControl(
  items: List<T>,
  selectedItem: T,
  labelFor: (T) -> String,
  onSelect: (T) -> Unit,
  modifier: Modifier = Modifier,
  tagPrefix: String? = null,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = RecessedSlate,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(4.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      items.forEachIndexed { index, item ->
        val selected = item == selectedItem
        val itemModifier = Modifier
          .weight(1f)
          .heightIn(min = 48.dp)
          .let { base ->
            if (tagPrefix != null) base.testTag("${tagPrefix}_$index") else base
          }
        Surface(
          onClick = { onSelect(item) },
          modifier = itemModifier,
          shape = RoundedCornerShape(12.dp),
          color = if (selected) IznikTeal else Color.Transparent,
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
          ) {
            Text(
              text = labelFor(item),
              style = MaterialTheme.typography.labelLarge,
              fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
              color = if (selected) Color.White else MutedSlateInk,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }
}

@Composable
fun TevhidFilterPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    modifier = modifier.heightIn(min = 48.dp),
    shape = RoundedCornerShape(50),
    color = if (selected) IznikTeal else TileWhite,
    border = BorderStroke(
      width = 1.dp,
      color = if (selected) IznikTeal else PorcelainHairline,
    ),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        color = if (selected) Color.White else DeepSlateInk,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
