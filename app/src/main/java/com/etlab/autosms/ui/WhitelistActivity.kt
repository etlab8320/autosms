package com.etlab.autosms.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.etlab.autosms.AutoSmsPreferences
import com.etlab.autosms.R
import com.etlab.autosms.databinding.ActivityWhitelistBinding
import com.google.android.material.button.MaterialButton

class WhitelistActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWhitelistBinding
    private lateinit var prefs: AutoSmsPreferences
    private lateinit var adapter: WhitelistAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWhitelistBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "제외 번호 관리"

        prefs = AutoSmsPreferences(this)
        setupRecyclerView()
        setupAddButton()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun setupRecyclerView() {
        adapter = WhitelistAdapter(
            numbers = prefs.getWhitelist().toMutableList().sorted().toMutableList(),
            onDelete = { number ->
                prefs.removeFromWhitelist(number)
                refreshList()
            }
        )
        binding.recyclerWhitelist.layoutManager = LinearLayoutManager(this)
        binding.recyclerWhitelist.adapter = adapter
        updateEmptyState()
    }

    private fun setupAddButton() {
        binding.fabAdd.setOnClickListener {
            val editText = EditText(this).apply {
                hint = "전화번호 입력 (예: 010-1234-5678)"
                inputType = android.text.InputType.TYPE_CLASS_PHONE
                setPadding(64, 32, 64, 32)
            }

            AlertDialog.Builder(this)
                .setTitle("제외 번호 추가")
                .setMessage("이 번호로 전화가 오면 자동 문자를 보내지 않습니다")
                .setView(editText)
                .setPositiveButton("추가") { _, _ ->
                    val number = editText.text.toString().trim()
                    if (number.isEmpty()) {
                        Toast.makeText(this, "번호를 입력해주세요", Toast.LENGTH_SHORT).show()
                        return@setPositiveButton
                    }
                    prefs.addToWhitelist(number)
                    refreshList()
                    Toast.makeText(this, "추가되었습니다", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("취소", null)
                .show()
        }
    }

    private fun refreshList() {
        adapter.updateList(prefs.getWhitelist().toMutableList().sorted().toMutableList())
        updateEmptyState()
    }

    private fun updateEmptyState() {
        binding.textEmpty.visibility = if (adapter.itemCount == 0) View.VISIBLE else View.GONE
    }

    // RecyclerView Adapter
    class WhitelistAdapter(
        private var numbers: MutableList<String>,
        private val onDelete: (String) -> Unit
    ) : RecyclerView.Adapter<WhitelistAdapter.ViewHolder>() {

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val textNumber: TextView = view.findViewById(R.id.text_number)
            val btnDelete: MaterialButton = view.findViewById(R.id.btn_delete)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_whitelist, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val number = numbers[position]
            holder.textNumber.text = number
            holder.btnDelete.setOnClickListener { onDelete(number) }
        }

        override fun getItemCount() = numbers.size

        fun updateList(newNumbers: MutableList<String>) {
            numbers = newNumbers
            notifyDataSetChanged()
        }
    }
}
