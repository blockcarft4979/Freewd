package com.freewdcmkt.bck.components.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun CommonItemCard(
    modifier: Modifier = Modifier,
    roundDp: Int = 16,
    content: @Composable ColumnScope.() -> Unit
) {

    Card(shape = RoundedCornerShape(roundDp.dp)) {
        Column(modifier = modifier, content = content)
    }
}