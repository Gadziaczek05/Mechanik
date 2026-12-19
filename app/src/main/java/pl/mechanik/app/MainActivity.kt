package pl.mechanik.app

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import org.json.JSONArray
import org.json.JSONObject

private val Background = Color(0xFF080D16)
private val Surface = Color(0xFF111B2B)
private val Blue = Color(0xFF2388FF)
private val Muted = Color(0xFF91A2B8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MechanikApp() }
    }
}

@Composable
fun MechanikApp() {
    val context = LocalContext.current
    var vehicles by remember { mutableStateOf(loadVehicles(context)) }
    var make by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var engine by remember { mutableStateOf("") }
    var vin by remember { mutableStateOf("") }
    var vinLookupStatus by remember { mutableStateOf("") }
    var vinLookupBusy by remember { mutableStateOf(false) }
    var registration by remember { mutableStateOf("") }
    var fuel by remember { mutableStateOf("") }
    var dtcQuery by remember { mutableStateOf("") }
    var serviceRecords by remember { mutableStateOf(loadServiceRecords(context)) }
    var serviceVehicleKey by remember { mutableStateOf("") }
    var serviceDate by remember { mutableStateOf("") }
    var serviceMileage by remember { mutableStateOf("") }
    var serviceTitle by remember { mutableStateOf("") }
    var servicePartsCost by remember { mutableStateOf("") }
    var serviceLaborCost by remember { mutableStateOf("") }
    var serviceNotes by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf("Start") }
    var role by remember { mutableStateOf("Kierowca") }
    var selectedDocumentation by remember { mutableStateOf("Schematy elektryczne") }
    val tabs = listOf("Start", "Diagnostyka", "Schematy", "Serwis", "Pojazdy", "Konto")

    MaterialTheme(colorScheme = darkColorScheme(primary = Blue, background = Background, surface = Surface)) {
        Scaffold(
            containerColor = Background,
            bottomBar = {
                NavigationBar(containerColor = Surface, contentColor = Color.White) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            icon = {},
                            label = { Text(tab, fontSize = 9.sp, maxLines = 1) }
                        )
                    }
                }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Spacer(Modifier.height(18.dp))
                    Text("MECHANIK", color = Blue, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                    Text(if (selectedTab == "Start") "Centrum samochodu" else selectedTab,
                        color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Text("Twoje narzędzia motoryzacyjne", color = Muted, fontSize = 14.sp)
                }
                when (selectedTab) {
                    "Start" -> {
                        item {
                            CardBlock {
                                Text("Wybierz tryb aplikacji", color = Color.White, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    RoleButton("Kierowca", role == "Kierowca") { role = "Kierowca" }
                                    RoleButton("Mechanik", role == "Mechanik") { role = "Mechanik" }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(if (role == "Kierowca") "Podstawowa diagnostyka, historia napraw i przypomnienia."
                                    else "Rozszerzone narzędzia diagnostyczne, dokumentacja i obsługa warsztatu.",
                                    color = Muted, fontSize = 13.sp)
                            }
                        }
                        item { FeatureCard("Diagnostyka", "Kody błędów i możliwe przyczyny usterek") { selectedTab = "Diagnostyka" } }
                        item { FeatureCard("Schematy i dokumentacja", "Schematy elektryczne, procedury napraw i dane serwisowe") { selectedTab = "Schematy" } }
                        item { FeatureCard("Serwis", "Naprawy, koszty, części i historia") { selectedTab = "Serwis" } }
                        item { FeatureCard("Katalog pojazdów", "Marki, modele, generacje i silniki") { selectedTab = "Pojazdy" } }
                    }
                    "Diagnostyka" -> {
                        val normalizedQuery = dtcQuery.trim().uppercase()
                        val matches = dtcDatabase.filter { entry ->
                            normalizedQuery.isBlank() ||
                                entry.code.contains(normalizedQuery) ||
                                entry.title.contains(normalizedQuery, ignoreCase = true) ||
                                entry.description.contains(normalizedQuery, ignoreCase = true)
                        }
                        item {
                            CardBlock {
                                Text("Wyszukiwarka kodów OBD2", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = dtcQuery,
                                    onValueChange = { dtcQuery = it },
                                    label = { Text("Wpisz kod, np. P0300") },
                                    placeholder = { Text("Kod lub nazwa usterki") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                Spacer(Modifier.height(6.dp))
                                Text("Lokalna baza przykładowych kodów ogólnych OBD2. Nie zastępuje odczytu sterownika ani dokumentacji producenta.",
                                    color = Muted, fontSize = 12.sp)
                            }
                        }
                        if (matches.isEmpty()) {
                            item {
                                CardBlock {
                                    Text("Nie znaleziono kodu", color = Color.White, fontWeight = FontWeight.SemiBold)
                                    Text("Sprawdź zapis kodu. Baza będzie rozszerzana i nie obejmuje jeszcze kodów specyficznych dla producentów.", color = Muted, fontSize = 13.sp)
                                }
                            }
                        } else {
                            items(matches.size) { index ->
                                val entry = matches[index]
                                CardBlock {
                                    Text(entry.code, color = Blue, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                    Text(entry.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                                    Spacer(Modifier.height(6.dp))
                                    Text(entry.description, color = Muted, fontSize = 13.sp)
                                    Spacer(Modifier.height(10.dp))
                                    Text("MOŻLIWE PRZYCZYNY", color = Blue, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    entry.causes.forEach { cause ->
                                        Text("• $cause", color = Color.White, fontSize = 13.sp)
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text("WSTĘPNE KROKI KONTROLNE", color = Blue, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    entry.checks.forEachIndexed { checkIndex, check ->
                                        Text("${checkIndex + 1}. $check", color = Color.White, fontSize = 13.sp)
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text("Zakres: ogólny kod OBD2. Potwierdź procedurę i wartości pomiarowe w dokumentacji konkretnego pojazdu. Nie wymieniaj części wyłącznie na podstawie kodu.",
                                        color = Muted, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                    "Schematy" -> {
                        item {
                            CardBlock {
                                Text("Dokumentacja dla wybranego auta", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Spacer(Modifier.height(8.dp))
                                Text("Najpierw wybierz pojazd w katalogu. Dokumenty będą filtrowane według generacji, silnika i wyposażenia.",
                                    color = Muted, fontSize = 13.sp)
                                Spacer(Modifier.height(10.dp))
                                Button(onClick = { selectedTab = "Pojazdy" }) { Text("Wybierz pojazd") }
                            }
                        }
                        item {
                            Text("BIBLIOTEKA TECHNICZNA", color = Blue, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                        }
                        item { DocumentationCard("Schematy elektryczne", "Połączenia ECU, czujników, zasilania i mas", selectedDocumentation) { selectedDocumentation = it } }
                        item { DocumentationCard("Bezpieczniki i przekaźniki", "Lokalizacje skrzynek, opisy i wartości", selectedDocumentation) { selectedDocumentation = it } }
                        item { DocumentationCard("Procedury napraw", "Instrukcje demontażu, montażu i ustawień", selectedDocumentation) { selectedDocumentation = it } }
                        item { DocumentationCard("Momenty dokręcania", "Wartości dla połączeń i podzespołów", selectedDocumentation) { selectedDocumentation = it } }
                        item { DocumentationCard("Płyny i pojemności", "Oleje, chłodziwa, czynniki i ilości", selectedDocumentation) { selectedDocumentation = it } }
                        item { DocumentationCard("Diagnostyka podzespołów", "Pomiary, parametry i testy elementów", selectedDocumentation) { selectedDocumentation = it } }
                        item {
                            CardBlock {
                                Text(selectedDocumentation, color = Color.White, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(6.dp))
                                Text("Wybrano kategorię dokumentacji. Rzeczywiste materiały pojawią się po dodaniu zweryfikowanych danych dla konkretnego pojazdu.",
                                    color = Muted, fontSize = 13.sp)
                                Spacer(Modifier.height(8.dp))
                                Text("Każdy materiał będzie miał źródło, datę weryfikacji i oznaczenie zakresu zastosowania.",
                                    color = Blue, fontSize = 12.sp)
                            }
                        }
                    }
                    "Serwis" -> {
                        val selectedVehicle = vehicles.firstOrNull { vehicleKey(it) == serviceVehicleKey }
                        val visibleRecords = serviceRecords.filter { it.vehicleKey == serviceVehicleKey }
                            .sortedByDescending { it.date }
                        item {
                            CardBlock {
                                Text("Historia serwisowa", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Spacer(Modifier.height(8.dp))
                                if (vehicles.isEmpty()) {
                                    Text("Najpierw dodaj pojazd w zakładce Pojazdy. Wpisy serwisowe są przypisywane do konkretnego samochodu.", color = Muted, fontSize = 13.sp)
                                } else {
                                    Text("Wybierz samochód", color = Muted, fontSize = 12.sp)
                                    var vehicleMenuExpanded by remember { mutableStateOf(false) }
                                    Box {
                                        OutlinedButton(onClick = { vehicleMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                                            Text(selectedVehicle?.let { "${it.make} ${it.model}" } ?: "Wybierz pojazd")
                                        }
                                        DropdownMenu(expanded = vehicleMenuExpanded, onDismissRequest = { vehicleMenuExpanded = false }) {
                                            vehicles.forEach { vehicle ->
                                                DropdownMenuItem(
                                                    text = { Text("${vehicle.make} ${vehicle.model} ${vehicle.year}".trim()) },
                                                    onClick = {
                                                        serviceVehicleKey = vehicleKey(vehicle)
                                                        vehicleMenuExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    Text("Dodaj wpis serwisowy", color = Color.White, fontWeight = FontWeight.SemiBold)
                                    OutlinedTextField(value = serviceDate, onValueChange = { serviceDate = it }, label = { Text("Data, np. 2026-12-19") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                    OutlinedTextField(value = serviceMileage, onValueChange = { serviceMileage = it }, label = { Text("Przebieg w km") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                    OutlinedTextField(value = serviceTitle, onValueChange = { serviceTitle = it }, label = { Text("Wykonana czynność") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                    OutlinedTextField(value = servicePartsCost, onValueChange = { servicePartsCost = it }, label = { Text("Koszt części, zł") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                    OutlinedTextField(value = serviceLaborCost, onValueChange = { serviceLaborCost = it }, label = { Text("Koszt robocizny, zł") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                    OutlinedTextField(value = serviceNotes, onValueChange = { serviceNotes = it }, label = { Text("Notatki, użyte części, uwagi") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                                    Spacer(Modifier.height(10.dp))
                                    Button(
                                        onClick = {
                                            val record = ServiceRecord(
                                                id = System.currentTimeMillis().toString(),
                                                vehicleKey = serviceVehicleKey,
                                                date = serviceDate.trim(),
                                                mileage = serviceMileage.trim(),
                                                title = serviceTitle.trim(),
                                                partsCost = servicePartsCost.replace(",", ".").toDoubleOrNull() ?: 0.0,
                                                laborCost = serviceLaborCost.replace(",", ".").toDoubleOrNull() ?: 0.0,
                                                notes = serviceNotes.trim()
                                            )
                                            val updated = serviceRecords + record
                                            serviceRecords = updated
                                            saveServiceRecords(context, updated)
                                            serviceDate = ""; serviceMileage = ""; serviceTitle = ""
                                            servicePartsCost = ""; serviceLaborCost = ""; serviceNotes = ""
                                        },
                                        enabled = selectedVehicle != null && serviceDate.isNotBlank() && serviceTitle.isNotBlank(),
                                        modifier = Modifier.fillMaxWidth()
                                    ) { Text("Zapisz wpis serwisowy") }
                                    Text("Koszty są zapisywane jako wartości liczbowe. Puste lub nieprawidłowe kwoty zostaną zapisane jako 0 zł.", color = Muted, fontSize = 11.sp)
                                }
                            }
                        }
                        if (selectedVehicle != null) {
                            item {
                                Text("WPISY DLA: ${selectedVehicle.make} ${selectedVehicle.model}", color = Blue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            if (visibleRecords.isEmpty()) {
                                item {
                                    CardBlock {
                                        Text("Brak historii serwisowej", color = Color.White, fontWeight = FontWeight.SemiBold)
                                        Text("Dodaj pierwszy wpis, aby rozpocząć historię napraw i kosztów tego pojazdu.", color = Muted, fontSize = 13.sp)
                                    }
                                }
                            } else {
                                items(visibleRecords.size) { index ->
                                    val record = visibleRecords[index]
                                    CardBlock {
                                        Text(record.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Text("${record.date}  •  ${record.mileage.ifBlank { "Brak przebiegu" }} km", color = Muted, fontSize = 12.sp)
                                        Text("Części: ${"%.2f".format(java.util.Locale.US, record.partsCost)} zł   Robocizna: ${"%.2f".format(java.util.Locale.US, record.laborCost)} zł",
                                            color = Color.White, fontSize = 13.sp)
                                        Text("Razem: ${"%.2f".format(java.util.Locale.US, record.partsCost + record.laborCost)} zł",
                                            color = Blue, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        if (record.notes.isNotBlank()) Text(record.notes, color = Muted, fontSize = 12.sp)
                                        TextButton(onClick = {
                                            val updated = serviceRecords.filterNot { it.id == record.id }
                                            serviceRecords = updated
                                            saveServiceRecords(context, updated)
                                        }) { Text("Usuń wpis", color = Color(0xFFFF7B7B)) }
                                    }
                                }
                            }
                        }
                    }
                    "Pojazdy" -> {
                        item {
                            CardBlock {
                                Text("Dodaj pojazd do garażu", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(10.dp))
                                val makes = vehicleCatalog.keys.toList()
                                val selectedModel = vehicleCatalog[make]?.firstOrNull { it.model == model }
                                CatalogDropdown("Marka", makes, make) {
                                    make = it
                                    model = ""
                                    year = ""
                                    engine = ""
                                }
                                Spacer(Modifier.height(8.dp))
                                CatalogDropdown("Model", vehicleCatalog[make]?.map { it.model } ?: emptyList(), model, enabled = make.isNotBlank()) {
                                    model = it
                                    year = ""
                                    engine = ""
                                }
                                Spacer(Modifier.height(8.dp))
                                CatalogDropdown("Rok produkcji", selectedModel?.years?.reversed() ?: emptyList(), year, enabled = model.isNotBlank()) {
                                    year = it
                                }
                                Spacer(Modifier.height(8.dp))
                                CatalogDropdown("Silnik / wersja", selectedModel?.engines ?: emptyList(), engine, enabled = model.isNotBlank()) {
                                    engine = it
                                }
                                Spacer(Modifier.height(8.dp))
                                CatalogDropdown("Rodzaj paliwa", listOf("Benzyna", "Diesel", "LPG", "Hybryda", "Plug-in hybrid", "Elektryczny", "Inne"), fuel) {
                                    fuel = it
                                }
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(value = registration, onValueChange = { registration = it }, label = { Text("Numer rejestracyjny") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                OutlinedTextField(value = vin, onValueChange = { vin = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(17); vinLookupStatus = "" }, label = { Text("VIN, maksymalnie 17 znaków") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                OutlinedButton(
                                    onClick = {
                                        vinLookupBusy = true
                                        vinLookupStatus = "Pobieranie danych z publicznego dekodera VIN NHTSA…"
                                        Thread {
                                            val decoded = VinDecoder.decode(vin)
                                            Handler(Looper.getMainLooper()).post {
                                                vinLookupStatus = decoded
                                                vinLookupBusy = false
                                            }
                                        }.start()
                                    },
                                    enabled = vin.length == 17 && !vinLookupBusy,
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text(if (vinLookupBusy) "Dekodowanie…" else "Dekoduj VIN") }
                                if (vinLookupStatus.isNotBlank()) {
                                    Text(vinLookupStatus, color = if (vinLookupStatus.startsWith("Nie udało")) Color(0xFFFFB36B) else Muted, fontSize = 12.sp)
                                }
                                Text("Dekoder NHTSA ma ograniczenia dla europejskich wersji pojazdów. Wynik należy porównać z dokumentami auta.", color = Muted, fontSize = 11.sp)
                                Spacer(Modifier.height(12.dp))
                                Button(
                                    onClick = {
                                        if (make.isNotBlank() && model.isNotBlank()) {
                                            val updated = vehicles + GarageVehicle(make.trim(), model.trim(), year.trim(), engine.trim(), vin.trim(), registration.trim(), fuel.trim())
                                            vehicles = updated
                                            saveVehicles(context, updated)
                                            make = ""; model = ""; year = ""; engine = ""; vin = ""; registration = ""; fuel = ""
                                        }
                                    },
                                    enabled = make.isNotBlank() && model.isNotBlank(),
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Zapisz w garażu") }
                                Text("Dane są przechowywane lokalnie na tym urządzeniu.", color = Muted, fontSize = 12.sp)
                            }
                        }
                        item {
                            Text("MÓJ GARAŻ", color = Blue, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                        }
                        if (vehicles.isEmpty()) {
                            item {
                                CardBlock {
                                    Text("Garaż jest pusty", color = Color.White, fontWeight = FontWeight.SemiBold)
                                    Text("Dodaj pierwszy samochód. W kolejnych etapach przypiszemy do niego historię serwisu i dokumentację.", color = Muted, fontSize = 13.sp)
                                }
                            }
                        } else {
                            items(vehicles.size) { index ->
                                val vehicle = vehicles[index]
                                CardBlock {
                                    Text("${vehicle.make} ${vehicle.model}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                    Text(listOf(vehicle.year, vehicle.engine, vehicle.fuel, vehicle.registration).filter { it.isNotBlank() }.joinToString(" • ").ifBlank { "Brak dodatkowych danych" }, color = Muted, fontSize = 13.sp)
                                    if (vehicle.vin.isNotBlank()) Text("VIN: ${vehicle.vin}", color = Muted, fontSize = 11.sp)
                                    Spacer(Modifier.height(8.dp))
                                    TextButton(onClick = {
                                        val updated = vehicles.toMutableList().also { it.removeAt(index) }
                                        vehicles = updated
                                        saveVehicles(context, updated)
                                    }) { Text("Usuń pojazd", color = Color(0xFFFF7B7B)) }
                                }
                            }
                        }
                    }
                    else -> {
                        item {
                            CardBlock {
                                Text(selectedTab, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                Text(when (selectedTab) {
                                    "Diagnostyka" -> "Wyszukiwarka kodów OBD2, opisy objawów, możliwe przyczyny i procedury pomiarowe."
                                    "Serwis" -> "Historia napraw, koszty części, robocizna i dokumentacja serwisowa."
                                    "Pojazdy" -> "Katalog marek, modeli, generacji i wersji silnikowych."
                                    "Konto" -> "Logowanie, rejestracja i synchronizacja danych. Role kierowcy i mechanika."
                                    else -> "Wybierz moduł."
                                }, color = Muted, fontSize = 14.sp)
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun CatalogDropdown(
    label: String,
    options: List<String>,
    selected: String,
    enabled: Boolean = true,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { expanded = true },
            enabled = enabled && options.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (selected.isBlank()) "Wybierz: $label" else selected)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.heightIn(max = 320.dp)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun CardBlock(content: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Surface),
        shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), content = content)
    }
}

@Composable
private fun RoleButton(label: String, selected: Boolean, onClick: () -> Unit) {
    Button(onClick = onClick, colors = ButtonDefaults.buttonColors(
        containerColor = if (selected) Blue else Color(0xFF26364C), contentColor = Color.White
    )) { Text(label) }
}

@Composable
private fun FeatureCard(title: String, description: String, onClick: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Surface),
        shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Spacer(Modifier.height(4.dp))
                Text(description, color = Muted, fontSize = 13.sp)
            }
            Text("›", color = Blue, fontSize = 30.sp)
        }
    }
}

@Composable
private fun DocumentationCard(title: String, description: String, selected: String, onClick: (String) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = if (selected == title) Color(0xFF172B45) else Surface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().clickable { onClick(title) }
    ) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Spacer(Modifier.height(3.dp))
                Text(description, color = Muted, fontSize = 12.sp)
            }
            Text("›", color = Blue, fontSize = 26.sp)
        }
    }
}


private data class GarageVehicle(
    val make: String,
    val model: String,
    val year: String,
    val engine: String,
    val vin: String = "",
    val registration: String = "",
    val fuel: String = ""
)

private fun loadVehicles(context: android.content.Context): List<GarageVehicle> {
    val raw = context.getSharedPreferences("mechanik_garage", android.content.Context.MODE_PRIVATE)
        .getString("vehicles", "[]") ?: "[]"
    return try {
        val array = JSONArray(raw)
        (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            GarageVehicle(
                item.optString("make"),
                item.optString("model"),
                item.optString("year"),
                item.optString("engine"),
                item.optString("vin"),
                item.optString("registration"),
                item.optString("fuel")
            )
        }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun saveVehicles(context: android.content.Context, vehicles: List<GarageVehicle>) {
    val array = JSONArray()
    vehicles.forEach { vehicle ->
        array.put(JSONObject().apply {
            put("make", vehicle.make)
            put("model", vehicle.model)
            put("year", vehicle.year)
            put("engine", vehicle.engine)
            put("vin", vehicle.vin)
            put("registration", vehicle.registration)
            put("fuel", vehicle.fuel)
        })
    }
    context.getSharedPreferences("mechanik_garage", android.content.Context.MODE_PRIVATE)
        .edit().putString("vehicles", array.toString()).apply()
}


private data class DtcEntry(
    val code: String,
    val title: String,
    val description: String,
    val causes: List<String>,
    val checks: List<String>
)

private val dtcDatabase = listOf(
    DtcEntry("P0100", "Obwód przepływomierza MAF", "Sterownik wykrył nieprawidłowość w obwodzie pomiaru masy przepływającego powietrza.",
        listOf("Uszkodzone złącze lub przewody MAF", "Zanieczyszczony albo uszkodzony przepływomierz", "Nieszczelność dolotu lub problem z zasilaniem czujnika"),
        listOf("Odczytaj parametry bieżące MAF i porównaj je z danymi producenta", "Sprawdź złącze, przewody, zasilanie i masę według schematu", "Skontroluj szczelność układu dolotowego")),
    DtcEntry("P0115", "Obwód czujnika temperatury płynu", "Nieprawidłowy sygnał obwodu czujnika temperatury płynu chłodzącego silnik.",
        listOf("Przerwa lub zwarcie w instalacji", "Uszkodzony czujnik ECT", "Problem ze złączem lub masą czujnika"),
        listOf("Na zimnym silniku porównaj odczyt ECT z temperaturą otoczenia", "Sprawdź złącze i wiązkę", "Zmierz rezystancję czujnika zgodnie z charakterystyką producenta")),
    DtcEntry("P0171", "Mieszanka zbyt uboga, bank 1", "Sterownik wykrywa zbyt dużą korektę paliwową w kierunku wzbogacenia mieszanki.",
        listOf("Nieszczelność dolotu lub podciśnienia", "Zaniżony pomiar MAF", "Niskie ciśnienie paliwa lub nieszczelność wydechu przed sondą"),
        listOf("Odczytaj STFT i LTFT na biegu jałowym oraz przy podwyższonych obrotach", "Wykonaj kontrolę szczelności dolotu", "Sprawdź ciśnienie paliwa i parametry MAF według danych pojazdu")),
    DtcEntry("P0201", "Obwód wtryskiwacza cylindra 1", "Sterownik wykrył usterkę obwodu sterowania wtryskiwaczem pierwszego cylindra.",
        listOf("Uszkodzona wiązka lub złącze wtryskiwacza", "Usterka wtryskiwacza", "Problem ze stopniem sterującym ECU"),
        listOf("Sprawdź złącze i ciągłość przewodów przy wyłączonym zasilaniu", "Zweryfikuj zasilanie i sygnał sterujący zgodnie ze schematem", "Porównaj parametry wtryskiwaczy zgodnie z procedurą producenta")),
    DtcEntry("P0300", "Losowe lub wielokrotne wypadanie zapłonów", "Sterownik wykrył wypadanie zapłonów w wielu cylindrach lub bez wskazania jednego cylindra.",
        listOf("Zużyte świece lub uszkodzone cewki", "Problemy z paliwem lub ciśnieniem paliwa", "Nieszczelność dolotu, kompresja lub rozrząd"),
        listOf("Odczytaj liczniki wypadania zapłonów i kody towarzyszące", "Sprawdź świece, cewki i ich złącza", "Jeżeli zapłon i paliwo są prawidłowe, sprawdź kompresję i szczelność dolotu")),
    DtcEntry("P0301", "Wypadanie zapłonów, cylinder 1", "Sterownik wykrył wypadanie zapłonów w pierwszym cylindrze.",
        listOf("Świeca lub cewka cylindra 1", "Wtryskiwacz lub jego instalacja", "Niska kompresja albo nieszczelność mechaniczna"),
        listOf("Sprawdź świecę i cewkę cylindra 1", "Zweryfikuj sterowanie wtryskiwaczem", "W razie potrzeby wykonaj pomiar kompresji i próbę szczelności cylindra")),
    DtcEntry("P0420", "Wydajność katalizatora poniżej progu, bank 1", "Monitor katalizatora wykrył skuteczność konwersji poniżej progu diagnostycznego.",
        listOf("Zużyty lub uszkodzony katalizator", "Nieszczelność układu wydechowego", "Nieprawidłowa praca sond lambda lub usterki spalania"),
        listOf("Sprawdź kody dotyczące mieszanki i wypadania zapłonów", "Skontroluj szczelność wydechu", "Porównaj przebiegi sond i warunki testu z dokumentacją producenta")),
    DtcEntry("P0442", "Mała nieszczelność układu EVAP", "Układ kontroli par paliwa wykrył niewielką nieszczelność.",
        listOf("Niedokręcony lub nieszczelny korek wlewu paliwa", "Nieszczelny przewód lub złącze EVAP", "Usterka zaworu odpowietrzania lub purge"),
        listOf("Sprawdź korek i uszczelkę wlewu", "Obejrzyj przewody i złącza EVAP", "Wykonaj test dymem zgodnie z procedurą serwisową")),
    DtcEntry("P0500", "Sygnał czujnika prędkości pojazdu", "Sterownik nie otrzymuje prawidłowego sygnału prędkości pojazdu.",
        listOf("Uszkodzony czujnik prędkości lub pierścień impulsowy", "Przerwa w przewodach lub korozja złącza", "Problem z zasilaniem lub komunikacją modułów"),
        listOf("Porównaj prędkość pojazdu w danych bieżących różnych modułów", "Sprawdź czujnik, przewody i złącza", "Zweryfikuj sygnał oscyloskopem według dokumentacji pojazdu")),
    DtcEntry("P0562", "Niskie napięcie instalacji", "Sterownik wykrył napięcie zasilania poniżej oczekiwanego zakresu.",
        listOf("Rozładowany lub zużyty akumulator", "Problem z alternatorem lub regulatorem", "Luźne klemy, przewody masowe lub połączenia zasilania"),
        listOf("Zmierz napięcie akumulatora po postoju", "Sprawdź ładowanie pod obciążeniem zgodnie ze specyfikacją pojazdu", "Skontroluj klemy, przewody masowe i spadki napięcia"))
)


private data class ServiceRecord(
    val id: String,
    val vehicleKey: String,
    val date: String,
    val mileage: String,
    val title: String,
    val partsCost: Double,
    val laborCost: Double,
    val notes: String
)

private fun vehicleKey(vehicle: GarageVehicle): String =
    listOf(vehicle.make, vehicle.model, vehicle.year, vehicle.engine).joinToString("|")

private fun loadServiceRecords(context: android.content.Context): List<ServiceRecord> {
    val raw = context.getSharedPreferences("mechanik_service", android.content.Context.MODE_PRIVATE)
        .getString("records", "[]") ?: "[]"
    return try {
        val array = JSONArray(raw)
        (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            ServiceRecord(
                item.optString("id"), item.optString("vehicleKey"), item.optString("date"),
                item.optString("mileage"), item.optString("title"), item.optDouble("partsCost"),
                item.optDouble("laborCost"), item.optString("notes")
            )
        }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun saveServiceRecords(context: android.content.Context, records: List<ServiceRecord>) {
    val array = JSONArray()
    records.forEach { record ->
        array.put(JSONObject().apply {
            put("id", record.id)
            put("vehicleKey", record.vehicleKey)
            put("date", record.date)
            put("mileage", record.mileage)
            put("title", record.title)
            put("partsCost", record.partsCost)
            put("laborCost", record.laborCost)
            put("notes", record.notes)
        })
    }
    context.getSharedPreferences("mechanik_service", android.content.Context.MODE_PRIVATE)
        .edit().putString("records", array.toString()).apply()
}
