package com.twse.stockapp.ui.stocklist

import androidx.annotation.StringRes
import com.twse.stockapp.R
import com.twse.stockapp.model.SortField
import com.twse.stockapp.model.SortOption
import com.twse.stockapp.model.SortOrder

@get:StringRes
val SortOption.labelRes: Int
    get() = when (field) {
        SortField.CODE -> if (order == SortOrder.DESCENDING) R.string.sort_code_desc else R.string.sort_code_asc
        SortField.CHANGE -> if (order == SortOrder.DESCENDING) R.string.sort_change_desc else R.string.sort_change_asc
        SortField.TRADE_VOLUME -> if (order == SortOrder.DESCENDING) R.string.sort_volume_desc else R.string.sort_volume_asc
    }
