package com.michaelrmossman.onroad.ui

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.michaelrmossman.onroad.OnRoadApplication
import com.michaelrmossman.onroad.navigation.CurrentScreen

/* Used for Navigation3 app navigation */
class OnRoadViewModel: ViewModel() {

    val homeScreen = CurrentScreen.DataSetList

    val backStack = mutableStateListOf<CurrentScreen>(
        homeScreen
    )

    /* Avoid the double-tap BackButton exception, on
       screens that are called directly from home */
    fun home() {
        backStack.forEach { screen ->
            backStack.removeIf { screen ->
                screen != homeScreen
            }
        }
    }

    fun pop() {
        backStack.removeLastOrNull()
    }

    fun put(currentScreen: CurrentScreen) {
        backStack.add(currentScreen)
    }
}