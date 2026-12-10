package com.twse.stockapp.model

enum class SortField { CODE, CHANGE, TRADE_VOLUME }

enum class SortOrder { DESCENDING, ASCENDING }

data class SortOption(val field: SortField, val order: SortOrder) {
    companion object {
        /** 預設：依股票代號降序 */
        val Default = SortOption(SortField.CODE, SortOrder.DESCENDING)

        val All: List<SortOption> = SortField.entries.flatMap { field ->
            listOf(
                SortOption(field, SortOrder.DESCENDING),
                SortOption(field, SortOrder.ASCENDING),
            )
        }
    }
}
