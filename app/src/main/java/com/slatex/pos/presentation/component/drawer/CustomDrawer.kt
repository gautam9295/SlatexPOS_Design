package com.slatex.pos.presentation.component.drawer

import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.slatex.pos.R
import com.slatex.pos.navigation.DashBoardScreenRoutes
import com.slatex.pos.presentation.component.drawer.dto.DrawerItem
import com.slatex.pos.presentation.component.drawer.dto.DrawerUser
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.AppDimens.drawerRoundedCorner
import com.slatex.pos.theme.AppDimens.padding24
import com.slatex.pos.theme.AppDimens.elevation8
import com.slatex.pos.theme.AppDimens.padding16
import com.slatex.pos.theme.drawerHighlightColor

@Composable
fun CustomDrawer(
    itemsTop: List<DrawerItem>,
    itemsBottom: List<DrawerItem>,
    selectedKey: DashBoardScreenRoutes,
    user: DrawerUser,
    onItemClick: (DashBoardScreenRoutes) -> Unit,
    onLogoutClick: () -> Unit,
    expandedWidth: Dp,
    collapsedWidth: Dp,
    backgroundColor: Color = Color.White,
    highlightColor: Color = drawerHighlightColor,
    contentColor: Color = drawerHighlightColor,
    modifier: Modifier = Modifier,
    onToggle: (Boolean) -> Unit = {},
    forceExpanded: Boolean? = null
) {
    var internalExpanded by remember { mutableStateOf(false) }
    val expanded by remember(forceExpanded, internalExpanded) {
        derivedStateOf { forceExpanded ?: internalExpanded }
    }

    val transition = updateTransition(targetState = expanded, label = "DrawerTransition")
    val width by transition.animateDp(label = "drawerWidth") { if (it) expandedWidth else collapsedWidth }
    val startPadding by transition.animateDp(label = "startPadding") { if (it) padding24 else padding16 }




    Box(
        modifier = modifier
            .width(width)
            .fillMaxHeight()
            .shadow(
                elevation = elevation8,
                shape = RoundedCornerShape(
                    topEnd = drawerRoundedCorner,
                    bottomEnd = drawerRoundedCorner
                )
            )
            .background(
                backgroundColor,
                shape = RoundedCornerShape(
                    topEnd = drawerRoundedCorner,
                    bottomEnd = drawerRoundedCorner
                )
            )
            .padding(vertical = AppDimens.padding16)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {

            // TOP AREA (Scrolls if needed)
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(
                        top = AppDimens.padding6,
                        start = AppDimens.padding8,
                        end = AppDimens.padding8
                    )
            ) {

                // Toggle item
                item {
                    Box(
                        modifier = Modifier
                            .padding(start = startPadding)
                            .size(width = 48.dp, height = 44.dp)
                            .clip(RoundedCornerShape(AppDimens.radius12))
                            .background(highlightColor)
                            .shadow(
                                elevation = AppDimens.elevation8,
                                shape = RoundedCornerShape(AppDimens.radius12)
                            )
                            .clickable {
                                val newState = !expanded
                                internalExpanded = newState
                                onToggle(newState)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_sidebar_pin),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(AppDimens.iconSize24)
                        )
                    }
                    Spacer(Modifier.height(AppDimens.padding24))
                }

                // Top drawer items
                items(itemsTop, key = { it.title }) { item ->
                    DrawerRow(
                        item = item,
                        expanded = expanded,
                        selected = item.key == selectedKey,
                        highlightColor = highlightColor,
                        contentColor = contentColor,
                        onClick = { onItemClick(item.key) }
                    )
                }
            }

            // BOTTOM AREA (Fixed, never scrolls)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = AppDimens.padding8,
                        end = AppDimens.padding8,
                        bottom = AppDimens.padding6
                    )
            ) {
                itemsBottom.forEach { item ->
                    DrawerRow(
                        item = item,
                        expanded = expanded,
                        selected = false,
                        highlightColor = highlightColor,
                        contentColor = contentColor,
                        onClick = { onItemClick(item.key) }
                    )
                }

                DrawerUserSection(
                    user = user,
                    expanded = expanded,
                    contentColor = contentColor,
                    onLogoutClick = onLogoutClick
                )
            }
        }

    }


}
