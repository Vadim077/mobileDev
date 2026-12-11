package com.example.recyclerviewk25

import android.graphics.Color
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.core.graphics.ColorUtils
import androidx.recyclerview.widget.RecyclerView

class ColorViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    val tv: TextView = itemView.findViewById(R.id.color)
    private var currentColor: Int = Color.BLACK

    init {
        itemView.setOnClickListener {
            val hexCode = itemView.context.getString(R.string.template, currentColor and 0xFFFFFF)
            Toast.makeText(itemView.context, "Цвет: $hexCode", Toast.LENGTH_SHORT).show()
        }
    }

    fun bindTo(color: Int) {
        currentColor = color
        tv.setBackgroundColor(color)
        // Автоматический подбор контрастного цвета текста (чёрный или белый)
        val luminance = ColorUtils.calculateLuminance(color)
        tv.setTextColor(if (luminance > 0.5) Color.BLACK else Color.WHITE)
        // Вывод кода цвета в 16-ричном виде
        tv.text = itemView.context.getString(R.string.template, color and 0xFFFFFF)
    }
}
