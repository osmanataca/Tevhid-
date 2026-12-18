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
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EucalyptusElevated
import com.example.ui.theme.EucalyptusInset
import com.example.ui.theme.EucalyptusSurface
import com.example.ui.theme.MossBackground
import com.example.ui.theme.OffWhiteText
import com.example.ui.theme.SageHairline
import com.example.ui.theme.SageMutedText
import com.example.ui.theme.SandCream

@Composable
fun TevhidHairlineCard(
  modifier: Modifier = Modifier,
  highlighted: Boolean = false,
  containerColor: Color = EucalyptusSurface,
  content: @Composable ColumnScope.() -> Unit,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(18.dp),
    color = containerColor,
    tonalElevation = 0.dp,
    shadowElevation = 0.dp,
    border = BorderStroke(
      width = 1.dp,
      color = if (highlighted) ChampagneGold.copy(alpha = 0.45f) else SageHairline,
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
      checkedThumbColor = MossBackground,
      checkedTrackColor = SandCream,
      checkedBorderColor = Color.Transparent,
      uncheckedThumbColor = SageMutedText,
      uncheckedTrackColor = EucalyptusInset,
      uncheckedBorderColor = SageHairline,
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
      thumbColor = SandCream,
      activeTrackColor = ChampagneGold,
      inactiveTrackColor = SageHairline,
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
    shape = RoundedCornerShape(14.dp),
    color = EucalyptusInset,
    border = BorderStroke(1.dp, SageHairline),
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
          shape = RoundedCornerShape(10.dp),
          color = if (selected) EucalyptusElevated else Color.Transparent,
          border = if (selected) {
            BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.4f))
          } else {
            null
          },
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
          ) {
            Text(
              text = labelFor(item),
              style = MaterialTheme.typography.labelLarge,
              fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
              color = if (selected) SandCream else SageMutedText,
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
    shape = RoundedCornerShape(14.dp),
    color = if (selected) ChampagneGold.copy(alpha = 0.16f) else EucalyptusInset,
    border = BorderStroke(
      width = 1.dp,
      color = if (selected) ChampagneGold.copy(alpha = 0.55f) else SageHairline,
    ),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) OffWhiteText else SageMutedText,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
