package com.mybudget.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object BudgetStore {
    private const val PREFS = "my_budget_local"
    private const val KEY_STATE = "state"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun defaultState(): JSONObject = JSONObject().apply {
        put("totalBudget", 6944.44)
        put("currency", "₱")
        put("categories", JSONArray().put("Food & Drinks").put("Transportation").put("Personal Expense").put("Bills").put("Savings"))
        put("expenses", JSONArray())
    }

    fun load(context: Context): JSONObject {
        val raw = prefs(context).getString(KEY_STATE, null) ?: return defaultState()
        return try { JSONObject(raw) } catch (_: Exception) { defaultState() }
    }

    fun save(context: Context, state: JSONObject) {
        prefs(context).edit().putString(KEY_STATE, state.toString()).apply()
        BudgetWidgetProvider.refreshAll(context)
    }

    fun addExpense(context: Context, amount: Double, category: String, note: String = ""): Boolean {
        if (amount <= 0.0 || category.isBlank()) return false
        val state = load(context)
        val expenses = state.optJSONArray("expenses") ?: JSONArray()
        val item = JSONObject().apply {
            put("id", System.currentTimeMillis().toString())
            put("amount", amount)
            put("category", category)
            put("note", note)
            put("date", System.currentTimeMillis())
        }
        expenses.put(item)
        state.put("expenses", expenses)
        save(context, state)
        return true
    }

    fun spent(state: JSONObject): Double {
        val expenses = state.optJSONArray("expenses") ?: JSONArray()
        var total = 0.0
        for (i in 0 until expenses.length()) total += expenses.optJSONObject(i)?.optDouble("amount", 0.0) ?: 0.0
        return total
    }

    fun money(value: Double): String = "₱" + String.format(java.util.Locale.US, "%,.2f", value)
}
