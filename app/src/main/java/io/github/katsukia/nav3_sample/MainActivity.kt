package io.github.katsukia.nav3_sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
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
                            contentDescription = it.label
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
                            Greeting(name = "Android")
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
