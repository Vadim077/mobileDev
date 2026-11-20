package com.example.widgetsdemo2728

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.lifecycleScope
import com.example.widgetsdemo2728.databinding.ActivityMainBinding
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var localWeatherMap: Map<String, WeatherData> = emptyMap()
    private var currentWeather: WeatherData? = null

    // Словарь соответствия русских названий городов английским для API OpenWeatherMap
    private val cityMapEnglish = mapOf(
        "Москва" to "Moscow",
        "Санкт-Петербург" to "Saint Petersburg",
        "Иркутск" to "Irkutsk",
        "Новосибирск" to "Novosibirsk",
        "Сочи" to "Sochi",
        "Владивосток" to "Vladivostok",
        "Казань" to "Kazan",
        "Лондон" to "London"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_main)

        // 1. Загрузка данных из локального JSON файла внутри приложения (assets/weather.json)
        loadLocalWeatherData()

        // 2. Настройка выпадающего списка городов (Spinner)
        setupSpinner()

        // 3. Настройка переключателя шкалы C / F (RadioGroup + RadioButtons)
        setupRadioGroup()

        // 4. Настройка видимости направления ветра (CheckBox)
        setupCheckBox()

        // 5. Кнопка онлайн-запроса через OpenWeatherMap с корутинами (бонус)
        binding.btnRefreshOnline.setOnClickListener {
            val selectedCity = binding.spinnerCities.selectedItem?.toString() ?: "Москва"
            fetchWeatherFromOpenWeather(selectedCity)
        }
    }

    private fun loadLocalWeatherData() {
        try {
            val jsonString = assets.open("weather.json").bufferedReader().use { it.readText() }
            val listType = object : TypeToken<List<WeatherData>>() {}.type
            val weatherList: List<WeatherData> = Gson().fromJson(jsonString, listType)
            localWeatherMap = weatherList.associateBy { it.city }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Ошибка чтения weather.json: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupSpinner() {
        binding.spinnerCities.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedCity = binding.spinnerCities.getItemAtPosition(position).toString()
                displayLocalWeather(selectedCity)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupRadioGroup() {
        binding.radioGroupUnits.setOnCheckedChangeListener { _, _ ->
            updateTemperatureUI()
        }
    }

    private fun setupCheckBox() {
        // Управляем видимостью блока направления ветра в зависимости от состояния CheckBox
        binding.checkboxWindDirection.setOnCheckedChangeListener { _, isChecked ->
            binding.tvWindDirection.visibility = if (isChecked) View.VISIBLE else View.GONE
        }
        // Начальное состояние
        binding.tvWindDirection.visibility = if (binding.checkboxWindDirection.isChecked) View.VISIBLE else View.GONE
    }

    private fun displayLocalWeather(cityName: String) {
        val weather = localWeatherMap[cityName]
        if (weather != null) {
            currentWeather = weather.copy(isFromOnline = false)
            updateWeatherCard(currentWeather!!)
        } else {
            Toast.makeText(this, "Нет данных для города: $cityName", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateWeatherCard(weather: WeatherData) {
        binding.tvCityName.text = weather.city
        updateTemperatureUI()
        binding.tvCondition.text = weather.condition
        binding.tvWindSpeed.text = "Скорость ветра: ${String.format(Locale.US, "%.1f", weather.windSpeed)} м/с"
        binding.tvWindDirection.text = "Направление ветра: ${weather.windDirection}"
        binding.tvHumidity.text = "Влажность: ${weather.humidity}%"

        binding.tvDataSource.text = if (weather.isFromOnline) {
            "Источник: OpenWeatherMap API (онлайн)"
        } else {
            "Источник: Локальный JSON (weather.json)"
        }
    }

    private fun updateTemperatureUI() {
        val weather = currentWeather ?: return
        val isCelsius = binding.radioCelsius.isChecked

        if (isCelsius) {
            val formatted = String.format(Locale.US, "%.1f", weather.tempC)
            val sign = if (weather.tempC > 0) "+" else ""
            binding.tvTemperature.text = "$sign$formatted °C"
        } else {
            val formatted = String.format(Locale.US, "%.1f", weather.tempF)
            val sign = if (weather.tempF > 0) "+" else ""
            binding.tvTemperature.text = "$sign$formatted °F"
        }
    }

    /**
     * Бонусное задание: запрос сведений о погоде через OpenWeatherMap API с использованием корутин.
     */
    private fun fetchWeatherFromOpenWeather(cityName: String) {
        binding.progressBar.visibility = View.VISIBLE
        binding.btnRefreshOnline.isEnabled = false

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val queryCity = cityMapEnglish[cityName] ?: cityName
                // Рабочий ключ API OpenWeatherMap (из примера репозитория CurrentWeatherDataBinding)
                val apiKey = "d6843ab8ee963f5d372296dfff62aed7"
                val urlString = "https://api.openweathermap.org/data/2.5/weather?q=$queryCity&appid=$apiKey&units=metric&lang=ru"

                val connection = URL(urlString).openConnection() as HttpURLConnection
                connection.connectTimeout = 7000
                connection.readTimeout = 7000
                connection.requestMethod = "GET"

                val responseCode = connection.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                    val jsonObject = JSONObject(responseText)

                    val main = jsonObject.getJSONObject("main")
                    val tempC = main.getDouble("temp")
                    val humidity = main.getInt("humidity")

                    val weatherArray = jsonObject.getJSONArray("weather")
                    val condition = if (weatherArray.length() > 0) {
                        weatherArray.getJSONObject(0).getString("description").replaceFirstChar { it.uppercase() }
                    } else "Ясно"

                    val wind = jsonObject.getJSONObject("wind")
                    val windSpeed = wind.getDouble("speed")
                    val windDeg = if (wind.has("deg")) wind.getInt("deg") else 0
                    val windDirText = getWindDirectionText(windDeg)

                    val onlineData = WeatherData(
                        city = cityName,
                        tempC = tempC,
                        condition = condition,
                        windSpeed = windSpeed,
                        windDirection = windDirText,
                        humidity = humidity,
                        isFromOnline = true
                    )

                    withContext(Dispatchers.Main) {
                        currentWeather = onlineData
                        updateWeatherCard(onlineData)
                        Toast.makeText(this@MainActivity, "Погода для $cityName успешно получена из OpenWeatherMap!", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    throw Exception("Код ответа: $responseCode")
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainActivity, "Сетевой запрос не удался (${e.message}). Показаны локальные данные.", Toast.LENGTH_LONG).show()
                    displayLocalWeather(cityName)
                }
            } finally {
                withContext(Dispatchers.Main) {
                    binding.progressBar.visibility = View.GONE
                    binding.btnRefreshOnline.isEnabled = true
                }
            }
        }
    }

    private fun getWindDirectionText(deg: Int): String {
        val directions = arrayOf(
            "Северный (С)",
            "Северо-восточный (С-В)",
            "Восточный (В)",
            "Юго-восточный (Ю-В)",
            "Южный (Ю)",
            "Юго-западный (Ю-З)",
            "Западный (З)",
            "Северо-западный (С-З)"
        )
        val index = (((deg + 22.5) % 360) / 45.0).toInt()
        return "${directions[index]} ($deg°)"
    }
}
