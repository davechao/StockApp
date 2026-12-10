package com.twse.stockapp.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.twse.stockapp.model.SortOption
import com.twse.stockapp.ui.stocklist.labelRes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SortBottomSheet(
    selected: SortOption,
    onSelect: (SortOption) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        SortOption.All.forEach { option ->
            ListItem(
                headlineContent = { Text(stringResource(option.labelRes)) },
                trailingContent = { RadioButton(selected = option == selected, onClick = null) },
                modifier = Modifier.clickable { onSelect(option) },
            )
        }
        Spacer(Modifier.navigationBarsPadding())
    }
}
