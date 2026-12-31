package app.flugram

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Blue = Color(0xFF229ED9)
private val Bg = Color(0xFFF4F7FA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FluGramApp() }
    }
}

@Composable
fun FluGramApp() {
    var page by remember { mutableStateOf("Chats") }
    var language by remember { mutableStateOf("Русский") }
    var query by remember { mutableStateOf("") }
    MaterialTheme(colorScheme = lightColorScheme(primary = Blue, background = Bg)) {
        Scaffold(
            topBar = {
                Column(Modifier.fillMaxWidth().background(Color.White)) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(40.dp).clip(CircleShape).background(Color.Black), contentAlignment = Alignment.Center) {
                            Text("FG", color = Color.White, fontWeight = FontWeight.Black, fontSize = 17.sp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("FluGram", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Text(if (language == "Русский") "Всегда на связи" else "Always connected", color = Color.Gray, fontSize = 12.sp)
                        }
                        IconButton(onClick = { page = "Settings" }) { Icon(Icons.Default.Settings, "Settings") }
                    }
                    if (page == "Chats") {
                        OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), placeholder = { Text(if (language == "Русский") "Поиск" else "Search") }, leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true)
                    }
                }
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    listOf("Chats", "Contacts", "Gifts", "Profile").forEach { item ->
                        NavigationBarItem(selected = page == item, onClick = { page = item }, icon = {
                            Icon(when(item) { "Chats" -> Icons.Default.Chat; "Contacts" -> Icons.Default.People; "Gifts" -> Icons.Default.CardGiftcard; else -> Icons.Default.Person }, null)
                        }, label = { Text(when(item) { "Chats" -> if(language=="Русский") "Чаты" else "Chats"; "Contacts" -> if(language=="Русский") "Контакты" else "Contacts"; "Gifts" -> if(language=="Русский") "Подарки" else "Gifts"; else -> if(language=="Русский") "Профиль" else "Profile" }) })
                    }
                }
            },
            containerColor = Bg
        ) { padding ->
            when (page) {
                "Chats" -> ChatsScreen(Modifier.padding(padding), query, language)
                "Contacts" -> SimpleScreen(Modifier.padding(padding), if(language=="Русский") "Контакты" else "Contacts", if(language=="Русский") "Контакты появятся после подключения аккаунта." else "Contacts will appear after account setup.")
                "Gifts" -> GiftsScreen(Modifier.padding(padding), language)
                "Profile" -> SimpleScreen(Modifier.padding(padding), if(language=="Русский") "Мой профиль" else "My profile", "FluGram ID · 000000")
                "Settings" -> Column(Modifier.padding(padding).padding(20.dp)) {
                    Text(if(language=="Русский") "Настройки" else "Settings", fontSize=24.sp, fontWeight=FontWeight.Bold)
                    Spacer(Modifier.height(20.dp))
                    Text(if(language=="Русский") "Язык приложения" else "App language", fontWeight=FontWeight.SemiBold)
                    listOf("Русский", "English").forEach { lang -> Row(Modifier.fillMaxWidth().clickable { language = lang }.padding(vertical=14.dp), verticalAlignment=Alignment.CenterVertically) { Text(lang, Modifier.weight(1f)); if(language==lang) Icon(Icons.Default.Check, null, tint=Blue) } }
                    HorizontalDivider()
                    Text(if(language=="Русский") "Аккаунт и безопасность" else "Account & privacy", Modifier.padding(top=20.dp), fontWeight=FontWeight.SemiBold)
                    Text(if(language=="Русский") "Вход, приватность и блокировки будут подключены в следующем этапе." else "Sign-in, privacy and blocking will be connected in the next stage.", color=Color.Gray, modifier=Modifier.padding(top=8.dp))
                }
            }
        }
    }
}

data class ChatItem(val name:String,val message:String,val time:String,val initials:String)
@Composable
fun ChatsScreen(modifier: Modifier, query:String, language:String) {
    val chats = listOf(
        ChatItem("FluGram", if(language=="Русский") "Добро пожаловать в FluGram!" else "Welcome to FluGram!","now","FG"),
        ChatItem(if(language=="Русский") "Избранное" else "Saved Messages",if(language=="Русский") "Личные заметки" else "Your personal notes","12:40","★"),
        ChatItem(if(language=="Русский") "Команда FluGram" else "FluGram Team",if(language=="Русский") "Здесь будут ваши групповые чаты" else "Your group chats will appear here"," вчера","F")
    ).filter { it.name.contains(query,true) }
    LazyColumn(modifier.fillMaxSize().padding(top=8.dp)) {
        items(chats) { chat ->
            Row(Modifier.fillMaxWidth().background(Color.White).clickable { }.padding(horizontal=16.dp, vertical=13.dp), verticalAlignment=Alignment.CenterVertically) {
                Box(Modifier.size(52.dp).clip(CircleShape).background(Blue), contentAlignment=Alignment.Center) { Text(chat.initials, color=Color.White, fontWeight=FontWeight.Bold, fontSize=18.sp) }
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f)) { Text(chat.name, fontWeight=FontWeight.SemiBold, fontSize=16.sp); Text(chat.message, color=Color.Gray, fontSize=13.sp, maxLines=1) }
                Text(chat.time, color=Color.Gray, fontSize=11.sp)
            }
            HorizontalDivider(color=Color(0xFFEFF1F3), modifier=Modifier.padding(start=80.dp))
        }
    }
}
@Composable
fun GiftsScreen(modifier: Modifier, language:String) {
    Column(modifier.fillMaxSize().padding(18.dp)) {
        Text(if(language=="Русский") "Подарки" else "Gifts", fontSize=24.sp, fontWeight=FontWeight.Bold)
        Text(if(language=="Русский") "Отправляйте знаки внимания друзьям." else "Send a little something to friends.", color=Color.Gray)
        Spacer(Modifier.height(18.dp))
        listOf(if(language=="Русский") "Обычные подарки" else "Classic gifts", if(language=="Русский") "NFT-подарки" else "NFT gifts").forEachIndexed { i, title ->
            Card(Modifier.fillMaxWidth().padding(vertical=6.dp), colors=CardDefaults.cardColors(containerColor=Color.White)) {
                Row(Modifier.padding(18.dp), verticalAlignment=Alignment.CenterVertically) {
                    Text(if(i==0) "🎁" else "💎", fontSize=30.sp)
                    Spacer(Modifier.width(14.dp))
                    Column { Text(title, fontWeight=FontWeight.Bold); Text(if(i==0) if(language=="Русский") "Анимированные подарки" else "Animated gifts" else if(language=="Русский") "Уникальные цифровые коллекции" else "Unique digital collectibles", color=Color.Gray, fontSize=12.sp) }
                }
            }
        }
        Text(if(language=="Русский") "Покупка и отправка подарков будут доступны после подключения сервера." else "Purchasing and sending gifts will be enabled after the backend is connected.", color=Color.Gray, fontSize=12.sp, modifier=Modifier.padding(top=12.dp))
    }
}
@Composable
fun SimpleScreen(modifier: Modifier, title:String, subtitle:String) {
    Column(modifier.fillMaxSize().padding(22.dp)) { Text(title, fontSize=24.sp, fontWeight=FontWeight.Bold); Spacer(Modifier.height(12.dp)); Text(subtitle, color=Color.Gray) }
}
