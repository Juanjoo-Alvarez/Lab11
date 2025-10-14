package com.example.lab11

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.lab11.data.local.AppDatabase
import com.example.lab11.data.repository.CharacterRepository
import com.example.lab11.data.repository.LocationRepository
import com.example.lab11.data.repository.UserPreferencesRepository
import com.example.lab11.navigation.*
import com.example.lab11.ui.screens.*
import com.example.lab11.ui.theme.Lab11Theme
import com.example.lab11.viewmodel.*
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Lab11Theme {
                RickAndMortyApp()
            }
        }
    }
}

@Composable
fun RickAndMortyApp() {
    val context = LocalContext.current
    val navController = rememberNavController()

    val database = remember { AppDatabase.getDatabase(context) }
    val userPrefsRepo = remember { UserPreferencesRepository(context) }
    val characterRepo = remember { CharacterRepository(database.characterDao()) }
    val locationRepo = remember { LocationRepository(database.locationDao()) }

    NavHost(
        navController = navController,
        startDestination = SplashRoute
    ) {
        // Splash Screen
        composable<SplashRoute> {
            val loginViewModel: LoginViewModel = viewModel(
                factory = LoginViewModelFactory(userPrefsRepo, characterRepo, locationRepo)
            )

            SplashScreen(
                loginViewModel = loginViewModel,
                onNavigateToLogin = {
                    navController.navigate(LoginRoute) {
                        popUpTo(SplashRoute) { inclusive = true }
                    }
                },
                onNavigateToMain = {
                    navController.navigate(MainRoute) {
                        popUpTo(SplashRoute) { inclusive = true }
                    }
                }
            )
        }

        // Login Screen
        composable<LoginRoute> {
            val loginViewModel: LoginViewModel = viewModel(
                factory = LoginViewModelFactory(userPrefsRepo, characterRepo, locationRepo)
            )

            LoginScreen(
                loginViewModel = loginViewModel,
                onNavigateToMain = {
                    navController.navigate(MainRoute) {
                        popUpTo(LoginRoute) { inclusive = true }
                    }
                }
            )
        }

        // Main Screen con Bottom Navigation
        composable<MainRoute> {
            MainScreen(
                characterRepo = characterRepo,
                locationRepo = locationRepo,
                userPrefsRepo = userPrefsRepo,
                onLogout = {
                    navController.navigate(LoginRoute) {
                        popUpTo(MainRoute) { inclusive = true }
                    }
                }
            )
        }
    }
}

@Composable
fun MainScreen(
    characterRepo: CharacterRepository,
    locationRepo: LocationRepository,
    userPrefsRepo: UserPreferencesRepository,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val context = LocalContext.current

    Scaffold(
        bottomBar = {
            BottomNavigationBar(navController = navController)
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = CharactersGraph,
            modifier = Modifier.padding(paddingValues)
        ) {
            // Characters Nested Navigation
            navigation<CharactersGraph>(
                startDestination = CharactersListRoute
            ) {
                composable<CharactersListRoute> {
                    val characterViewModel: CharacterViewModel = viewModel(
                        factory = CharacterViewModelFactory(characterRepo)
                    )

                    BackHandler {
                        (context as ComponentActivity).finish()
                    }

                    CharactersListScreen(
                        characterViewModel = characterViewModel,
                        onCharacterClick = { characterId ->
                            navController.navigate(CharacterDetailRoute(characterId = characterId))
                        }
                    )
                }

                composable<CharacterDetailRoute> { backStackEntry ->
                    val route = backStackEntry.toRoute<CharacterDetailRoute>()
                    val characterViewModel: CharacterViewModel = viewModel(
                        factory = CharacterViewModelFactory(characterRepo)
                    )

                    CharacterDetailScreen(
                        characterViewModel = characterViewModel,
                        characterId = route.characterId,
                        onBackClick = {
                            navController.popBackStack()
                        }
                    )
                }
            }

            // Locations Nested Navigation
            navigation<LocationsGraph>(
                startDestination = LocationsListRoute
            ) {
                composable<LocationsListRoute> {
                    val locationViewModel: LocationViewModel = viewModel(
                        factory = LocationViewModelFactory(locationRepo)
                    )

                    LocationsListScreen(
                        locationViewModel = locationViewModel,
                        onLocationClick = { locationId ->
                            navController.navigate(LocationDetailRoute(locationId = locationId))
                        }
                    )
                }

                composable<LocationDetailRoute> { backStackEntry ->
                    val route = backStackEntry.toRoute<LocationDetailRoute>()
                    val locationViewModel: LocationViewModel = viewModel(
                        factory = LocationViewModelFactory(locationRepo)
                    )

                    LocationDetailScreen(
                        locationViewModel = locationViewModel,
                        locationId = route.locationId,
                        onBackClick = {
                            navController.popBackStack()
                        }
                    )
                }
            }

            // Profile (sin nested navigation)
            navigation<ProfileGraph>(
                startDestination = ProfileRoute
            ) {
                composable<ProfileRoute> {
                    val loginViewModel: LoginViewModel = viewModel(
                        factory = LoginViewModelFactory(userPrefsRepo, characterRepo, locationRepo)
                    )

                    ProfileScreen(
                        loginViewModel = loginViewModel,
                        onLogout = onLogout
                    )
                }
            }
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavHostController) {
    val items = listOf(
        BottomNavItem(
            title = "Characters",
            selectedIcon = Icons.Filled.Person,
            unselectedIcon = Icons.Filled.Person,
            route = CharactersGraph
        ),
        BottomNavItem(
            title = "Locations",
            selectedIcon = Icons.Filled.Place,
            unselectedIcon = Icons.Filled.Place,
            route = LocationsGraph
        ),
        BottomNavItem(
            title = "Profile",
            selectedIcon = Icons.Filled.AccountCircle,
            unselectedIcon = Icons.Filled.AccountCircle,
            route = ProfileGraph
        )
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        items.forEach { item ->
            val isSelected = currentDestination?.route?.contains(item.route::class.qualifiedName ?: "") == true

            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.title
                    )
                },
                label = { Text(item.title) },
                selected = isSelected,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

data class BottomNavItem(
    val title: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val route: Any
)

@Composable
fun SplashScreen(
    loginViewModel: LoginViewModel,
    onNavigateToLogin: () -> Unit,
    onNavigateToMain: () -> Unit
) {
    val userName by loginViewModel.userName.collectAsState(initial = null)

    LaunchedEffect(Unit) {
        delay(1500)
        if (userName != null) {
            onNavigateToMain()
        } else {
            onNavigateToLogin()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Rick & Morty",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@Composable
fun LoginScreen(
    loginViewModel: LoginViewModel,
    onNavigateToMain: () -> Unit
) {
    val context = LocalContext.current
    val name by loginViewModel.nameInput.collectAsState()
    val isLoading by loginViewModel.isLoading.collectAsState()

    BackHandler {
        (context as ComponentActivity).finish()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {

        Spacer(modifier = Modifier.height(60.dp))

        Box(
            modifier = Modifier
                .size(200.dp)
                .background(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Rick & Morty\nLOGO",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { loginViewModel.onNameChange(it) },
                label = { Text("Nombre") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading,
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    loginViewModel.login(
                        onSuccess = onNavigateToMain
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = !isLoading && name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(
                        text = "Iniciar Sesión",
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }

        Text(
            text = "Juan Jose Rivas Alvarez - 24856",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
    }
}