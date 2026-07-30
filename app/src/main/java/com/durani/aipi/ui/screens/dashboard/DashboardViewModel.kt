package com.durani.aipi.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.durani.aipi.data.local.entity.FacebookPageEntity
import com.durani.aipi.data.repository.FacebookRepository
import com.durani.aipi.domain.model.FacebookPageConnection
import com.durani.aipi.domain.model.PageInsights
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val facebookRepository: FacebookRepository
) : ViewModel() {

    val pagesList: Flow<List<FacebookPageEntity>> = facebookRepository.observeAllPages()

    val managedPages: Flow<List<FacebookPageConnection>> = pagesList.map { list ->
        list.map { entity ->
            FacebookPageConnection(
                pageId = entity.pageId,
                pageName = entity.pageName,
                pageAccessToken = entity.pageAccessToken,
                profilePictureUrl = entity.avatarUrl,
                canPublish = true
            )
        }
    }

    private val _selectedPageInsights = MutableStateFlow<PageInsights?>(null)
    val selectedPageInsights: StateFlow<PageInsights?> = _selectedPageInsights

    fun loadInsights(pageId: String) {
        viewModelScope.launch {
            facebookRepository.fetchInsights(pageId).onSuccess { insights ->
                _selectedPageInsights.value = insights
            }
        }
    }

    fun removePage(pageId: String) {
        viewModelScope.launch {
            facebookRepository.removePage(pageId)
        }
    }

    fun publishInstantPost(pageId: String, message: String) {
        viewModelScope.launch {
            facebookRepository.publishText(pageId, message)
        }
    }
}

