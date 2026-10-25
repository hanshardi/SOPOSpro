package com.umkm.kasir

import com.umkm.kasir.data.model.CartItem
import com.umkm.kasir.data.model.FinancialSummary
import com.umkm.kasir.data.model.Product
import com.umkm.kasir.data.model.toRupiah
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KasirModelTest {

    @Test
    fun testCartItemCalculation() {
        val product = Product(
            id = 1L,
            name = "Beras 5kg",
            costPrice = 60000.0,
            sellingPrice = 75000.0,
            stock = 10
        )

        val cartItem = CartItem(product = product, quantity = 3)

        assertEquals(225000.0, cartItem.subtotal, 0.001)
        assertEquals(180000.0, cartItem.totalCost, 0.001)
    }

    @Test
    fun testFinancialSummaryCalculation() {
        val summary = FinancialSummary(
            totalIncome = 500000.0,
            totalCostOfGoods = 350000.0,
            totalExpense = 50000.0,
            transactionCount = 10,
            expenseCount = 2
        )

        assertEquals(150000.0, summary.grossProfit, 0.001)
        assertEquals(100000.0, summary.netProfit, 0.001)
    }

    @Test
    fun testStockAlertStatus() {
        val lowStockProduct = Product(
            id = 2L,
            name = "Minyak Goreng",
            costPrice = 14000.0,
            sellingPrice = 16000.0,
            stock = 3,
            minStockAlert = 5
        )

        assertTrue(lowStockProduct.isLowStock)
    }

    @Test
    fun testToRupiahFormatting() {
        val price = 50000.0
        val rupiah = price.toRupiah()
        assertTrue(rupiah.contains("50.000"))
    }
}
