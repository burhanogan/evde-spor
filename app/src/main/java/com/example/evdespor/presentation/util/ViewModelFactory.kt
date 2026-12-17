package com.example.evdespor.presentation.util

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.evdespor.EvdeSporApp
import com.example.evdespor.di.AppContainer

/** AppContainer'dan bağımlılık alarak ViewModel üreten fabrika. */
inline fun <reified VM : ViewModel> appViewModelFactory(
    crossinline create: (AppContainer) -> VM
): ViewModelProvider.Factory = viewModelFactory {
    initializer {
        val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as EvdeSporApp
        create(app.container)
    }
}
