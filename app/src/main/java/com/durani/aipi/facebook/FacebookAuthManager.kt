package com.durani.aipi.facebook

import android.app.Activity
import com.facebook.AccessToken
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Wraps Facebook's OFFICIAL Login SDK. This is the ONLY supported path to obtain
 * user/page access tokens in this app — there is no scraping, no unofficial endpoint
 * usage, and no attempt to bypass Facebook's login flow or rate limits.
 *
 * Requested permissions are limited to what Meta's Platform Policy allows for
 * Page management use cases:
 *   - pages_show_list
 *   - pages_read_engagement
 *   - pages_manage_posts
 *   - pages_manage_metadata (for insights/analytics)
 *   - public_profile
 *
 * NOTE: There is intentionally no permission requested that would allow posting to a
 * user's personal profile/timeline. Meta does not offer a general-purpose API for
 * automated personal-profile posting, so that capability is omitted from this app
 * entirely rather than worked around.
 */
@Singleton
class FacebookAuthManager @Inject constructor() {

    private val loginManager = LoginManager.getInstance()

    private val requestedPermissions = listOf(
        "public_profile",
        "pages_show_list",
        "pages_read_engagement",
        "pages_manage_posts",
        "pages_manage_metadata"
    )

    fun login(activity: Activity, callbackManager: CallbackManager): Flow<Result<AccessToken>> =
        callbackFlow {
            loginManager.registerCallback(callbackManager, object : FacebookCallback<LoginResult> {
                override fun onSuccess(result: LoginResult) {
                    trySend(Result.success(result.accessToken))
                }

                override fun onCancel() {
                    trySend(Result.failure(Exception("Login cancelled by user")))
                }

                override fun onError(error: FacebookException) {
                    trySend(Result.failure(error))
                }
            })

            loginManager.logInWithReadPermissions(activity, requestedPermissions)

            awaitClose { loginManager.unregisterCallback(callbackManager) }
        }

    fun currentAccessToken(): AccessToken? = AccessToken.getCurrentAccessToken()

    fun logout() {
        loginManager.logOut()
    }
}
