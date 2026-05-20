package edu.istu.achipiga.lb5.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import edu.istu.achipiga.lb5.R
import edu.istu.achipiga.lb5.domain.model.Airport
import edu.istu.achipiga.lb5.domain.model.FavoriteRoute
import edu.istu.achipiga.lb5.domain.model.Flight
import edu.istu.achipiga.lb5.domain.repository.FlightSearchRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    application: Application,
    private val repository: FlightSearchRepository,
) : AndroidViewModel(application) {

    private val _searchText = MutableStateFlow("")
    val searchText: StateFlow<String> = _searchText

    private val _committedLabel = MutableStateFlow<String?>(null)
    val committedLabel: StateFlow<String?> = _committedLabel

    private val _departureIata = MutableStateFlow<String?>(null)
    val departureIata: StateFlow<String?> = _departureIata

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val events: SharedFlow<String> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            try {
                val saved = repository.lastSavedDepartureIata().first()
                if (!saved.isNullOrBlank()) {
                    val ap = repository.getAirportByIata(saved)
                    if (ap != null) {
                        acceptAirport(ap, persist = false)
                    }
                }
            } catch (e: Exception) {
                _events.tryEmit(e.message ?: "Ошибка")
            }
        }
    }

    val suggestions: StateFlow<List<Airport>> = _searchText
        .debounce(220L)
        .flatMapLatest { text ->
            val committed = _committedLabel.value
            if (text.isBlank() || text == committed) {
                flowOf(emptyList())
            } else {
                repository.searchAirports(text)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val flights: StateFlow<List<Flight>> = _departureIata
        .flatMapLatest { code ->
            if (code.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                repository.observeFlightsFrom(code)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favorites: StateFlow<List<FavoriteRoute>> = repository.observeFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAirports: StateFlow<List<Airport>> = repository.observeAllAirports()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onLeaveFlights() {
        _committedLabel.value = null
        _departureIata.value = null
        _searchText.value = ""
        viewModelScope.launch {
            try {
                repository.saveLastDepartureIata(null)
            } catch (e: Exception) {
                _events.emit(e.message ?: "Ошибка")
            }
        }
    }

    fun onSearchTextChanged(raw: String) {
        val previous = _searchText.value
        _searchText.value = raw
        if (raw.isBlank()) {
            _committedLabel.value = null
            _departureIata.value = null
            if (previous.isNotBlank()) {
                viewModelScope.launch {
                    try {
                        repository.saveLastDepartureIata(null)
                    } catch (e: Exception) {
                        _events.emit(e.message ?: "Ошибка")
                    }
                }
            }
            return
        }
        val committed = _committedLabel.value
        if (committed != null && raw != committed) {
            _committedLabel.value = null
            _departureIata.value = null
        }
    }

    fun onSuggestionPicked(airport: Airport) {
        acceptAirport(airport, persist = true)
    }

    fun onFindClicked() {
        viewModelScope.launch {
            try {
                val raw = _searchText.value.trim()
                if (raw.isEmpty()) {
                    return@launch
                }
                val ap = repository.findAirportForSearchInput(_searchText.value)
                if (ap == null) {
                    _events.emit(getApplication<Application>().getString(R.string.event_not_found))
                } else {
                    acceptAirport(ap, persist = true)
                }
            } catch (e: Exception) {
                _events.emit(e.message ?: "Ошибка")
            }
        }
    }

    fun onToggleFavorite(flight: Flight) {
        viewModelScope.launch {
            try {
                repository.toggleFavorite(flight.departureIata, flight.arrivalIata)
            } catch (e: Exception) {
                _events.emit(e.message ?: "Ошибка")
            }
        }
    }

    fun onRemoveFavorite(route: FavoriteRoute) {
        viewModelScope.launch {
            try {
                repository.removeFavoriteById(route.id)
            } catch (e: Exception) {
                _events.emit(e.message ?: "Ошибка")
            }
        }
    }

    private fun acceptAirport(airport: Airport, persist: Boolean) {
        val label = "${airport.iataCode} — ${airport.name}"
        _committedLabel.value = label
        _searchText.value = label
        _departureIata.value = airport.iataCode
        if (persist) {
            viewModelScope.launch {
                try {
                    repository.saveLastDepartureIata(airport.iataCode)
                } catch (e: Exception) {
                    _events.emit(e.message ?: "Ошибка")
                }
            }
        }
    }
}

class MainViewModelFactory(
    private val application: Application,
    private val repository: FlightSearchRepository,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(application, repository) as T
        }
        throw IllegalArgumentException()
    }
}
