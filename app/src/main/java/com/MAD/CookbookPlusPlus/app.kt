package com.MAD.CookbookPlusPlus

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.material3.DrawerState
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.MAD.CookbookPlusPlus.nav.Route
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Info
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.MAD.CookbookPlusPlus.ui.components.LogOutButton
import com.MAD.CookbookPlusPlus.ui.components.MultiIconTopAppBar
import com.MAD.CookbookPlusPlus.ui.components.UpgradeAccountBtn
import com.MAD.CookbookPlusPlus.ui.screens.CookbookDetailScreen
import com.MAD.CookbookPlusPlus.ui.screens.FavoritesScreen
import com.MAD.CookbookPlusPlus.ui.screens.FunFactScreen
import com.MAD.CookbookPlusPlus.ui.screens.HomeScreen
import com.MAD.CookbookPlusPlus.ui.screens.ProfileScreen
import com.MAD.CookbookPlusPlus.ui.screens.RecipeDetailScreen
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(rootNavController: NavHostController) {
   val nav = rememberNavController()
   val drawerState: DrawerState = rememberDrawerState(DrawerValue.Closed)
   val scope = rememberCoroutineScope()                       // <-- coroutine scope for drawer actions

   val backStack by nav.currentBackStackEntryAsState()
   val currentRoute = backStack?.destination?.route ?: Route.Home.route
   // Provide a wrapper that closes the drawer then navigates
   val navigateAndClose: (String) -> Unit = { route ->
      scope.launch {
         drawerState.close()
         nav.navigate(route) {
            popUpTo(nav.graph.startDestinationId) { inclusive = true } // pop everything before home
            launchSingleTop = true
         }
      }
   }


   ModalNavigationDrawer(
      drawerState = drawerState,
      drawerContent = {
         DrawerContent(
            currentRoute = currentRoute,
            onNavigate = navigateAndClose,
            rootNavController = rootNavController
         )
      }
   ) {
      Scaffold(
         topBar = {
            MultiIconTopAppBar(
               title = "Cookbook++",
               scope = scope,
               onMenuClick = {
                  if (drawerState.isOpen) drawerState.close() else drawerState.open()
               },
               onBackClick = {
                  if (nav.previousBackStackEntry != null) {
                     nav.navigateUp()
                  }
               }
            )
         }
      ) { padding ->
         NavHost(
            navController = nav,
            startDestination = Route.Home.route,
            modifier = Modifier.padding(padding)
         ) {
            composable(Route.Home.route) {
               HomeScreen(onOpenCookbook = { id -> nav.navigate(Route.Cookbook.detail(id)) })
            }
            composable(Route.Cookbook.route) { back ->
               val id = back.arguments?.getString("cookbookId") ?: ""
               CookbookDetailScreen(
                  cookbookId = id,
                  onOpenRecipe = { rid -> nav.navigate(Route.Recipe.detail(rid)) }
               )
            }
            composable(Route.Recipe.route) { back ->
               val id = back.arguments?.getString("recipeId") ?: ""
               RecipeDetailScreen(recipeId = id)
            }

            composable(Route.FunFact.route) { back ->
               FunFactScreen()
            }
            composable(Route.Favorites.route) {
               FavoritesScreen(
                  onOpenCookbook = { id -> nav.navigate(Route.Cookbook.detail(id)) },
                  onOpenRecipe = { id -> nav.navigate(Route.Recipe.detail(id)) },
               )
            }
            composable(Route.Profile.route) { ProfileScreen() }
         }
      }
   }
}

@Composable
private fun DrawerContent(
   currentRoute: String,
   onNavigate: (String) -> Unit,
   rootNavController: NavHostController
) {
   val firebaseUser = FirebaseAuth.getInstance().currentUser
   val isEmailUser = firebaseUser?.providerData?.any { it.providerId == "password" } == true

   ModalDrawerSheet {
      // Home
      NavigationDrawerItem(
         icon = { Icon(Icons.Default.Home, contentDescription = null) },
         label = { Text("Home") },
         selected = currentRoute == Route.Home.route,
         onClick = { onNavigate(Route.Home.route) }
      )
      // Favorites
      if (firebaseUser?.isAnonymous != true) {
         NavigationDrawerItem(
            icon = { Icon(Icons.Default.Favorite, contentDescription = null) },
            label = { Text("Favorites") },
            selected = currentRoute == Route.Favorites.route,
            onClick = { onNavigate(Route.Favorites.route) }
         )
      }


      NavigationDrawerItem(
         icon = { Icon(Icons.Default.Info, contentDescription = null) },
         label = { Text("Today Fun Fact") },
         selected = currentRoute == Route.FunFact.route,
         onClick = { onNavigate(Route.FunFact.route) }
      )

      // Profile — only show for email/password users
      if (isEmailUser) {
         NavigationDrawerItem(
            icon = { Icon(Icons.Default.Person, contentDescription = null) },
            label = { Text("Profile") },
            selected = currentRoute == Route.Profile.route,
            onClick = { onNavigate(Route.Profile.route) }
         )
      }

      Spacer(modifier = Modifier.height(500.dp))

      // Bottom action: UpgradeAccountBtn or LogOutButton
      if (firebaseUser?.isAnonymous == true) {
         NavigationDrawerItem(
            label = { UpgradeAccountBtn { rootNavController.navigate("upgrade") } },
            selected = false,
            onClick = { rootNavController.navigate("upgrade") }
         )
      } else {
         NavigationDrawerItem(
            label = {
               LogOutButton {
                  FirebaseAuth.getInstance().signOut()
                  rootNavController.navigate("login") {
                     popUpTo("app") { inclusive = true }
                  }
               }
            },
            selected = false,
            onClick = {
               FirebaseAuth.getInstance().signOut()
               rootNavController.navigate("login") {
                  popUpTo("app") { inclusive = true }
               }
            }
         )
      }
   }
}



