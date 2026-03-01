package com.example.consecutivepractices.ui.films

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.consecutivepractices.data.api.NetworkModule
import com.example.consecutivepractices.data.repository.FilmRepositoryImpl
import com.example.consecutivepractices.domain.model.Film
import com.example.consecutivepractices.domain.model.FilmShort
import com.example.consecutivepractices.domain.usecase.GetFilmByIdUseCase
import com.example.consecutivepractices.domain.usecase.SearchFilmsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class FilmsUiState {
    object Loading : FilmsUiState()
    data class Success(val films: List<FilmShort>) : FilmsUiState()
    data class Error(val message: String) : FilmsUiState()
}

sealed class FilmDetailUiState {
    object Loading : FilmDetailUiState()
    data class Success(val film: Film) : FilmDetailUiState()
    data class Error(val message: String) : FilmDetailUiState()
}

class FilmsViewModel : ViewModel() {

    private val repository = FilmRepositoryImpl(NetworkModule.api)
    private val searchFilmsUseCase = SearchFilmsUseCase(repository)
    private val getFilmByIdUseCase = GetFilmByIdUseCase(repository)

    private val _filmsState = MutableStateFlow<FilmsUiState>(FilmsUiState.Loading)
    val filmsState: StateFlow<FilmsUiState> = _filmsState

    private val _filmDetailState = MutableStateFlow<FilmDetailUiState>(FilmDetailUiState.Loading)
    val filmDetailState: StateFlow<FilmDetailUiState> = _filmDetailState

    private val _searchQuery = MutableStateFlow("Batman")
    val searchQuery: StateFlow<String> = _searchQuery

    init {
        searchFilms("Batman")
    }

    fun searchFilms(query: String) {
        _searchQuery.value = query
        _filmsState.value = FilmsUiState.Loading
        viewModelScope.launch {
            try {
                val films = searchFilmsUseCase(query)
                _filmsState.value = FilmsUiState.Success(films)
            } catch (e: Exception) {
                _filmsState.value = FilmsUiState.Error(e.message ?: "Неизвестная ошибка")
            }
        }
    }

    fun loadFilmDetail(imdbId: String) {
        _filmDetailState.value = FilmDetailUiState.Loading
        viewModelScope.launch {
            try {
                val film = getFilmByIdUseCase(imdbId)
                _filmDetailState.value = FilmDetailUiState.Success(film)
            } catch (e: Exception) {
                _filmDetailState.value = FilmDetailUiState.Error(e.message ?: "Неизвестная ошибка")
            }
        }
    }
}