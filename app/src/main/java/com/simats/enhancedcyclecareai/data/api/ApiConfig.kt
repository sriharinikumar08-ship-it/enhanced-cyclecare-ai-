package com.simats.enhancedcyclecareai.data.api

/**
 * Central API configuration.
 *
 * Secure remote connection via HTTPS port-forwarded tunnel (Microsoft Dev Tunnels):
 * Allows physical Android phones on cellular mobile data to securely communicate
 * directly with the local XAMPP Apache PHP backend without USB or shared Wi-Fi.
 */
object ApiConfig {

    /** Port-forwarded HTTPS Tunnel Host */
    const val TUNNEL_BASE = "https://vtm9cvlg-80.inc1.devtunnels.ms"

    /** Backend project directory under XAMPP htdocs. */
    const val BACKEND_FOLDER = "enhanced%20cyclecare%20ai_backend"

    /**
     * Base URL for the Enhanced CycleCare AI PHP backend hosted on XAMPP.
     * https://vtm9cvlg-80.inc1.devtunnels.ms/enhanced%20cyclecare%20ai_backend/
     */
    val BASE_URL: String = "$TUNNEL_BASE/$BACKEND_FOLDER/"

    /** Seconds to wait when establishing a connection. */
    const val CONNECT_TIMEOUT_SECONDS = 15L

    /** Seconds to wait for a server response. */
    const val READ_TIMEOUT_SECONDS = 30L

    /** Seconds to wait when sending a request payload. */
    const val WRITE_TIMEOUT_SECONDS = 30L

    /** Total call timeout including DNS, connect, request and response. */
    const val CALL_TIMEOUT_SECONDS = 45L
}
