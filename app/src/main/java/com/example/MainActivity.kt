package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.SettingsDataStore
import com.example.lockscreen.LockScreenService
import com.example.lockscreen.LockWallpaperRenderer
import com.example.ui.TevhidViewModel
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.VerseLibraryScreen
import com.example.ui.screens.WidgetCustomizerScreen
import com.example.ui.theme.CopperAccent
import com.example.ui.theme.IznikMidnight
import com.example.ui.theme.IznikSkySoft
import com.example.ui.theme.PorcelainMist
import com.example.ui.theme.TevhidTheme
import com.example.ui.theme.TileWhite
import kotlinx.coroutines.launch

object TevhidRoutes {
  const val DASHBOARD = "dashboard"
  const val CUSTOMIZE = "customize"
  const val VERSES = "verses"
}

private data class NavDestinationItem(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

class MainActivity : ComponentActivity() {

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.light(
        android.graphics.Color.TRANSPARENT,
        android.graphics.Color.TRANSPARENT,
      ),
      navigationBarStyle = SystemBarStyle.light(
        android.graphics.Color.TRANSPARENT,
        android.graphics.Color.TRANSPARENT,
      ),
    )

    lifecycleScope.launch {
      val settings = SettingsDataStore(this@MainActivity).currentSettings()
      if (settings.isLockScreenEnabled || settings.autoUpdateSystemLockWallpaper || settings.autoPlayEzanAtPrayerTime) {
        LockScreenService.start(this@MainActivity)
      }
      if (settings.autoUpdateSystemLockWallpaper) {
        LockWallpaperRenderer.applyToSystemLockScreen(this@MainActivity, settings)
      }
    }

    val initialTab = intent?.getStringExtra("open_tab")

    setContent {
      val viewModel: TevhidViewModel = viewModel()
      val settings by viewModel.settings.collectAsStateWithLifecycle()
      val lifecycleOwner = LocalLifecycleOwner.current
      var wasInBackground by remember { mutableStateOf(false) }

      DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
          when (event) {
            Lifecycle.Event.ON_STOP -> {
              wasInBackground = true
            }
            Lifecycle.Event.ON_START -> {
              if (wasInBackground) {
                wasInBackground = false
                viewModel.onAppVisibilityRegained()
              }
            }
            else -> Unit
          }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
      }

      TevhidTheme {
        TevhidAppShell(
          initialTab = initialTab,
          settings = settings,
          viewModel = viewModel,
        )
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
  }
}

@Composable
private fun TevhidAppShell(
  initialTab: String?,
  settings: com.example.model.LockScreenSettings,
  viewModel: TevhidViewModel,
) {
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: TevhidRoutes.DASHBOARD

  LaunchedEffect(initialTab) {
    if (initialTab == TevhidRoutes.CUSTOMIZE) {
      navController.navigate(TevhidRoutes.CUSTOMIZE) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
      }
    }
  }

  val navItems = listOf(
    NavDestinationItem(
      route = TevhidRoutes.DASHBOARD,
      label = "Kilit Ekranı",
      selectedIcon = Icons.Filled.Lock,
      unselectedIcon = Icons.Outlined.Lock,
      testTag = "nav_dashboard",
    ),
    NavDestinationItem(
      route = TevhidRoutes.CUSTOMIZE,
      label = "Widget & Tema",
      selectedIcon = Icons.Filled.Widgets,
      unselectedIcon = Icons.Outlined.Widgets,
      testTag = "nav_customize",
    ),
    NavDestinationItem(
      route = TevhidRoutes.VERSES,
      label = "Ayetler",
      selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
      unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
      testTag = "nav_verses",
    ),
  )

  val navigateToTab: (String) -> Unit = { route ->
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    Scaffold(
      containerColor = PorcelainMist,
      contentWindowInsets = WindowInsets.safeDrawing,
      bottomBar = {
        if (!useRail) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .windowInsetsPadding(WindowInsets.navigationBars)
              .padding(horizontal = 18.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
          ) {
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
              shape = RoundedCornerShape(28.dp),
              color = IznikMidnight,
              shadowElevation = 6.dp,
              border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                navItems.forEach { item ->
                  val selected = currentRoute == item.route
                  val pillColor by animateColorAsState(
                    targetValue = if (selected) CopperAccent else Color.Transparent,
                    animationSpec = tween(200),
                    label = "dock_pill_color",
                  )
                  val contentColor by animateColorAsState(
                    targetValue = if (selected) Color.White else Color.White.copy(alpha = 0.65f),
                    animationSpec = tween(200),
                    label = "dock_content_color",
                  )
                  Row(
                    modifier = Modifier
                      .clip(RoundedCornerShape(22.dp))
                      .background(pillColor)
                      .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { navigateToTab(item.route) },
                      )
                      .heightIn(min = 48.dp)
                      .padding(horizontal = if (selected) 16.dp else 14.dp, vertical = 10.dp)
                      .testTag(item.testTag),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                  ) {
                    Icon(
                      imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                      contentDescription = item.label,
                      tint = contentColor,
                      modifier = Modifier.size(20.dp),
                    )
                    if (selected) {
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = contentColor,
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
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (useRail) {
          NavigationRail(
            containerColor = TileWhite,
          ) {
            navItems.forEach { item ->
              val selected = currentRoute == item.route
              NavigationRailItem(
                selected = selected,
                onClick = { navigateToTab(item.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = item.label,
                  )
                },
                label = { Text(item.label) },
                colors = NavigationRailItemDefaults.colors(
                  selectedIconColor = Color.White,
                  selectedTextColor = IznikMidnight,
                  indicatorColor = CopperAccent,
                  unselectedIconColor = IznikMidnight.copy(alpha = 0.6f),
                  unselectedTextColor = IznikMidnight.copy(alpha = 0.6f),
                ),
                modifier = Modifier.testTag(item.testTag),
              )
            }
          }
        }

        NavHost(
          navController = navController,
          startDestination = TevhidRoutes.DASHBOARD,
          modifier = Modifier.weight(1f),
        ) {
          composable(TevhidRoutes.DASHBOARD) {
            DashboardScreen(
              settings = settings,
              viewModel = viewModel,
              onNavigateToCustomize = { navigateToTab(TevhidRoutes.CUSTOMIZE) },
            )
          }
          composable(TevhidRoutes.CUSTOMIZE) {
            WidgetCustomizerScreen(
              settings = settings,
              viewModel = viewModel,
            )
          }
          composable(TevhidRoutes.VERSES) {
            VerseLibraryScreen(
              settings = settings,
              viewModel = viewModel,
            )
          }
        }
      }
    }
  }
}
