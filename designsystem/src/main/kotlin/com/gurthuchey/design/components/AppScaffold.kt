package com.gurthuchey.design.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.gurthuchey.design.icons.Symbol
import com.gurthuchey.design.icons.SymbolGlyph

data class NavTab(val route: String, val label: String, val glyph: SymbolGlyph)

@Composable
fun AppScaffold(
    tabs: List<NavTab>,
    current: String,
    onTab: (String) -> Unit,
    fab: (@Composable () -> Unit)?,
    topBar: @Composable () -> Unit,
    snackbarHost: SnackbarHostState,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        topBar = topBar,
        snackbarHost = { SnackbarHost(snackbarHost) },
        floatingActionButton = { fab?.invoke() },
        bottomBar = {
            NavigationBar {
                tabs.forEach { tab ->
                    val selected = tab.route == current
                    NavigationBarItem(
                        selected = selected,
                        onClick = { onTab(tab.route) },
                        icon = { Symbol(tab.glyph, filled = selected) },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
        content = content,
    )
}
