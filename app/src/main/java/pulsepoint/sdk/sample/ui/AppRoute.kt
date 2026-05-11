package pulsepoint.sdk.sample.ui
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable
/**
 * Type-safe Nav3 route definitions.
 * Each subtype is @Serializable (required by rememberNavBackStack for state restoration).
 */
sealed interface AppRoute : NavKey {
    /** Main scaffold screen (tabs: Home, Events, Logs, About). */
    @Serializable
    data object Main : AppRoute
    /** Article detail – the index is type-safely carried in the route. */
    @Serializable
    data class Detail(val index: Int) : AppRoute
}
