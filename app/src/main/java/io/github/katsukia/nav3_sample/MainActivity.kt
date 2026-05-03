package io.github.katsukia.nav3_sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import io.github.katsukia.nav3_sample.ui.theme.Nav3sampleTheme
import kotlinx.serialization.Serializable

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Nav3sampleTheme {
                Nav3sampleApp()
            }
        }
    }
}

@PreviewScreenSizes
@Composable
fun Nav3sampleApp() {
    val backStack = rememberNavBackStack(HomeDestination)
    val currentDestination = backStack.lastOrNull() as? AppDestination ?: HomeDestination

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            topLevelDestinations.forEach {
                item(
                    icon = {
                        Icon(
                            painterResource(it.icon),
                            contentDescription = it.label,
                            modifier = Modifier.size(NavigationIconSize)
                        )
                    },
                    label = { Text(it.label) },
                    selected = it == currentDestination,
                    onClick = {
                        if (currentDestination != it) {
                            backStack.removeLastOrNull()
                            backStack.add(it)
                        }
                    }
                )
            }
        }
    ) {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            NavDisplay(
                backStack = backStack,
                onBack = { backStack.removeLastOrNull() },
                modifier = Modifier.padding(innerPadding),
                entryProvider = entryProvider {
                    topLevelDestinations.forEach { destination ->
                        entry(destination) {
                            DestinationScreen(
                                destination = destination,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            )
        }
    }
}

sealed interface AppDestination : NavKey {
    val label: String
    val icon: Int
}

@Serializable
data object HomeDestination : AppDestination {
    override val label = "Home"
    override val icon = R.drawable.ic_home
}

@Serializable
data object FavoritesDestination : AppDestination {
    override val label = "Favorites"
    override val icon = R.drawable.ic_favorite
}

@Serializable
data object ProfileDestination : AppDestination {
    override val label = "Profile"
    override val icon = R.drawable.ic_account_box
}

private val topLevelDestinations = listOf(
    HomeDestination,
    FavoritesDestination,
    ProfileDestination,
)

private val NavigationIconSize = 24.dp

@Composable
fun DestinationScreen(
    destination: AppDestination,
    modifier: Modifier = Modifier,
) {
    when (destination) {
        HomeDestination -> HomeScreen(modifier)
        FavoritesDestination -> FavoritesScreen(modifier)
        ProfileDestination -> ProfileScreen(modifier)
    }
}

@Composable
private fun HomeScreen(modifier: Modifier = Modifier) {
    MockScreenScaffold(
        title = "Home",
        subtitle = "今日のナビゲーションサンプル",
        modifier = modifier,
    ) {
        MockInfoCard(
            title = "Today",
            body = "Navigation 3 のバックスタックでトップ画面を表示しています。"
        )
        MockInfoCard(
            title = "Recent",
            body = "Favorites と Profile に移動しても、それぞれの destination として描画されます。"
        )
        AssistChip(
            onClick = {},
            label = { Text("NavDisplay active") }
        )
    }
}

@Composable
private fun FavoritesScreen(modifier: Modifier = Modifier) {
    MockScreenScaffold(
        title = "Favorites",
        subtitle = "保存した項目",
        modifier = modifier,
    ) {
        MockInfoCard(
            title = "Compose patterns",
            body = "よく使う UI パターンをすぐ見返せるように保存しています。"
        )
        MockInfoCard(
            title = "Navigation notes",
            body = "型安全な NavKey と保存可能なバックスタックのメモです。"
        )
        MockInfoCard(
            title = "Sample screens",
            body = "モック画面を destination ごとに切り替えて確認できます。"
        )
    }
}

@Composable
private fun ProfileScreen(modifier: Modifier = Modifier) {
    MockScreenScaffold(
        title = "Profile",
        subtitle = "Katsuki Sample",
        modifier = modifier,
    ) {
        MockInfoCard(
            title = "Status",
            body = "Android sample project を Navigation 3 に移行済みです。"
        )
        MockInfoCard(
            title = "Stats",
            body = "3 top-level destinations / 1 NavDisplay / fixed 24dp navigation icons"
        )
        AssistChip(
            onClick = {},
            label = { Text("Ready for UI expansion") }
        )
    }
}

@Composable
private fun MockScreenScaffold(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        content()
    }
}

@Composable
private fun MockInfoCard(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    Nav3sampleTheme {
        Greeting("Android")
    }
}
