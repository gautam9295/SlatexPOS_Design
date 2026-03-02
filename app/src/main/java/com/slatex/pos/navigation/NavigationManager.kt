package com.slatex.pos.navigation

import androidx.compose.runtime.mutableStateListOf

class NavigationManager(
    startDestination: Screen
) {

    val backStack = mutableStateListOf<Screen>().apply {
        add(startDestination) // 🔑 First frame is correct
    }

    fun navigate(screen: Screen) {
        backStack.add(screen)
    }
    fun navigateForTwoPan(screenList:List<Screen>){
        backStack.addAll(screenList)
    }

    fun navigateReplace(screen: Screen) {
        backStack.clear()
        backStack.add(screen)
    }

    fun navigateBack() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }
    fun navigateBackForTwoPan() {
        if (backStack.size > 2) {
//            backStack.removeAll(listOf(Screen.Menu,Screen.Cart).toSet())

            backStack.removeAt(backStack.lastIndex)
            backStack.removeAt(backStack.lastIndex)
        } else {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    fun currentScreenOrNull(): Screen? = backStack.lastOrNull()

}

