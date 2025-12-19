package com.example.maps

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.maps.databinding.FragmentCityListBinding
import kotlinx.coroutines.launch
import android.location.Geocoder
import android.util.Log
import java.util.Locale


class CityListFragment : Fragment() {

    private var _binding: FragmentCityListBinding? = null
    private val binding get() = _binding!!

    private lateinit var cityAdapter: CityAdapter
    private lateinit var locationHelper: LocationHelper

    private val defaultCities = listOf(
        City("Санкт-Петербург", 59.939125, 30.3158225),
        City("Сапёрное", 60.7142925, 29.9576784),
        City("Кировск", 67.6150979, 33.6637196),
        City("Москва", 55.7538789, 37.6203735),
        City("Саратов", 51.530376, 45.9530257),
        City("Махачкала", 42.9848572, 47.5046303),
        City("Сочи", 43.5855829, 39.7231419),
        City("Якутск", 62.0280273, 129.7325717),
        City("Норильск", 69.3490828, 88.2009965)
    )
//https://gist.githubusercontent.com/dnovik/694d106be3ff20eb0c73a0511c83b7f3/raw/056b7ece3b762723c02d3809ef77e2ae92a2bcd0/cities.csv

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCityListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        locationHelper = LocationHelper(requireContext())
        setupRecyclerView()
        loadCities()
    }

    private fun setupRecyclerView() {
        cityAdapter = CityAdapter { city ->
            // Обработка клика по городу - переход в CityDetailFragment
            val action = CityDetailFragmentDirections.actionGlobalCityDetailFragment(city)

            findNavController().navigate(action)
        }
        binding.recyclerViewCities.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = cityAdapter
        }
    }

    private fun loadCities() {
        lifecycleScope.launch {
            val citiesToDisplay = mutableListOf<City>()

            // Попытка получить текущее местоположение
            if (locationHelper.checkLocationPermission()) {
                val location = locationHelper.getLastLocation()
                if (location != null) {
                    val geocoder = Geocoder(requireContext(), Locale.getDefault())
                    try {

                        @Suppress("DEPRECATION")
                        val addresses =
                            geocoder.getFromLocation(location.latitude, location.longitude, 1)
                        if (!addresses.isNullOrEmpty()) {
                            val cityName = addresses[0].locality ?: addresses[0].adminArea
                            ?: "Текущее местоположение"
                            citiesToDisplay.add(
                                0,
                                City(cityName, location.latitude, location.longitude)
                            )
                        } else {
                            citiesToDisplay.add(
                                0,
                                City(
                                    "Текущее местоположение (неизвестный город)",
                                    location.latitude,
                                    location.longitude
                                )
                            )
                        }
                    } catch (e: Exception) {
                        Log.e("CityListFragment", "Ошибка геолокации: ${e.message}")
                        citiesToDisplay.add(
                            0,
                            City(
                                "Current Location (Geocoder Failed)",
                                location.latitude,
                                location.longitude
                            )
                        )
                    }
                } else {
                    Log.d("CityListFragment", "Нет данных о местоположении")
                    citiesToDisplay.add(
                        0,
                        City(
                            "Город по умолчанию (нет данных о местоположении)",
                            59.939125,
                            30.3158225
                        )
                    ) // Дефолтный город, если нет местоположения
                }
            } else {
                Log.d("CityListFragment", "Доступ к данным о местоположении не предоставлен")
                citiesToDisplay.add(
                    0,
                    City(
                        "Город по умолчанию (нет доступа к данным о местоположении)",
                        59.939125,
                        30.3158225
                    )
                ) // Дефолтный город, если нет разрешения
            }

            // Добавление остальных города по списку, избегая дублирования если "Current Location" совпадает с одним из городов в списке
            val uniqueDefaultCities = defaultCities.filter { dc ->
                citiesToDisplay.none { it.name == dc.name }
            }
            citiesToDisplay.addAll(uniqueDefaultCities)

            cityAdapter.submitList(citiesToDisplay)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}