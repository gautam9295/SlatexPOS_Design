package com.slatex.pos.data.local.preference

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.slatex.pos.MyApp
import com.slatex.pos.R
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class MyPrefs @Inject constructor() {

    /* private var masterKey = MasterKey.Builder(context, MasterKey.DEFAULT_MASTER_KEY_ALIAS)
         .setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()*/

//    val preferences: SharedPreferences =
//        MyApp.appContext.getSharedPreferences(
//            MyApp.appContext.getString(R.string.app_name),
//            Context.MODE_PRIVATE
//        )

    val preferences: SharedPreferences by lazy {
        MyApp.appContext.getSharedPreferences(
            MyApp.appContext.getString(R.string.app_name),
            Context.MODE_PRIVATE
        )
    }


    /*    val preferences: SharedPreferences = EncryptedSharedPreferences.create(
            context,
            Constants.PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )*/


    operator fun set(key: String?, value: Any?) {

        when (value) {
            is String -> {
                preferences.edit().putString(key, value).apply()
            }

            is Int -> {
                preferences.edit().putInt(key, value).apply()
            }

            is Float -> {
                preferences.edit().putFloat(key, value).apply()
            }

            is Long -> {
                preferences.edit().putLong(key, value).apply()
            }

            is Boolean -> {
                preferences.edit().putBoolean(key, value).apply()
            }

        }
    }

    fun setObject(key: String, obj: Any?) {
        set(key, Gson().toJson(obj).toString())
    }

    inline fun <reified T> getObject(key: String): T? {
        val json = get<String>(key, "")
        return Gson().fromJson(json, T::class.java)
    }

    inline operator fun <reified T> get(key: String, defaultValue: T?): T {
        return when (T::class) {
            String::class -> {
                preferences.getString(key, defaultValue as String) as T
            }

            Int::class -> {
                preferences.getInt(key, defaultValue as Int) as T
            }

            Float::class -> {
                preferences.getFloat(key, defaultValue as Float) as T
            }

            Boolean::class -> {
                preferences.getBoolean(key, defaultValue as Boolean) as T
            }

            Long::class -> {
                preferences.getLong(key, defaultValue as Long) as T
            }

            else -> {
                throw UnsupportedOperationException("Not yet implemented")
            }
        }
    }

    fun <T> putList(key: String, list: List<T>) {
        set(key, Gson().toJson(list))
    }

    fun <T> getList(key: String, clazz: Class<T>): List<T>? {
        val typeOfT = TypeToken.getParameterized(List::class.java, clazz).type
        return Gson().fromJson<List<T>>(get(key, ""), typeOfT)
    }

    fun clearAll() {
        preferences.edit().clear().apply()
    }

    fun clear(key: String) {
        preferences.edit().remove(key).apply()
    }

    fun clearEmp() {
        preferences?.edit()?.apply {
            remove(C_EMPLOYEE_ID)
            remove(C_EMPLOYEE_NAME)
            remove(C_EMPLOYEE_CODE)
            apply()
        }
    }

    fun clearOnSync() {
        val editor = preferences.edit()

        editor.remove(TEST_ORDER)
        editor.remove(CURRENCY_SYMBOL)
        editor.remove(BRANCH_NAME)
        editor.remove(BRANCH_LEGAL_NAME)
        editor.remove(RESTAURANT_NAME)
        editor.remove(RESTAURANT_ID)
        editor.remove(ALLOW_Cashdrawer_PaymentIds)
        editor.remove(TIME_ZONE)
        editor.remove(CURRENCY_CODE)
        editor.remove(CURRENCY_TEXT)
        editor.remove(gratuityTaxableType)
        editor.remove(otherChargesType)
        editor.remove(defaultPackagingCharges)
        editor.remove(defaultDeliveryCharges)
        editor.remove(roundOffAmount)
        editor.remove(isDisplayCourseApplicable)
        editor.remove(androidDisplayDate)
        editor.remove(BRANCH_CASH_DRAWER_ID)
        editor.remove(CASH_DRAWER_NAME)
        editor.remove(DEFAULT_ORDER_TYPE)

        editor.remove(REASON_LIST)
        editor.remove(SPLIT_OPTION)
        editor.remove(KOT_SETTING)
        editor.remove(INVOICE_SETTING)
        editor.remove(ALLOW_ORDER_TYPE)
        editor.remove(COURSE_LIST)
        editor.remove(BRANCH_SCHEDULE)
        editor.remove(EMP_LIST)
        editor.remove(item_size_list)
        editor.remove(roleAccess)

        editor.apply()
    }

    companion object {

        //region Terminal
        const val BRANCH_ID = "branch_id"
        const val USER_TOKEN = "token"
        const val TERMINAL_ID = "terminal_id"
        const val BRANCH_TERMINAL_ID = "branch_terminal_id"
        const val TEST_ORDER = "test_order"
        const val CURRENCY_SYMBOL = "currency_symbol"
        //endregion


        //region UserDetail
        const val T_USER_NAME = "login_user_name"
        const val T_USER_PASSWORD = "login_user_password"
        const val T_USER_REMEMBER_ME = "login_user_checked"
        //endregion

        //region Employee
        var C_EMPLOYEE_ID = "employee_id"
        var C_EMPLOYEE_NAME = "emp_name"
        var C_EMPLOYEE_CODE = "employee_code"
        //endregion

        //region UdpTcp
        const val LAST_EVENT_TIMESTAMP = "last_event_timestamp"
        //endregion

        const val T_USER_CHECK = "login_user_checked"
        const val BRANCH_NAME = "branch_name"
        const val BRANCH_LEGAL_NAME = "branch_legal_name"
        const val RESTAURANT_NAME = "restaurant_name"
        const val RESTAURANT_ID = "restaurant_id"
        const val CURRENCY_CODE = "currency_code"
        const val CURRENCY_TEXT = "currency_text"
        const val gratuityTaxableType = "gratuityTaxableType"
        const val otherChargesType = "otherChargesType"
        const val defaultPackagingCharges = "defaultPackagingCharges"
        const val defaultDeliveryCharges = "defaultDeliveryCharges"
        const val roundOffAmount = "RoundOffAmount"
        const val isDisplayCourseApplicable = "isDisplayCourseApplicable"
        const val androidDisplayDate = "AndroidDisplayDate"
        const val orderIdCounter = "orderIdCounter"
        const val orderPaymentID = "orderPaymentId"
        const val orderIdOfflineCounter = "orderIdCounter"
        const val REASON_LIST = "reason_list"
        const val COURSE_LIST = "course_list"
        const val SPLIT_OPTION = "split_option"
        const val KOT_SETTING = "kot_setting"
        const val INVOICE_SETTING = "invoice_setting"
        const val ALLOW_ORDER_TYPE = "allow_order_type"
        const val ASSIGN_USB_PRINTER = "assign_usb_printer"
        const val BRANCH_SCHEDULE = "branch_schedule"
        const val DEFAULT_PREPARATION_TIME = "default_preparation_time"
        const val CUSTOMER_INFO_VALIDATION = "customer_info_validation"
        const val EMP_LIST = "emp_list"
        const val ROLE_LIST = "role_list"
        const val item_size_list = "item_size_list"
        const val roleAccess = "role_access"
        const val demonitisation_currency = "demonitisationcurrency"
        const val ALLOW_Cashdrawer_PaymentIds = "allowCashdrawerPaymentIds"
        const val SESSION_ID = "Session_Id"
        const val TIME_ZONE = "time_zone"
        const val DEFAULT_ORDER_TYPE = "default_order_type"
        const val MODULE_LIST_ID = "module_list_id"
        const val BRANCH_CASH_DRAWER_ID = "branch_cashdrawer_id"
        const val CASH_DRAWER_NAME = "cashdrawer_name"
        const val LAST_TICKET_NO = "last_ticket_no"
        const val LAST_TICKET_TIMESTAMP = "last_ticket_timestamp"
        const val LAST_EVENT_SERVER_ID = "last_event_server_id"
        const val LAST_KOT_NO = "last_kot_number_id"
        const val ALLOWTOACCESSORDERTYPE = "allowToAccessOrderType"
        const val TIME_TO_CLOSE_CASH_DRAWER = "time_to_close_cash_drawer"
        const val TIME_TO_RESET_CLOCK_IN_OUT = "time_to_reset_clock_in_out"
        const val AUTO_ACCEPT_WEBSITE_ORDER = "is_auto_accept_order_applicable"
        const val GIFTCARD_ACCEPT_REFUND = "is_giftcard_refund_applicable"
        const val ONLINE_ORDER_PRINT_TERMINAL_ID = "online_order_print_terminal_id"
        const val ALLOW_ADVANCE_ORDER_DAYS = "allow_advance_order_days"
        const val IS_LOCAL_SERVER = "is_local_server"
        const val generate_ticket_no_type = "generate_ticket_no_type"
        const val FAVSIZE = "fav_size"
        const val IS_PAX_DEVICE_AVAILABLE = "is_pax_device_available"
        const val LAST_RESYNC_EVENTS_TIMESTAMP = "last_resync_events_timestamp"
        const val IS_ACTIVITY_TIMEOUT_ON = "is_activity_timeout_on"

    }
}