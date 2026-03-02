package com.slatex.pos.di

import com.slatex.pos.data.payment.CashPaymentHandler
import com.slatex.pos.data.payment.pax.PaxPaymentHandler
import com.slatex.pos.domain.data.payment.PaymentHandler
import com.slatex.pos.domain.data.payment.PaymentType
import dagger.MapKey
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoMap

@MapKey
annotation class EnumKey(val value: PaymentType)

@Module
@InstallIn(SingletonComponent::class)
object PaymentModule {

    @Provides
    @IntoMap
    @EnumKey(PaymentType.Cash)
    fun provideCashHandler(cashPaymentHandler: CashPaymentHandler): PaymentHandler = cashPaymentHandler

    /*@Provides
    @IntoMap
    @EnumKey(PaymentType.Elavon)
    fun provideElavonHandler(elavonPaymentHandler: ElavonPaymentHandler): PaymentHandler = elavonPaymentHandler*/


    @Provides
    @IntoMap
    @EnumKey(PaymentType.Pax)
    fun providePaxHandler(paxPaymentHandler: PaxPaymentHandler): PaymentHandler = paxPaymentHandler

}
