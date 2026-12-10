package com.twse.stockapp.di

import com.twse.stockapp.repository.StockRepository
import com.twse.stockapp.repository.StockRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindStockRepository(impl: StockRepositoryImpl): StockRepository
}
