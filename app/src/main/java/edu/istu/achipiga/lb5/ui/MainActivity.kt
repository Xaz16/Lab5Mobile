package edu.istu.achipiga.lb5.ui

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import edu.istu.achipiga.lb5.FlightApp
import edu.istu.achipiga.lb5.R
import edu.istu.achipiga.lb5.domain.model.Airport
import edu.istu.achipiga.lb5.domain.model.FavoriteRoute
import edu.istu.achipiga.lb5.domain.model.Flight
import edu.istu.achipiga.lb5.databinding.ActivityMainBinding
import edu.istu.achipiga.lb5.ui.adapter.AirportSuggestAdapter
import edu.istu.achipiga.lb5.ui.adapter.FavoriteAdapter
import edu.istu.achipiga.lb5.ui.adapter.FlightAdapter
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val viewModel: MainViewModel by viewModels {
        MainViewModelFactory(application, (application as FlightApp).repository)
    }

    private val suggestAdapter = AirportSuggestAdapter { airport ->
        hideKeyboard()
        viewModel.onSuggestionPicked(airport)
    }

    private val flightAdapter = FlightAdapter { flight ->
        viewModel.onToggleFavorite(flight)
    }

    private val favoriteAdapter = FavoriteAdapter { route ->
        viewModel.onRemoveFavorite(route)
    }

    private val airportBrowseAdapter = AirportSuggestAdapter { airport ->
        hideKeyboard()
        viewModel.onSuggestionPicked(airport)
    }

    private var showingFlights = false

    private val backFromFlights = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
            viewModel.onLeaveFlights()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, true)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        onBackPressedDispatcher.addCallback(this, backFromFlights)

        binding.recyclerAllAirports.adapter = airportBrowseAdapter
        binding.recyclerFavorites.adapter = favoriteAdapter

        binding.recyclerSuggestions.adapter = suggestAdapter
        binding.buttonFind.setOnClickListener {
            hideKeyboard()
            viewModel.onFindClicked()
        }

        binding.inputSearch.setOnEditorActionListener { _, actionId, event ->
            val isSearch = actionId == EditorInfo.IME_ACTION_SEARCH
            val isEnter = event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN
            if (isSearch || isEnter) {
                hideKeyboard()
                viewModel.onFindClicked()
                true
            } else {
                false
            }
        }

        binding.inputSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit

            override fun afterTextChanged(s: Editable?) {
                viewModel.onSearchTextChanged(s?.toString().orEmpty())
            }
        })

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.searchText.collect { text ->
                        val current = binding.inputSearch.text?.toString().orEmpty()
                        if (current != text) {
                            binding.inputSearch.setText(text)
                            try {
                                binding.inputSearch.setSelection(text.length)
                            } catch (_: Throwable) {
                            }
                        }
                    }
                }
                launch {
                    viewModel.suggestions.collect { list ->
                        suggestAdapter.submitList(list)
                        binding.recyclerSuggestions.isVisible = list.isNotEmpty()
                    }
                }
                launch {
                    combine(
                        viewModel.searchText,
                        viewModel.departureIata,
                        viewModel.flights,
                        viewModel.favorites,
                    ) { text, dep, flights, favs ->
                        Quad(text, dep, flights, favs)
                    }.combine(viewModel.allAirports) { q, all ->
                        MainUiModel(
                            text = q.text,
                            departure = q.departure,
                            flights = q.flights,
                            favorites = q.favorites,
                            allAirports = all,
                        )
                    }.collect { model ->
                        val emptySearch = model.text.isBlank()
                        val flightsMode = model.text.isNotBlank() && model.departure != null

                        if (showingFlights != flightsMode) {
                            showingFlights = flightsMode
                        }
                        supportActionBar?.setDisplayHomeAsUpEnabled(flightsMode)
                        backFromFlights.isEnabled = flightsMode

                        if (emptySearch) {
                            binding.panelSplit.isVisible = true
                            binding.panelSingle.isVisible = false

                            airportBrowseAdapter.submitList(model.allAirports)
                            favoriteAdapter.submitList(model.favorites)

                            val emptyAll = model.allAirports.isEmpty()
                            binding.textEmptyAll.text = getString(R.string.empty_default)
                            binding.textEmptyAll.isVisible = emptyAll
                            binding.recyclerAllAirports.isVisible = !emptyAll

                            val emptyFav = model.favorites.isEmpty()
                            binding.textEmptyFavoritesPanel.text = getString(R.string.empty_favorites)
                            binding.textEmptyFavoritesPanel.isVisible = emptyFav
                            binding.recyclerFavorites.isVisible = !emptyFav
                        } else {
                            binding.panelSplit.isVisible = false
                            binding.panelSingle.isVisible = true

                            binding.textMainTitle.text = when {
                                flightsMode -> getString(R.string.flights_title)
                                else -> getString(R.string.pick_airport_title)
                            }

                            if (flightsMode) {
                                if (binding.recyclerMain.adapter !== flightAdapter) {
                                    binding.recyclerMain.adapter = flightAdapter
                                }
                                flightAdapter.submitList(model.flights)
                                val empty = model.flights.isEmpty()
                                binding.textEmpty.text = getString(R.string.empty_flights)
                                binding.textEmpty.isVisible = empty
                                binding.recyclerMain.isVisible = !empty
                            } else {
                                if (binding.recyclerMain.adapter !== flightAdapter) {
                                    binding.recyclerMain.adapter = flightAdapter
                                }
                                flightAdapter.submitList(emptyList())
                                binding.textEmpty.text = getString(R.string.empty_default)
                                binding.textEmpty.isVisible = true
                                binding.recyclerMain.isVisible = false
                            }
                        }
                    }
                }
                launch {
                    viewModel.events.collect { msg ->
                        Snackbar.make(binding.root, msg, Snackbar.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        if (showingFlights) {
            viewModel.onLeaveFlights()
            return true
        }
        return super.onSupportNavigateUp()
    }

    private fun hideKeyboard() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.inputSearch.windowToken, 0)
    }

    private data class Quad(
        val text: String,
        val departure: String?,
        val flights: List<Flight>,
        val favorites: List<FavoriteRoute>,
    )

    private data class MainUiModel(
        val text: String,
        val departure: String?,
        val flights: List<Flight>,
        val favorites: List<FavoriteRoute>,
        val allAirports: List<Airport>,
    )
}
