package com.mybudget.app

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast

class AddExpenseActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val state = BudgetStore.load(this)
        val categoriesJson = state.optJSONArray("categories")
        val categories = mutableListOf<String>()
        if (categoriesJson != null) for (i in 0 until categoriesJson.length()) categories.add(categoriesJson.optString(i))
        if (categories.isEmpty()) categories.add("General")

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 24, 28, 24)
            setBackgroundColor(0xFF242424.toInt())
        }
        val title = TextView(this).apply {
            text = "ADD EXPENSE"
            textSize = 20f
            setTextColor(0xFFFFFFFF.toInt())
        }
        val amount = EditText(this).apply {
            hint = "Amount (e.g. 250)"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
            setTextColor(0xFFFFFFFF.toInt())
            setHintTextColor(0xFFBBBBBB.toInt())
        }
        val spinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@AddExpenseActivity, android.R.layout.simple_spinner_dropdown_item, categories)
        }
        val note = EditText(this).apply {
            hint = "Note (optional)"
            setTextColor(0xFFFFFFFF.toInt())
            setHintTextColor(0xFFBBBBBB.toInt())
        }
        val save = Button(this).apply { text = "Save Expense" }
        val cancel = Button(this).apply { text = "Cancel" }
        root.addView(title)
        root.addView(amount, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        root.addView(spinner)
        root.addView(note, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        root.addView(save)
        root.addView(cancel)
        setContentView(root)
        save.setOnClickListener {
            val value = amount.text.toString().trim().replace(",", "").toDoubleOrNull()
            if (value == null || value <= 0) {
                amount.error = "Enter an amount greater than zero"
                return@setOnClickListener
            }
            val ok = BudgetStore.addExpense(this, value, spinner.selectedItem.toString(), note.text.toString())
            if (ok) {
                Toast.makeText(this, "Expense saved", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
        cancel.setOnClickListener { finish() }
    }
}
