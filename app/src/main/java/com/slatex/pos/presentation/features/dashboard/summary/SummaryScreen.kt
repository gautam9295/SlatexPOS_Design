package com.slatex.pos.presentation.features.dashboard.summary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.R
import com.slatex.pos.core.utils.extensions.hasRoleAccess
import com.slatex.pos.domain.model.RoleAccess
import com.slatex.pos.presentation.component.CommonChipCard
import com.slatex.pos.theme.AppBgWhite

@Composable
fun SummaryScreen(
    onBranchSummaryClick: () -> Unit,
    onTerminalSummaryClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBgWhite)
            .padding(AppDimens.padding16)
    ) {

        Text(
            text = "Summary",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(AppDimens.padding16)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(AppDimens.padding16),
            verticalAlignment = Alignment.Top
        ) {

           if(hasRoleAccess(RoleAccess.BranchSummary.id)) {
               CommonChipCard(
                   title = "Branch Summary",
                   icon = R.drawable.ic_branch_summary,
                   onClick = onBranchSummaryClick
               )
           }

            CommonChipCard(
                title = "Terminal Summary",
                icon = R.drawable.ic_terminal_summary,
                onClick = onTerminalSummaryClick
            )
        }
    }
}
