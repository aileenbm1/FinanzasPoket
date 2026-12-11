package com.leilani.bolsillo.core.ui

import androidx.annotation.StringRes
import com.leilani.bolsillo.R
import com.leilani.bolsillo.core.time.PeriodType
import com.leilani.bolsillo.feature.movements.domain.MovementType
import com.leilani.bolsillo.feature.movements.domain.PaymentMethod
import com.leilani.bolsillo.feature.movements.domain.Profile
import com.leilani.bolsillo.feature.movements.domain.ProfileFilter

@get:StringRes
val PaymentMethod.label: Int
    get() = when (this) {
        PaymentMethod.CASH -> R.string.payment_cash
        PaymentMethod.DEBIT -> R.string.payment_debit
        PaymentMethod.CREDIT -> R.string.payment_credit
        PaymentMethod.TRANSFER -> R.string.payment_transfer
    }

@get:StringRes
val Profile.label: Int
    get() = when (this) {
        Profile.PERSONAL -> R.string.profile_personal
        Profile.BUSINESS -> R.string.profile_business
    }

@get:StringRes
val ProfileFilter.label: Int
    get() = when (this) {
        ProfileFilter.ALL -> R.string.profile_all
        ProfileFilter.PERSONAL -> R.string.profile_personal
        ProfileFilter.BUSINESS -> R.string.profile_business
    }

@get:StringRes
val MovementType.label: Int
    get() = when (this) {
        MovementType.INCOME -> R.string.type_income
        MovementType.EXPENSE -> R.string.type_expense
    }

@get:StringRes
val PeriodType.label: Int
    get() = when (this) {
        PeriodType.DAY -> R.string.period_day
        PeriodType.WEEK -> R.string.period_week
        PeriodType.MONTH -> R.string.period_month
        PeriodType.YEAR -> R.string.period_year
        PeriodType.CUSTOM -> R.string.period_custom
    }
