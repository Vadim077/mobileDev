package com.example.recyclerviewk25

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var colorAdapter: ColorAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val rv = findViewById<RecyclerView>(R.id.rview)
        val btnXmlPalette = findViewById<Button>(R.id.btnXmlPalette)
        val btnHsvPalette = findViewById<Button>(R.id.btnHsvPalette)

        // Adapter + ViewHolder
        colorAdapter = ColorAdapter(LayoutInflater.from(this))
        rv.adapter = colorAdapter

        // LayoutManager
        val layoutManager = LinearLayoutManager(this)
        rv.layoutManager = layoutManager

        // ItemDecorator (разделители между элементами)
        rv.addItemDecoration(DividerItemDecoration(this, layoutManager.orientation))

        // ItemAnimator (анимация при обновлении списка)
        rv.itemAnimator = DefaultItemAnimator()

        // Загружаем палитру из colors.xml при запуске
        colorAdapter.submitList(loadPaletteFromXml())

        btnXmlPalette.setOnClickListener {
            colorAdapter.submitList(loadPaletteFromXml())
        }

        btnHsvPalette.setOnClickListener {
            colorAdapter.submitList(generateHsvPalette())
        }
    }

    private fun loadPaletteFromXml(): List<Int> {
        val typedArray = resources.obtainTypedArray(R.array.palette_colors)
        val colors = List(typedArray.length()) { index ->
            typedArray.getColor(index, Color.GRAY)
        }
        typedArray.recycle()
        return colors
    }

    private fun generateHsvPalette(count: Int = 16): List<Int> {
        val baseHue = Random.nextFloat() * 360f
        return List(count) { index ->
            val hue = (baseHue + index * (360f / count)) % 360f
            val saturation = 0.75f
            val value = 0.85f
            Color.HSVToColor(floatArrayOf(hue, saturation, value))
        }
    }
}
