package com.seporsi.app.navigation

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val DASHBOARD = "dashboard"
    const val ORDERS = "orders"
    const val ORDER_NEW = "orders/new"
    const val ORDER_EDIT = "orders/{id}/edit"
    const val ORDER_DETAIL = "orders/{id}"
    const val MENU = "menu"
    const val MENU_NEW = "menu/new"
    const val MENU_EDIT = "menu/{id}/edit"
    const val REPORT = "report"
    const val MORE = "more"
    const val USERS = "users"

    fun orderEdit(id: Long): String = "orders/$id/edit"
    fun orderDetail(id: Long): String = "orders/$id"
    fun menuEdit(id: Long): String = "menu/$id/edit"
}
