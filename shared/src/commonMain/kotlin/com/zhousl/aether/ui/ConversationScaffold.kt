package com.zhousl.aether.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import com.zhousl.aether.ui.theme.AetherBackground
import com.zhousl.aether.ui.theme.LocalAetherBackdrop
import com.zhousl.aether.ui.theme.LocalAetherContentScrolled
import com.zhousl.aether.ui.theme.LocalAetherMiuixEnabled
import com.zhousl.aether.ui.theme.rememberAetherBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop

@Composable
fun AetherConversationScaffold(
    contentScrolled: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit,
) {
    val backdrop = rememberAetherBackdrop(AetherBackground)
    CompositionLocalProvider(
        LocalAetherBackdrop provides backdrop,
        LocalAetherContentScrolled provides contentScrolled,
    ) {
        Scaffold(
            modifier = modifier,
            containerColor = AetherBackground,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            content = content,
        )
    }
}

@Composable
fun AetherConversationBackdrop(content: @Composable BoxScope.() -> Unit) {
    val backdrop = LocalAetherBackdrop.current
    val miuixBackground = if (LocalAetherMiuixEnabled.current) Modifier.background(AetherBackground) else Modifier
    CompositionLocalProvider(LocalAetherBackdrop provides null) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .then(if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier)
                    .then(miuixBackground),
            content = content,
        )
    }
}
