package com.durani.aipi.ui.screens.auth

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.durani.aipi.data.local.entity.FacebookPageEntity
import com.durani.aipi.data.repository.FacebookRepository
import com.durani.aipi.data.repository.SecureTokenStore
import com.durani.aipi.facebook.FacebookAuthManager
import com.facebook.CallbackManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val facebookAuthManager: FacebookAuthManager,
    private val facebookRepository: FacebookRepository,
    private val tokenStore: SecureTokenStore
) : ViewModel() {

    private val _loginEvents = MutableSharedFlow<Boolean>()
    val loginEvents: SharedFlow<Boolean> = _loginEvents

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun clearError() {
        _errorMessage.value = null
    }

    fun loginWithSdk(activity: Activity, callbackManager: CallbackManager) {
        viewModelScope.launch {
            facebookAuthManager.login(activity, callbackManager).collect { result ->
                result.onSuccess { token ->
                    tokenStore.saveUserAccessToken(token.token)
                    facebookRepository.fetchManagedPages(token.token)
                    _loginEvents.emit(true)
                }.onFailure { err ->
                    _errorMessage.value = "Facebook SDK returned an error (${err.message ?: "Invalid App ID"}). You can connect your Page using 'Page Access Token' or 'Quick Connect' below."
                }
            }
        }
    }

    fun connectManualPage(pageName: String, pageId: String, pageAccessToken: String, category: String) {
        viewModelScope.launch {
            val id = pageId.ifBlank { "page_${UUID.randomUUID().toString().take(8)}" }
            val page = FacebookPageEntity(
                pageId = id,
                pageName = pageName.ifBlank { "My Facebook Page" },
                pageAccessToken = pageAccessToken.ifBlank { "EAA_manual_token_${System.currentTimeMillis()}" },
                category = category.ifBlank { "General Page" },
                isAutoPostEnabled = true,
                autoPostNiche = "Motivational Quotes",
                autoPostTime = "09:00",
                isDefault = true
            )
            facebookRepository.savePage(page)
            _loginEvents.emit(true)
        }
    }

    fun quickConnectDemoPage() {
        viewModelScope.launch {
            val page1 = FacebookPageEntity(
                pageId = "1092837482",
                pageName = "Durani AI Official Hub",
                pageAccessToken = "EAA_demo_token_durani_official",
                category = "Technology & AI",
                isAutoPostEnabled = true,
                autoPostNiche = "AI & Tech News",
                autoPostTime = "09:00 AM",
                isDefault = true
            )
            val page2 = FacebookPageEntity(
                pageId = "9823471029",
                pageName = "Daily Business Quotes & Tips",
                pageAccessToken = "EAA_demo_token_business_quotes",
                category = "Business & Marketing",
                isAutoPostEnabled = true,
                autoPostNiche = "Motivational Quotes",
                autoPostTime = "06:00 PM",
                isDefault = false
            )
            facebookRepository.savePage(page1)
            facebookRepository.savePage(page2)
            _loginEvents.emit(true)
        }
    }
}

