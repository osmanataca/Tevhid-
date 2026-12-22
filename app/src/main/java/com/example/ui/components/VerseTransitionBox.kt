package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.model.Verse
import com.example.model.VerseTransitionStyle

private val cycleModes = listOf(
  VerseTransitionStyle.SLIDE_UP,
  VerseTransitionStyle.CARD_FLIP,
  VerseTransitionStyle.SCALE_BLOOM,
  VerseTransitionStyle.HORIZ_DRIFT,
)

fun resolveEffectiveTransition(
  style: VerseTransitionStyle,
  tick: Int,
): VerseTransitionStyle {
  return if (style == VerseTransitionStyle.AUTO_CYCLE) {
    cycleModes[((tick % cycleModes.size) + cycleModes.size) % cycleModes.size]
  } else {
    style
  }
}

private fun contentTransformFor(
  effectiveStyle: VerseTransitionStyle,
): ContentTransform {
  return when (effectiveStyle) {
    VerseTransitionStyle.SLIDE_UP,
    VerseTransitionStyle.AUTO_CYCLE -> {
      (slideInVertically(
        animationSpec = spring(
          dampingRatio = Spring.DampingRatioLowBouncy,
          stiffness = Spring.StiffnessMediumLow,
        ),
        initialOffsetY = { (it * 0.45f).toInt() },
      ) + fadeIn(tween(220, easing = FastOutSlowInEasing))) togetherWith
        (slideOutVertically(
          animationSpec = tween(170, easing = FastOutSlowInEasing),
          targetOffsetY = { -(it * 0.35f).toInt() },
        ) + fadeOut(tween(150)))
    }

    VerseTransitionStyle.CARD_FLIP -> {
      (scaleIn(
        initialScale = 0.72f,
        animationSpec = spring(
          dampingRatio = Spring.DampingRatioMediumBouncy,
          stiffness = Spring.StiffnessMedium,
        ),
      ) + slideInVertically(
        animationSpec = tween(240, easing = FastOutSlowInEasing),
        initialOffsetY = { -(it * 0.14f).toInt() },
      ) + fadeIn(tween(200))) togetherWith
        (scaleOut(
          targetScale = 0.80f,
          animationSpec = tween(150, easing = FastOutSlowInEasing),
        ) + slideOutVertically(
          animationSpec = tween(150, easing = FastOutSlowInEasing),
          targetOffsetY = { (it * 0.14f).toInt() },
        ) + fadeOut(tween(130)))
    }

    VerseTransitionStyle.SCALE_BLOOM -> {
      (scaleIn(
        initialScale = 1.12f,
        animationSpec = tween(260, easing = FastOutSlowInEasing),
      ) + fadeIn(tween(240, easing = FastOutSlowInEasing))) togetherWith
        (scaleOut(
          targetScale = 0.90f,
          animationSpec = tween(160, easing = FastOutSlowInEasing),
        ) + fadeOut(tween(140)))
    }

    VerseTransitionStyle.HORIZ_DRIFT -> {
      (slideInHorizontally(
        animationSpec = spring(
          dampingRatio = Spring.DampingRatioNoBouncy,
          stiffness = Spring.StiffnessMediumLow,
        ),
        initialOffsetX = { (it * 0.35f).toInt() },
      ) + fadeIn(tween(220, easing = FastOutSlowInEasing))) togetherWith
        (slideOutHorizontally(
          animationSpec = tween(170, easing = FastOutSlowInEasing),
          targetOffsetX = { -(it * 0.30f).toInt() },
        ) + fadeOut(tween(150)))
    }
  }
}

@Composable
fun AnimatedVerseSwitcher(
  verse: Verse,
  transitionStyle: VerseTransitionStyle,
  tick: Int,
  modifier: Modifier = Modifier,
  content: @Composable (Verse) -> Unit,
) {
  val effective = resolveEffectiveTransition(transitionStyle, tick)
  AnimatedContent(
    targetState = verse,
    transitionSpec = { contentTransformFor(effective) using SizeTransform(clip = false) },
    contentKey = { it.id },
    label = "tevhid_verse_switcher",
    modifier = modifier,
  ) { targetVerse ->
    content(targetVerse)
  }
}
