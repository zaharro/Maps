package com.example.maps

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.example.maps.databinding.FragmentCityDetailBinding
import com.squareup.picasso.Picasso
import kotlinx.coroutines.launch
import java.util.Locale

class CityDetailFragment : Fragment() {

    private var _binding: FragmentCityDetailBinding? = null
    private val binding get() = _binding!!

    private val args: CityDetailFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCityDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val city = args.city
        binding.cityNameTextView.text = city.name
        val source = "По данным WeatherAPI.com"
        binding.weatherSource.text = source
        fetchWeatherData(city)
    }

    private fun fetchWeatherData(city: City) {
        binding.loadingIndicator.visibility = View.VISIBLE // Показ индикатора загрузки
        lifecycleScope.launch {
            try {
                //API ключ из BuildConfig
                val apiKey = BuildConfig.WEATHER_API_KEY
                if (apiKey.isEmpty()) {
                    Toast.makeText(
                        requireContext(),
                        "WeatherAPI.com - отсутствует ключ API Key",
                        Toast.LENGTH_LONG
                    ).show()
                    binding.loadingIndicator.visibility = View.GONE
                    return@launch
                }

                // Для запроса по координатам: "lat,lon"
                val query = "${city.lat},${city.lon}"
                val response = RetrofitClient.weatherApiService.getCurrentWeather(
                    apiKey = apiKey,
                    query = query
                )

                if (response.isSuccessful && response.body() != null) {
                    val weatherResponse = response.body()
                    val current = weatherResponse?.current
                    val condition = current?.condition

                    if (current != null && condition != null) {
                        binding.temperatureTextView.text = "${current.tempC}°C"
                        binding.weatherDescriptionTextView.text = condition.text.replaceFirstChar {
                            if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
                        }

                        // Иконка от WeatherAPI.com приходит в виде URL, начинающегося с "//"
                        // Добавление префикса "https:" для загрузки Picasso
                        val iconUrl = "https:${condition.icon}"
                        Picasso.get().load(iconUrl).into(binding.weatherIconImageView)
                    } else {
                        Toast.makeText(
                            requireContext(),
                            "Нет информации о погоде",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Не удалось получить информацию о погоде: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Ошибка: ${e.message}", Toast.LENGTH_SHORT).show()

            } finally {
                binding.loadingIndicator.visibility = View.GONE // Скрываем индикатор загрузки
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}