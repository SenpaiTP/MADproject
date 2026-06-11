package com.MAD.CookbookPlusPlus.ui.components
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.min

/**
 * A simple reusable vertical scrollbar for Lazy lists or grids.
 * Works with LazyListState or LazyGridState.
 */
@Composable
fun VerticalScrollbar(
   modifier: Modifier = Modifier,
   scrollProgress: Float,
   visibleFraction: Float,
   color: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
) {
   val clampedProgress = min(1f, max(0f, scrollProgress))
   val thumbHeightFraction = visibleFraction.coerceIn(0.05f, 1f)

   Box(
      modifier = modifier
         .fillMaxHeight()
         .width(8.dp),
      contentAlignment = Alignment.TopEnd
   ) {
      Box(
         modifier = Modifier
            .fillMaxHeight(thumbHeightFraction)
            .width(6.dp)
            .align(Alignment.TopEnd)
            .offset(
               y = (clampedProgress * (1f - thumbHeightFraction) * 400).dp
            )
            .clip(MaterialTheme.shapes.small)
            .background(color)
      )
   }
}

/**
 * Helper for LazyVerticalGrid
 */
@Composable
fun LazyGridScrollbar(
   gridState: LazyGridState,
   totalItems: Int,
   modifier: Modifier = Modifier
) {
   val visibleItems = gridState.layoutInfo.visibleItemsInfo.size.coerceAtLeast(1)
   val firstVisibleIndex = gridState.firstVisibleItemIndex

   val scrollProgress = if (totalItems > visibleItems)
      firstVisibleIndex.toFloat() / (totalItems - visibleItems).toFloat()
   else 0f

   val visibleFraction = visibleItems.toFloat() / totalItems.toFloat()

   VerticalScrollbar(
      modifier = modifier,
      scrollProgress = scrollProgress,
      visibleFraction = visibleFraction
   )
}

@Composable
fun LazyListScrollbar(
   listState: LazyListState,
   totalItems: Int,
   modifier: Modifier = Modifier
) {
   val visibleItems = listState.layoutInfo.visibleItemsInfo.size.coerceAtLeast(1)
   val firstVisibleIndex = listState.firstVisibleItemIndex

   val scrollProgress = if (totalItems > visibleItems)
      firstVisibleIndex.toFloat() / (totalItems - visibleItems).toFloat()
   else 0f

   val visibleFraction = visibleItems.toFloat() / totalItems.toFloat()

   VerticalScrollbar(
      modifier = modifier,
      scrollProgress = scrollProgress,
      visibleFraction = visibleFraction
   )
}
