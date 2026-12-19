package pl.mechanik.app

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Public VIN lookup using NHTSA vPIC. Coverage is strongest for vehicles
 * intended for the US market. Returned values are descriptive hints, not
 * a substitute for manufacturer build data or physical VIN verification.
 */
internal object VinDecoder {
    fun decode(vin: String): String {
        if (vin.length != 17 || vin.any { !it.isLetterOrDigit() || it in "IOQ" }) {
            return "Nie udało się zdekodować VIN: wymagane jest 17 znaków. Litery I, O i Q są niedozwolone."
        }
        var connection: HttpURLConnection? = null
        return try {
            val encoded = java.net.URLEncoder.encode(vin, "UTF-8")
            connection = (URL("https://vpic.nhtsa.dot.gov/api/vehicles/DecodeVinValuesExtended/$encoded?format=json")
                .openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10000
                readTimeout = 15000
            }
            if (connection.responseCode !in 200..299) {
                return "Nie udało się połączyć z dekoderem VIN (HTTP ${connection.responseCode})."
            }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val results = JSONObject(body).optJSONArray("Results")
                ?: return "Nie udało się odczytać odpowiedzi dekodera VIN."
            if (results.length() == 0) return "Nie udało się znaleźć danych dla podanego VIN."
            val item = results.getJSONObject(0)
            val fields = listOf(
                "Marka" to "Make",
                "Model" to "Model",
                "Rok modelowy" to "ModelYear",
                "Nadwozie" to "BodyClass",
                "Silnik" to "EngineModel",
                "Pojemność" to "DisplacementL",
                "Paliwo" to "FuelTypePrimary",
                "Producent" to "Manufacturer"
            )
            val lines = fields.mapNotNull { (label, key) ->
                item.optString(key).takeIf { it.isNotBlank() && it.lowercase() != "null" && it != "0" }
                    ?.let { "$label: $it" }
            }
            if (lines.isEmpty()) "Nie udało się uzyskać użytecznych danych. Sprawdź VIN i dokumentację producenta."
            else "Wynik dekodera NHTSA (informacyjny):\n" + lines.joinToString("\n")
        } catch (error: Exception) {
            "Nie udało się połączyć z dekoderem VIN: ${error.message ?: "błąd sieci"}."
        } finally {
            connection?.disconnect()
        }
    }
}
