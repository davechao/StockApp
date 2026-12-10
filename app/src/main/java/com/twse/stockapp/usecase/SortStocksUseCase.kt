package com.twse.stockapp.usecase

import com.twse.stockapp.model.SortField
import com.twse.stockapp.model.SortOption
import com.twse.stockapp.model.SortOrder
import com.twse.stockapp.model.Stock
import javax.inject.Inject

class SortStocksUseCase @Inject constructor() {

    /** 缺值（null）的個股無論升降序一律排在最後 */
    operator fun invoke(stocks: List<Stock>, option: SortOption): List<Stock> {
        val comparator = when (option.field) {
            SortField.CODE -> comparator(option.order) { it.code }
            SortField.CHANGE -> comparator(option.order) { it.change }
            SortField.TRADE_VOLUME -> comparator(option.order) { it.tradeVolume }
        }
        return stocks.sortedWith(comparator)
    }

    private fun <T : Comparable<T>> comparator(
        order: SortOrder,
        selector: (Stock) -> T?,
    ): Comparator<Stock> {
        val natural = naturalOrder<T>()
        val keyComparator: Comparator<T> =
            if (order == SortOrder.ASCENDING) natural else natural.reversed()
        return compareBy(nullsLast(keyComparator), selector)
    }
}
