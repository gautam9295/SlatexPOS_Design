package com.slatex.pos.navigation

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.slatex.pos.domain.event_bus.EventBusCustom
import com.slatex.pos.domain.event_bus.EventType
import com.slatex.pos.domain.event_bus.models.CommonBoolEventModel
import com.slatex.pos.presentation.features.auth.login.LoginScreen
import com.slatex.pos.presentation.features.auth.pin.PinScreen
import com.slatex.pos.presentation.features.auth.splash.SplashScreen
import com.slatex.pos.presentation.features.dashboard.DashboardScreen
import com.slatex.pos.presentation.features.order.OrderScreen
import com.slatex.pos.presentation.features.order.extra_ingredient.ui.ExtraIngScreen

@Composable
fun NavigationRoot(
    modifier: Modifier = Modifier,
    startDestination: Screen = Screen.Splash
) {
    val nav = remember(startDestination) {
        NavigationManager(startDestination)
    }
    val resultStore = rememberResultStore()
    val listDetailStrategy = rememberListDetailSceneStrategy<Screen>()

    LaunchedEffect(Unit) {
        EventBusCustom.subscribe<CommonBoolEventModel>(
            tag = EventType.LOGOUT_EVENT,
            scope = this
        ) { event ->
            if (event.isTrue) {
                nav.navigateReplace(Screen.Login)
            }
        }
        EventBusCustom.subscribe<CommonBoolEventModel>(
            tag = EventType.AUTO_LOCK,
            scope = this
        ) { event ->
            if (event.isTrue && nav.currentScreenOrNull() != Screen.Pin) {
                nav.navigateReplace(Screen.Pin)
            }
        }
    }

    val entryProvider = remember(nav.backStack) {
        entryProvider {

            entry(Screen.Splash) {
                SplashScreen { next ->
                    nav.navigateReplace(next)
                }
            }

            entry(Screen.Login) {
                LoginScreen {
                    nav.navigate(Screen.Pin)
                }
            }

            entry(Screen.Pin) {
                PinScreen {
                    nav.navigateReplace(it)
                }
            }

            entry(Screen.Dashboard) {
                DashboardScreen(
                    onNavigate = {
                        nav.navigateReplace(it)
                    },
                    onNewOrder = { model ->
                        nav.navigate(Screen.Order(model))
//                        nav.navigateForTwoPan(
//                            listOf(
//                                Screen.Menu(model),
//                                Screen.Cart(model)
//                            )
//                        )
                    },
                    onOrderItemClick = { model ->
                        nav.navigate(Screen.Order(model))
//                        nav.navigateForTwoPan(
//                            listOf(
//                                Screen.Menu(model),
//                                Screen.Cart(model)
//                            )
//                        )
                    }
                )
            }

            entry<Screen.Order>(
//                metadata = TwoPaneScene.twoPane()
            ) { key ->
                OrderScreen(
                    allOrderData = key.allOrderData,
                    onBack = {
                        nav.navigateBack()
//                        nav.navigateBackForTwoPan()
                    },
                    onNavigateToExtraIngredient = { menuItem, itemCartModel, orderType ->
                        nav.navigate(
                            Screen.ExtraIngredient(
                                menuItem = menuItem,
                                itemCartModel = itemCartModel,
                                orderType = orderType
                            )
                        )
                    }
                )
            }

//            entry<Screen.Cart>(
//                metadata = TwoPaneScene.twoPane()
//            ) { key ->
//                CartScreen(
//                    resultStore = resultStore,
//                    newOrderDataModel = key.newOrderDataModel
//                )
//            }


            entry<Screen.ExtraIngredient> { key ->
                ExtraIngScreen(
                    menuItem = key.menuItem,
                    itemCartModel = key.itemCartModel,
                    orderType = key.orderType,
                    onBack = { nav.navigateBack() }
                )
            }
        }
    }

    NavDisplay(
        modifier = modifier,
        backStack = nav.backStack,
        onBack = { nav.navigateBack() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        sceneStrategy = listDetailStrategy,
        entryProvider = entryProvider,
        transitionSpec = {
            slideInHorizontally { it } togetherWith
                    slideOutHorizontally { -it }
        },
        popTransitionSpec = {
            slideInHorizontally { -it } togetherWith
                    slideOutHorizontally { it }
        },
        predictivePopTransitionSpec = {
            slideInHorizontally { -it } togetherWith
                    slideOutHorizontally { it }
        },
    )
}
