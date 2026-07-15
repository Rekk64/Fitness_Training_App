import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("UserSession", Context.MODE_PRIVATE)

    fun saveCurrentUser(userId: Int) {
        prefs.edit().putInt("CURRENT_USER_ID", userId).apply()
    }

    fun getCurrentUser(): Int = prefs.getInt("CURRENT_USER_ID", -1) // -1 = no user
}