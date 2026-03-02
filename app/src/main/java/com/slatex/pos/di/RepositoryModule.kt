package com.slatex.pos.di

import com.slatex.pos.data.repositories.table_layout.TableUpdateRepository
import com.slatex.pos.data.repositories.table_layout.TableUpdateRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindTableUpdateRepository(
        impl: TableUpdateRepositoryImpl
    ): TableUpdateRepository
}
