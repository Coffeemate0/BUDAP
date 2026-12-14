package com.mybudget.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BudgetWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { updateOne(context, manager, it) }
    }

    companion object {
        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, BudgetWidgetProvider::class.java))
            ids.forEach { updateOne(context, manager, it) }
        }

        private fun updateOne(context: Context, manager: AppWidgetManager, id: Int) {
            val state = BudgetStore.load(context)
            val budget = state.optDouble("totalBudget", 0.0)
            val spent = BudgetStore.spent(state)
            val remaining = budget - spent
            val pct = if (budget > 0) ((remaining / budget) * 100).toInt().coerceIn(0, 100) else 0
            val views = RemoteViews(context.packageName, R.layout.widget_budget)
            views.setTextViewText(R.id.widget_balance, BudgetStore.money(remaining))
            views.setTextViewText(R.id.widget_percent, "$pct% remaining")
            views.setTextViewText(R.id.widget_status, when {
                remaining <= 0 -> "OVER BUDGET"
                pct <= 10 -> "CRITICAL BUDGET"
                pct <= 30 -> "LOW BUDGET ALERT"
                else -> "BUDGET ON TRACK"
            })
            views.setProgressBar(R.id.widget_progress, 100, pct, false)

            val expenses = state.optJSONArray("expenses")
            val recent = (expenses?.length() ?: 0)
            val names = arrayOf(R.id.widget_recent_1, R.id.widget_recent_2, R.id.widget_recent_3)
            val amounts = arrayOf(R.id.widget_amount_1, R.id.widget_amount_2, R.id.widget_amount_3)
            for (slot in 0..2) {
                val index = recent - 1 - slot
                if (index >= 0) {
                    val item = expenses?.optJSONObject(index) ?: JSONObject()
                    val category = item.optString("category", "Expense")
                    val date = item.optLong("date", System.currentTimeMillis())
                    views.setTextViewText(names[slot], "$category · " + SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(date)))
                    views.setTextViewText(amounts[slot], "-" + BudgetStore.money(item.optDouble("amount", 0.0)))
                } else {
                    views.setTextViewText(names[slot], "No expense yet")
                    views.setTextViewText(amounts[slot], "")
                }
            }

            val addIntent = Intent(context, AddExpenseActivity::class.java)
            val addPending = PendingIntent.getActivity(context, id, addIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.widget_add_expense, addPending)

            val openIntent = Intent(context, MainActivity::class.java)
            val openPending = PendingIntent.getActivity(context, id + 10000, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.widget_header, openPending)
            manager.updateAppWidget(id, views)
        }
    }
}
