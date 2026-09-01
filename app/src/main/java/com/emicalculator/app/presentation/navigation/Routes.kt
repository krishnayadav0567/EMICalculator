package com.emicalculator.app.presentation.navigation

/** Navigation routes. */
object Routes {
    const val HOME = "home"
    const val LOANS = "loans"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
    const val CALCULATOR = "calculator"
    const val RESULT = "result/{principal}/{rate}/{tenure}/{mode}"
    const val AMORTIZATION = "amortization/{principal}/{rate}/{tenure}"
    const val PART_PAYMENT = "partpayment"
    const val COMPARE = "compare"
    const val LOAN_DETAIL = "loan_detail/{loanId}"

    fun result(principal: Double, rate: Double, tenure: Int, mode: String) =
        "result/$principal/$rate/$tenure/$mode"

    fun amortization(principal: Double, rate: Double, tenure: Int) =
        "amortization/$principal/$rate/$tenure"

    fun loanDetail(id: Long) = "loan_detail/$id"
}
