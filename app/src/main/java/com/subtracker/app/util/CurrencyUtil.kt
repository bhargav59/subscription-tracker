package com.subtracker.app.util

/**
 * Currency data class with code, symbol, and name.
 * Supports 50+ currencies as required by the PRD.
 */
data class CurrencyInfo(val code: String, val symbol: String, val name: String)

object CurrencyUtil {

    val currencies = listOf(
        CurrencyInfo("USD", "$", "US Dollar"),
        CurrencyInfo("EUR", "€", "Euro"),
        CurrencyInfo("GBP", "£", "British Pound"),
        CurrencyInfo("JPY", "¥", "Japanese Yen"),
        CurrencyInfo("INR", "₹", "Indian Rupee"),
        CurrencyInfo("NPR", "रू", "Nepalese Rupee"),
        CurrencyInfo("AUD", "A$", "Australian Dollar"),
        CurrencyInfo("CAD", "C$", "Canadian Dollar"),
        CurrencyInfo("CHF", "CHF", "Swiss Franc"),
        CurrencyInfo("CNY", "¥", "Chinese Yuan"),
        CurrencyInfo("SEK", "kr", "Swedish Krona"),
        CurrencyInfo("NZD", "NZ$", "New Zealand Dollar"),
        CurrencyInfo("MXN", "MX$", "Mexican Peso"),
        CurrencyInfo("SGD", "S$", "Singapore Dollar"),
        CurrencyInfo("HKD", "HK$", "Hong Kong Dollar"),
        CurrencyInfo("NOK", "kr", "Norwegian Krone"),
        CurrencyInfo("KRW", "₩", "South Korean Won"),
        CurrencyInfo("TRY", "₺", "Turkish Lira"),
        CurrencyInfo("RUB", "₽", "Russian Ruble"),
        CurrencyInfo("BRL", "R$", "Brazilian Real"),
        CurrencyInfo("ZAR", "R", "South African Rand"),
        CurrencyInfo("TWD", "NT$", "New Taiwan Dollar"),
        CurrencyInfo("DKK", "kr", "Danish Krone"),
        CurrencyInfo("PLN", "zł", "Polish Zloty"),
        CurrencyInfo("THB", "฿", "Thai Baht"),
        CurrencyInfo("IDR", "Rp", "Indonesian Rupiah"),
        CurrencyInfo("HUF", "Ft", "Hungarian Forint"),
        CurrencyInfo("CZK", "Kč", "Czech Koruna"),
        CurrencyInfo("ILS", "₪", "Israeli Shekel"),
        CurrencyInfo("CLP", "CLP$", "Chilean Peso"),
        CurrencyInfo("PHP", "₱", "Philippine Peso"),
        CurrencyInfo("AED", "د.إ", "UAE Dirham"),
        CurrencyInfo("COP", "COL$", "Colombian Peso"),
        CurrencyInfo("SAR", "﷼", "Saudi Riyal"),
        CurrencyInfo("MYR", "RM", "Malaysian Ringgit"),
        CurrencyInfo("RON", "lei", "Romanian Leu"),
        CurrencyInfo("ARS", "AR$", "Argentine Peso"),
        CurrencyInfo("BGN", "лв", "Bulgarian Lev"),
        CurrencyInfo("PEN", "S/.", "Peruvian Sol"),
        CurrencyInfo("PKR", "₨", "Pakistani Rupee"),
        CurrencyInfo("EGP", "E£", "Egyptian Pound"),
        CurrencyInfo("NGN", "₦", "Nigerian Naira"),
        CurrencyInfo("BDT", "৳", "Bangladeshi Taka"),
        CurrencyInfo("VND", "₫", "Vietnamese Dong"),
        CurrencyInfo("UAH", "₴", "Ukrainian Hryvnia"),
        CurrencyInfo("KES", "KSh", "Kenyan Shilling"),
        CurrencyInfo("QAR", "QR", "Qatari Riyal"),
        CurrencyInfo("GHS", "GH₵", "Ghanaian Cedi"),
        CurrencyInfo("LKR", "Rs", "Sri Lankan Rupee"),
        CurrencyInfo("KWD", "KD", "Kuwaiti Dinar"),
        CurrencyInfo("BHD", "BD", "Bahraini Dinar"),
    )

    /** Get currency by code, defaults to USD. */
    fun getByCode(code: String): CurrencyInfo =
        currencies.find { it.code == code } ?: currencies[0]

    /** Format amount with currency symbol. */
    fun format(amount: Double, currencyCode: String = "USD"): String {
        val currency = getByCode(currencyCode)
        return "${currency.symbol}${"%.2f".format(amount)}"
    }
}
