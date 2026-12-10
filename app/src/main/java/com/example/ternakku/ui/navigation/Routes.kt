// [NAVIGATION-ROUTES] Central string route constants and argument/result keys for Jetpack Compose Navigation.
// KEYWORDS: navigation, routes, arguments, savedstatehandle
package com.example.ternakku.ui.navigation

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HEWAN_LIST = "hewan_list"
    const val HEWAN_DETAIL = "hewan_detail/{hewanId}"
    const val HEWAN_CREATE = "hewan_create"
    const val HEWAN_EDIT = "hewan_edit/{hewanId}"

    const val ARG_HEWAN_ID = "hewanId"
    const val RESULT_REFRESH = "result_refresh"
    const val RESULT_MESSAGE = "result_message"

    fun hewanDetail(hewanId: Int): String = "hewan_detail/$hewanId"
    fun hewanEdit(hewanId: Int): String = "hewan_edit/$hewanId"
}
