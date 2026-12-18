package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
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
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EucalyptusInset
import com.example.ui.theme.MossBackground
import com.example.ui.theme.SageHairline
import com.example.ui.theme.SageMutedText
import com.example.ui.theme.SandCream
import com.example.ui.theme.TevhidTheme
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
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
    )

    // Ensure foreground lock screen service is running and apply initial lock wallpaper if enabled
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
      selectedIcon = Icons.Filled.Home,
      unselectedIcon = Icons.Outlined.Home,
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
      containerColor = MossBackground,
      contentWindowInsets = WindowInsets.safeDrawing,
      bottomBar = {
        if (!useRail) {
          Column {
            HorizontalDivider(thickness = 1.dp, color = SageHairline)
            NavigationBar(
              windowInsets = WindowInsets.navigationBars,
              containerColor = EucalyptusInset,
              tonalElevation = 0.dp,
            ) {
              navItems.forEach { item ->
                val selected = currentRoute == item.route
                NavigationBarItem(
                  selected = selected,
                  onClick = { navigateToTab(item.route) },
                  icon = {
                    Icon(
                      imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                      contentDescription = item.label,
                    )
                  },
                  label = {
                    Text(
                      text = item.label,
                      style = MaterialTheme.typography.labelLarge,
                    )
                  },
                  colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = SandCream,
                    selectedTextColor = SandCream,
                    indicatorColor = ChampagneGold.copy(alpha = 0.16f),
                    unselectedIconColor = SageMutedText,
                    unselectedTextColor = SageMutedText,
                  ),
                  modifier = Modifier.testTag(item.testTag),
                )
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
            containerColor = EucalyptusInset,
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
                  selectedIconColor = SandCream,
                  selectedTextColor = SandCream,
                  indicatorColor = ChampagneGold.copy(alpha = 0.16f),
                  unselectedIconColor = SageMutedText,
                  unselectedTextColor = SageMutedText,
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
