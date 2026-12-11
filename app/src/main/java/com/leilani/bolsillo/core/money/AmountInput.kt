package com.leilani.bolsillo.core.money

/**
 * Estado del teclado numérico del registro de movimientos.
 * Acepta hasta 2 decimales y un máximo de 10 dígitos enteros.
 */
data class AmountInput(val text: String = "") {

    val cents: Long
        get() {
            if (text.isEmpty() || text == ".") return 0
            val parts = text.split('.')
            val pesos = parts[0].ifEmpty { "0" }.toLong()
            val dec = parts.getOrNull(1).orEmpty().padEnd(2, '0').take(2).toLong()
            return pesos * 100 + dec
        }

    /** Texto para mostrar: $1,234.5 mientras se escribe. */
    val display: String
        get() {
            if (text.isEmpty()) return "$0"
            val parts = text.split('.')
            val intPart = parts[0].ifEmpty { "0" }.toLong()
            val grouped = Money.formatShort(intPart * 100)
            return if (text.contains('.')) grouped + "." + parts.getOrElse(1) { "" } else grouped
        }

    fun press(key: Char): AmountInput = when {
        key == '.' -> when {
            text.contains('.') -> this
            text.isEmpty() -> copy(text = "0.")
            else -> copy(text = "$text.")
        }
        key.isDigit() -> {
            val decimals = text.substringAfter('.', missingDelimiterValue = "")
            val integers = text.substringBefore('.')
            when {
                text.contains('.') && decimals.length >= 2 -> this
                !text.contains('.') && integers.length >= MAX_INTEGER_DIGITS -> this
                text == "0" -> copy(text = key.toString())
                else -> copy(text = text + key)
            }
        }
        else -> this
    }

    fun backspace(): AmountInput = copy(text = text.dropLast(1))

    companion object {
        const val MAX_INTEGER_DIGITS = 10

        fun fromCents(cents: Long): AmountInput {
            if (cents <= 0) return AmountInput()
            val pesos = cents / 100
            val dec = cents % 100
            val text = when {
                dec == 0L -> pesos.toString()
                dec % 10 == 0L -> "$pesos.${dec / 10}"
                else -> "$pesos.${dec.toString().padStart(2, '0')}"
            }
            return AmountInput(text)
        }
    }
}
