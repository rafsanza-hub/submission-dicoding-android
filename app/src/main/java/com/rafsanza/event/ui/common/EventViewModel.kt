package com.rafsanza.event.ui.common

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.rafsanza.event.data.model.Event
import com.rafsanza.event.data.model.EventResponse
import com.rafsanza.event.data.remote.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EventViewModel : ViewModel() {

    // Upcoming
    private val _upcomingEvents = MutableLiveData<List<Event>>()
    val upcomingEvents: LiveData<List<Event>> get() = _upcomingEvents

    // Finished
    private val _finishedEvents = MutableLiveData<List<Event>>()
    val finishedEvents: LiveData<List<Event>> get() = _finishedEvents

    private val _searchResults = MutableLiveData<List<Event>>()
    val searchResults: LiveData<List<Event>> get() = _searchResults

    // Loading
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    // Error message
    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> get() = _errorMessage

    private val apiService = ApiClient.getApiService()

    fun getUpcomingEvents(forceRefresh: Boolean = false) {
        if (!forceRefresh && !_upcomingEvents.value.isNullOrEmpty()) return

        _isLoading.value = true
        _errorMessage.value = null

        apiService.getEvent(1).enqueue(object : Callback<EventResponse> {
            override fun onResponse(call: Call<EventResponse>, response: Response<EventResponse>) {
                _isLoading.value = false
                if (response.isSuccessful) {
                    _upcomingEvents.value = response.body()?.listEvents ?: emptyList()
                } else {
                    _errorMessage.value = "Gagal memuat event aktif"
                }
            }

            override fun onFailure(call: Call<EventResponse>, t: Throwable) {
                _isLoading.value = false
                _errorMessage.value = "Tidak ada koneksi internet"
            }
        })
    }

    fun getFinishedEvents(forceRefresh: Boolean = false) {
        if (!forceRefresh && !_finishedEvents.value.isNullOrEmpty()) return

        _isLoading.value = true
        _errorMessage.value = null

        apiService.getEvent(0).enqueue(object : Callback<EventResponse> {
            override fun onResponse(call: Call<EventResponse>, response: Response<EventResponse>) {
                _isLoading.value = false
                if (response.isSuccessful) {
                    _finishedEvents.value = response.body()?.listEvents ?: emptyList()
                } else {
                    _errorMessage.value = "Gagal memuat event selesai"
                }
            }

            override fun onFailure(call: Call<EventResponse>, t: Throwable) {
                _isLoading.value = false
                _errorMessage.value = "Tidak ada koneksi internet"
            }
        })
    }

    fun searchEvents(query: String) {
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            return
        }

        _isLoading.value = true
        _errorMessage.value = null

        apiService.searchEvents(q = query).enqueue(object : Callback<EventResponse> {
            override fun onResponse(call: Call<EventResponse>, response: Response<EventResponse>) {
                _isLoading.value = false
                if (response.isSuccessful) {
                    _searchResults.value = response.body()?.listEvents ?: emptyList()
                } else {
                    _errorMessage.value = "Gagal mencari event"
                }
            }

            override fun onFailure(call: Call<EventResponse>, t: Throwable) {
                _isLoading.value = false
                _errorMessage.value = "Tidak ada koneksi internet"
            }
        })
    }

    fun clearSearch() {
        _searchResults.value = emptyList()
    }

    fun refreshUpcoming() {
        _upcomingEvents.value = emptyList()
        getUpcomingEvents()
    }

    fun refreshFinished() {
        _finishedEvents.value = emptyList()
        getFinishedEvents()
    }
}