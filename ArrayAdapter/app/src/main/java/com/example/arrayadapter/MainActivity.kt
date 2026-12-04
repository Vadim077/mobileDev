package com.example.arrayadapter

import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class PeopleAdapter(
    context: Context,
    people: List<String>
) : ArrayAdapter<String>(context, R.layout.item, people) {

    var selectedPosition: Int = ListView.INVALID_POSITION

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = super.getView(position, convertView, parent)
        val bgColor = if (position == selectedPosition) {
            ContextCompat.getColor(context, R.color.item_selected)
        } else {
            ContextCompat.getColor(context, R.color.item_default)
        }
        view.setBackgroundColor(bgColor)
        return view
    }
}

class MainActivity : AppCompatActivity() {

    private lateinit var firstNames: Array<String>
    private lateinit var lastNames: Array<String>
    private val people = mutableListOf<String>()
    private lateinit var adapter: PeopleAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        firstNames = resources.getStringArray(R.array.first_names)
        lastNames = resources.getStringArray(R.array.last_names)

        // Генерация начальной коллекции из случайных имён и фамилий
        repeat(15) {
            people.add(generateRandomPerson())
        }

        val lvPeople = findViewById<ListView>(R.id.people)
        val etName = findViewById<EditText>(R.id.etName)
        val btnAddPerson = findViewById<Button>(R.id.btnAddPerson)

        // Создание и назначение адаптера
        adapter = PeopleAdapter(this, people)
        lvPeople.adapter = adapter

        // Добавление нового человека по нажатию кнопки + notifyDataSetChanged()
        btnAddPerson.setOnClickListener {
            val customName = etName.text.toString().trim()
            val newPerson = if (customName.isNotEmpty()) {
                etName.text.clear()
                customName
            } else {
                generateRandomPerson()
            }
            people.add(newPerson)
            adapter.notifyDataSetChanged()
            lvPeople.smoothScrollToPosition(people.size - 1)
        }

        // Выделение элемента списка цветом по клику через AdapterView.OnItemClickListener
        lvPeople.onItemClickListener = AdapterView.OnItemClickListener { _, _, position, _ ->
            adapter.selectedPosition = position
            adapter.notifyDataSetChanged()
        }
    }

    private fun generateRandomPerson(): String {
        val first = firstNames.random()
        val last = lastNames.random()
        return "$first $last"
    }
}
