package com.teknohole.serakarsa.core.designsystem.utils

import com.teknohole.serakarsa.core.common.error.AuthError
import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.utils.UiText
import com.teknohole.serakarsa.core.designsystem.R

fun Error.asUiText(): UiText {
    return when (this) {
        AuthError.INVALID_CREDENTIAL -> UiText.StringResource(R.string.core_error_invalid_credential)
        AuthError.TOKEN_EXPIRED -> UiText.StringResource(R.string.core_error_token_expired)
        AuthError.USER_NOT_FOUND -> UiText.StringResource(R.string.core_error_user_not_found)

        is NetworkError.ApiMessage -> UiText.DynamicString(this.message)
        NetworkError.Forbidden -> UiText.StringResource(R.string.core_error_forbidden)
        NetworkError.RequestFailed -> UiText.StringResource(R.string.core_error_no_internet)
        NetworkError.ServerError -> UiText.StringResource(R.string.core_error_server)
        NetworkError.TooManyRequest -> UiText.StringResource(R.string.core_error_too_many_request)
        NetworkError.Unauthorized -> UiText.StringResource(R.string.core_error_unauthorized)
        NetworkError.UnknownError -> UiText.StringResource(R.string.core_error_unknown)

//        else -> UiText.StringResource(CoreR.string.core_error_unknown)
    }
}