package pl.mechanik.app

import android.os.Bundle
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
    var selectedTab by remember { mutableStateOf("Start") }
    var role by remember { mutableStateOf("Kierowca") }
    val tabs = listOf("Start", "Diagnostyka", "Serwis", "Pojazdy", "Konto")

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
                            label = { Text(tab, fontSize = 10.sp) }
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
                if (selectedTab == "Start") {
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
                                else "Rozszerzone narzędzia diagnostyczne i obsługa warsztatu.",
                                color = Muted, fontSize = 13.sp)
                        }
                    }
                    item { FeatureCard("Diagnostyka", "Kody błędów i możliwe przyczyny usterek") { selectedTab = "Diagnostyka" } }
                    item { FeatureCard("Serwis", "Naprawy, koszty, części i historia") { selectedTab = "Serwis" } }
                    item { FeatureCard("Katalog pojazdów", "Marki, modele, generacje i silniki") { selectedTab = "Pojazdy" } }
                    item { FeatureCard("Dane techniczne", "Parametry, płyny i informacje serwisowe") { selectedTab = "Dane" } }
                } else {
                    item {
                        CardBlock {
                            Text(selectedTab, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Text(when (selectedTab) {
                                "Diagnostyka" -> "Wyszukiwarka kodów OBD2, opisy objawów i możliwe przyczyny usterek."
                                "Serwis" -> "Historia napraw, koszty części, robocizna i dokumentacja serwisowa."
                                "Pojazdy" -> "Katalog marek, modeli, generacji i wersji silnikowych."
                                "Dane" -> "Dane techniczne, płyny, momenty dokręcania, bezpieczniki i schematy."
                                "Konto" -> "Logowanie, rejestracja i synchronizacja danych. Role kierowcy i mechanika."
                                else -> "Wybierz moduł."
                            }, color = Muted, fontSize = 14.sp)
                            if (selectedTab == "Dane") {
                                Spacer(Modifier.height(8.dp))
                                Text("Źródło i poziom wiarygodności będą widoczne przy każdej informacji.",
                                    color = Blue, fontSize = 12.sp)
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
