package com.example.memorinak

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    // Рубашка для карт
    val cardShirt = R.drawable.card_back

    // 8 лицевых картинок для создания пар
    val frontImages = listOf(
        R.drawable.uno_1,
        R.drawable.uno_2,
        R.drawable.uno_3,
        R.drawable.uno_4,
        R.drawable.uno_5,
        R.drawable.uno_6,
        R.drawable.uno_7,
        R.drawable.uno_8
    )

    // Переменные игровой логики
    var firstCard: ImageView? = null
    var secondCard: ImageView? = null
    var isBusy: Boolean = false // блокировка кликов во время задержки
    var matchedPairsCount: Int = 0 // количество отгаданных пар

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initGame()
    }

    private fun initGame() {
        matchedPairsCount = 0
        firstCard = null
        secondCard = null
        isBusy = false

        // Главный контейнер (вертикальный)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
            setPadding(16, 16, 16, 16)
        }

        // Параметры для каждой строки
        val rowParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            0,
            1f
        )

        // Формируем 8 пар
        val deck = (frontImages + frontImages).shuffled()

        // Создаем 16 ImageView с рубашками
        val catViews = ArrayList<ImageView>()
        for (i in 0 until 16) {
            val cardParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.MATCH_PARENT,
                1f
            ).apply {
                setMargins(8, 8, 8, 8)
            }

            catViews.add(
                ImageView(this).apply {
                    setImageResource(cardShirt) // Изначально на поле рубашки
                    layoutParams = cardParams
                    adjustViewBounds = true
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    tag = deck[i] // По тегу сохраняем ID ресурса лицевой картинки
                    setOnClickListener(colorListener)
                }
            )
        }

        // Сетка 4х4
        val rows = Array(4) {
            LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = rowParams
            }
        }

        var count = 0
        for (view in catViews) {
            val row: Int = count / 4
            rows[row].addView(view)
            count++
        }
        for (row in rows) {
            layout.addView(row)
        }

        setContentView(layout)
    }

    // Обработчик нажатия на карту
    val colorListener = View.OnClickListener { view ->
        val clickedCard = view as ImageView

        // Игнорируем нажатие, если идет пауза проверки, или кликнули по уже открытой/исчезнувшей карте
        if (isBusy || clickedCard == firstCard || clickedCard.visibility != View.VISIBLE) {
            return@OnClickListener
        }

        // Открываем нажатую карту
        val frontImage = clickedCard.tag as Int
        clickedCard.setImageResource(frontImage)

        if (firstCard == null) {
            // Первая открытая карта из пары
            firstCard = clickedCard
        } else {
            // Вторая открытая карта из пары
            secondCard = clickedCard
            isBusy = true // Блокируем клики по остальным картам на время паузы

            lifecycleScope.launch(Dispatchers.Main) {
                // Задержка 1 секунда, чтобы игрок увидел обе открытые карты
                delay(1000)

                val card1 = firstCard
                val card2 = secondCard

                if (card1 != null && card2 != null) {
                    if (card1.tag == card2.tag) {
                        // Если две карты одинаковые — они исчезают
                        card1.visibility = View.INVISIBLE
                        card2.visibility = View.INVISIBLE
                        card1.isClickable = false
                        card2.isClickable = false
                        matchedPairsCount++

                        // Проверка на выигрыш (исчезли все 8 пар = 16 карт)
                        if (matchedPairsCount == 8) {
                            showWinDialog()
                        }
                    } else {
                        // Если разные — переворачиваются обратно рубашками
                        card1.setImageResource(cardShirt)
                        card2.setImageResource(cardShirt)
                    }
                }

                // Сбрасываем выбранные карты и снимаем блокировку
                firstCard = null
                secondCard = null
                isBusy = false
            }
        }
    }

    // Диалог победы
    private fun showWinDialog() {
        Toast.makeText(this, "Поздравляем! Вы победили!", Toast.LENGTH_SHORT).show()

        AlertDialog.Builder(this)
            .setTitle("Победа!")
            .setMessage("Все парные карты открыты! Хотите начать новую игру?")
            .setPositiveButton("Играть снова") { _, _ ->
                initGame()
            }
            .setNegativeButton("Выход") { _, _ ->
                finish()
            }
            .setCancelable(false)
            .show()
    }
}
