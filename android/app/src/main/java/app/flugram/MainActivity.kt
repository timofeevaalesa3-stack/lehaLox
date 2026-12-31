package app.flugram

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import coil.compose.AsyncImage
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
private val Bg = Color(0xFFF1F4F7)
private data class Person(val name:String, val username:String, val initials:String)
private data class Gift(val title:String, val emoji:String, val stars:Int, val nft:Boolean=false)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState); setContent { FluGramApp() } }
}

@Composable
fun FluGramApp() {
    var page by remember { mutableStateOf("Chats") }
    var language by remember { mutableStateOf("Русский") }
    var query by remember { mutableStateOf("") }
    var profileName by remember { mutableStateOf("FluGram User") }
    var username by remember { mutableStateOf("@SEDoV_") }
    var avatar by remember { mutableStateOf<Uri?>(null) }
    var balance by remember { mutableIntStateOf(112) }
    var activeChat by remember { mutableStateOf<Person?>(null) }
    var showEdit by remember { mutableStateOf(false) }
    var showCreateGroup by remember { mutableStateOf(false) }
    var groupName by remember { mutableStateOf("") }
    var selectedGift by remember { mutableStateOf<Gift?>(null) }
    var showRecipientPicker by remember { mutableStateOf(false) }
    var showGiftDetails by remember { mutableStateOf(false) }
    var attachNft by remember { mutableStateOf(true) }
    val ownedGifts = remember { mutableStateListOf<Gift>() }
    val pinned = remember { mutableStateListOf<String>() }
    val contacts = remember { mutableStateListOf(Person("Александр","@alex_01","А"),Person("Мария","@maria","М"),Person("Денис","@denis_dev","Д"),Person("FluGram Team","@flugram","FG")) }
    val chats = remember { mutableStateListOf<Person>().apply { add(contacts[0]); add(contacts[1]) } }
    val gifts = listOf(Gift("Сердце","❤️",15),Gift("Мишка","🧸",25),Gift("Роза","🌹",50),Gift("Торт","🎂",75),Gift("Ракета","🚀",100),Gift("Звезда","⭐",50),Gift("Коллекционный Pepe","🤡",500,true),Gift("Кристалл","💎",750,true),Gift("Космический шлем","🪖",1000,true),Gift("Маска","🎭",1200,true))
    val pickAvatar = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> if(uri!=null) avatar=uri }

    MaterialTheme(colorScheme=lightColorScheme(primary=Blue,background=Bg)) {
        Scaffold(topBar={
            Column(Modifier.fillMaxWidth().background(Color.White)) {
                Row(Modifier.fillMaxWidth().padding(horizontal=16.dp,vertical=12.dp),verticalAlignment=Alignment.CenterVertically) {
                    if(activeChat!=null) {
                        IconButton(onClick={activeChat=null}){Icon(Icons.Default.ArrowBack,"Back")}
                        Column(Modifier.weight(1f)){Text(activeChat!!.name,fontWeight=FontWeight.Bold,fontSize=19.sp);Text(activeChat!!.username,color=Color.Gray,fontSize=12.sp)}
                    } else {
                        Box(Modifier.size(40.dp).clip(CircleShape).background(Color.Black),contentAlignment=Alignment.Center){Text("FG",color=Color.White,fontWeight=FontWeight.Black)}
                        Spacer(Modifier.width(10.dp));Column(Modifier.weight(1f)){Text("FluGram",fontSize=21.sp,fontWeight=FontWeight.Bold);Text(if(language=="Русский")"Всегда на связи" else "Always connected",color=Color.Gray,fontSize=11.sp)}
                    }
                    IconButton(onClick={if(activeChat==null)page="Settings" else page="Chats"}){Icon(Icons.Default.MoreVert,"Menu")}
                }
                if(activeChat==null && page=="Chats") OutlinedTextField(query,{query=it},Modifier.fillMaxWidth().padding(horizontal=14.dp,vertical=3.dp),placeholder={Text(if(language=="Русский")"Поиск по имени или @username" else "Search name or @username")},leadingIcon={Icon(Icons.Default.Search,null)},singleLine=true)
            }
        },bottomBar={if(activeChat==null) NavigationBar(containerColor=Color.White) {
            listOf("Chats","Contacts","Gifts","Profile").forEach { item ->
                NavigationBarItem(selected=page==item,onClick={page=item},icon={Icon(when(item){"Chats"->Icons.Default.Chat;"Contacts"->Icons.Default.People;"Gifts"->Icons.Default.CardGiftcard;else->Icons.Default.Person},null)},label={Text(when(item){"Chats"->if(language=="Русский")"Чаты" else "Chats";"Contacts"->if(language=="Русский")"Контакты" else "Contacts";"Gifts"->if(language=="Русский")"Подарки" else "Gifts";else->if(language=="Русский")"Профиль" else "Profile"})})
            }
        }},containerColor=Bg) { padding ->
            if(activeChat!=null) ConversationScreen(Modifier.padding(padding),activeChat!!,language)
            else when(page) {
                "Chats"->ChatsScreen(Modifier.padding(padding),query,chats,contacts,language,{if(!chats.contains(it))chats.add(it);activeChat=it},{showCreateGroup=true})
                "Contacts"->ContactsScreen(Modifier.padding(padding),contacts,language){if(!chats.contains(it))chats.add(it);activeChat=it}
                "Gifts"->GiftsScreen(Modifier.padding(padding),gifts,balance,language){selectedGift=it;showGiftDetails=true}
                "Profile"->ProfileScreen(Modifier.padding(padding),profileName,username,avatar,balance,ownedGifts,pinned,attachNft,language,{showEdit=true},{g->if(pinned.contains(g.title))pinned.remove(g.title) else pinned.add(g.title)},{attachNft=!attachNft})
                "Settings"->Column(Modifier.padding(padding).padding(20.dp)) {
                    Text(if(language=="Русский")"Настройки" else "Settings",fontSize=24.sp,fontWeight=FontWeight.Bold);Spacer(Modifier.height(18.dp))
                    Text(if(language=="Русский")"Язык приложения" else "App language",fontWeight=FontWeight.SemiBold)
                    listOf("Русский","English").forEach{lang->Row(Modifier.fillMaxWidth().clickable{language=lang}.padding(vertical=14.dp),verticalAlignment=Alignment.CenterVertically){Text(lang,Modifier.weight(1f));if(language==lang)Icon(Icons.Default.Check,null,tint=Blue)}}
                    HorizontalDivider();Text(if(language=="Русский")"Баланс: ⭐ $balance" else "Balance: ⭐ $balance",Modifier.padding(top=20.dp),fontWeight=FontWeight.Bold)
                }
            }
        } 
    }

    if(showEdit) AlertDialog(onDismissRequest={showEdit=false},title={Text(if(language=="Русский")"Изменить профиль" else "Edit profile")},text={
        Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
            OutlinedTextField(profileName,{profileName=it},label={Text(if(language=="Русский")"Имя" else "Name")},singleLine=true)
            OutlinedTextField(username,{username=if(it.startsWith("@"))it else "@$it"},label={Text("Username")},singleLine=true)
            OutlinedButton(onClick={pickAvatar.launch("image/*")},Modifier.fillMaxWidth()){Icon(Icons.Default.Image,null);Spacer(Modifier.width(8.dp));Text(if(language=="Русский")"Выбрать фото из галереи" else "Choose photo from gallery")}
        }
    },confirmButton={TextButton(onClick={showEdit=false}){Text(if(language=="Русский")"Сохранить" else "Save")}},dismissButton={TextButton(onClick={showEdit=false}){Text(if(language=="Русский")"Отмена" else "Cancel")}})

    if(showCreateGroup) AlertDialog(onDismissRequest={showCreateGroup=false},title={Text(if(language=="Русский")"Новая группа" else "New group")},text={OutlinedTextField(groupName,{groupName=it},label={Text(if(language=="Русский")"Название группы" else "Group name")})},confirmButton={TextButton(onClick={if(groupName.isNotBlank()){chats.add(0,Person(groupName,"@group_${chats.size+1}","Г"));showCreateGroup=false;groupName=""}}){Text(if(language=="Русский")"Создать бесплатно" else "Create for free")}},dismissButton={TextButton(onClick={showCreateGroup=false}){Text("Отмена")}})

    if(showGiftDetails && selectedGift!=null) AlertDialog(onDismissRequest={showGiftDetails=false},title={Text("${selectedGift!!.emoji} ${selectedGift!!.title}")},text={Column(verticalArrangement=Arrangement.spacedBy(8.dp)){Text("⭐ ${selectedGift!!.stars}");Text(if(selectedGift!!.nft)"NFT" else if(language=="Русский")"Обычный подарок" else "Classic gift");Text(if(language=="Русский")"Купить себе или отправить контакту." else "Buy for yourself or send to a contact.")}},confirmButton={TextButton(onClick={if(balance>=selectedGift!!.stars){balance-=selectedGift!!.stars;ownedGifts.add(selectedGift!!)};showGiftDetails=false}){Text(if(language=="Русский")"Купить себе" else "Buy for myself")}},dismissButton={TextButton(onClick={showGiftDetails=false;showRecipientPicker=true}){Text(if(language=="Русский")"Отправить" else "Send")}})
    if(showRecipientPicker && selectedGift!=null) AlertDialog(onDismissRequest={showRecipientPicker=false},title={Text(if(language=="Русский")"Выбрать чат" else "Choose a chat")},text={Column{contacts.forEach{p->Row(Modifier.fillMaxWidth().clickable{if(balance>=selectedGift!!.stars){balance-=selectedGift!!.stars;if(!chats.contains(p))chats.add(p)};showRecipientPicker=false}.padding(10.dp),verticalAlignment=Alignment.CenterVertically){Text(p.initials,Modifier.size(36.dp).background(Blue,CircleShape).wrapContentSize(Alignment.Center),color=Color.White);Spacer(Modifier.width(10.dp));Column{Text(p.name);Text(p.username,color=Color.Gray,fontSize=12.sp)}}}}},confirmButton={TextButton(onClick={showRecipientPicker=false}){Text("Закрыть")}})
}

@Composable private fun ChatsScreen(modifier:Modifier,query:String,chats:List<Person>,contacts:List<Person>,language:String,onOpen:(Person)->Unit,onCreate:()->Unit){
    Column(modifier.fillMaxSize()){Row(Modifier.fillMaxWidth().padding(horizontal=16.dp,vertical=8.dp),verticalAlignment=Alignment.CenterVertically){Text(if(language=="Русский")"Ваши чаты" else "Your chats",Modifier.weight(1f),fontWeight=FontWeight.Bold,fontSize=18.sp);FilledTonalButton(onClick=onCreate){Icon(Icons.Default.GroupAdd,null);Spacer(Modifier.width(5.dp));Text(if(language=="Русский")"Создать группу" else "New group")}}
        val source=if(query.isBlank()) chats else (chats+contacts).distinctBy{it.username}.filter{it.name.contains(query,true)||it.username.contains(query,true)}\n        LazyColumn{items(source){PersonRow(it){onOpen(it)}}}
    }
}
@Composable private fun ContactsScreen(modifier:Modifier,contacts:List<Person>,language:String,onOpen:(Person)->Unit){Column(modifier.fillMaxSize().padding(16.dp)){Text(if(language=="Русский")"Контакты" else "Contacts",fontSize=23.sp,fontWeight=FontWeight.Bold);LazyColumn{items(contacts){PersonRow(it){onOpen(it)}}}}}
@Composable private fun PersonRow(p:Person,onClick:()->Unit){Row(Modifier.fillMaxWidth().background(Color.White).clickable{onClick()}.padding(14.dp),verticalAlignment=Alignment.CenterVertically){Box(Modifier.size(48.dp).clip(CircleShape).background(Blue),contentAlignment=Alignment.Center){Text(p.initials,color=Color.White,fontWeight=FontWeight.Bold)};Spacer(Modifier.width(12.dp));Column{Text(p.name,fontWeight=FontWeight.SemiBold);Text(p.username,color=Color.Gray,fontSize=12.sp)}};HorizontalDivider()}
@Composable private fun ConversationScreen(modifier:Modifier,p:Person,language:String){
    var message by remember{mutableStateOf("")};val sent=remember{mutableStateListOf<String>()}
    Column(modifier.fillMaxSize().background(Color(0xFFE9EFF4))){Column(Modifier.weight(1f).fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.Bottom){if(sent.isEmpty())Text(if(language=="Русский")"Начните общение с "+p.name else "Start chatting with "+p.name,color=Color.Gray,modifier=Modifier.align(Alignment.CenterHorizontally));sent.forEach{Text(it,Modifier.align(Alignment.End).padding(4.dp).background(Color(0xFFD8F4D0),MaterialTheme.shapes.medium).padding(12.dp))}}
        Row(Modifier.fillMaxWidth().background(Color.White).padding(8.dp),verticalAlignment=Alignment.CenterVertically){OutlinedTextField(message,{message=it},Modifier.weight(1f),placeholder={Text(if(language=="Русский")"Сообщение" else "Message")});IconButton(onClick={if(message.isNotBlank()){sent.add(message);message=""}}){Icon(Icons.Default.Send,null,tint=Blue)}}
        Text(if(language=="Русский")"Демонстрационный чат: сообщения пока не отправляются на сервер." else "Demo chat: messages are not sent to a server yet.",color=Color.Gray,fontSize=10.sp,modifier=Modifier.padding(6.dp))}
}
@Composable private fun GiftsScreen(modifier:Modifier,gifts:List<Gift>,balance:Int,language:String,onGift:(Gift)->Unit){
    LazyColumn(modifier.fillMaxSize().padding(14.dp)){item{Text(if(language=="Русский")"Подарки" else "Gifts",fontSize=24.sp,fontWeight=FontWeight.Bold);Text(if(language=="Русский")"Баланс: ⭐ $balance" else "Balance: ⭐ $balance",color=Blue,fontWeight=FontWeight.Bold);Spacer(Modifier.height(12.dp));Text(if(language=="Русский")"Обычные подарки" else "Classic gifts",fontWeight=FontWeight.Bold,fontSize=18.sp);Spacer(Modifier.height(8.dp))}
        items(gifts.filter{!it.nft}.chunked(2)){row->Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){row.forEach{GiftTile(it,onGift,Modifier.weight(1f))};if(row.size==1)Spacer(Modifier.weight(1f))};Spacer(Modifier.height(8.dp))}
        item{Spacer(Modifier.height(10.dp));Text(if(language=="Русский")"NFT-подарки" else "NFT gifts",fontWeight=FontWeight.Bold,fontSize=18.sp);Text(if(language=="Русский")"Коллекционные подарки без NFT Павла Дурова" else "Collectibles excluding Pavel Durov-related NFTs",color=Color.Gray,fontSize=12.sp)}
        items(gifts.filter{it.nft}.chunked(2)){row->Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){row.forEach{GiftTile(it,onGift,Modifier.weight(1f))};if(row.size==1)Spacer(Modifier.weight(1f))};Spacer(Modifier.height(8.dp))}
    }
}
@Composable private fun GiftTile(g:Gift,onClick:(Gift)->Unit,modifier:Modifier){Card(modifier.clickable{onClick(g)},colors=CardDefaults.cardColors(containerColor=Color.White)){Column(Modifier.fillMaxWidth().padding(12.dp),horizontalAlignment=Alignment.CenterHorizontally){Text(g.emoji,fontSize=34.sp);Text(g.title,fontWeight=FontWeight.SemiBold);Text("⭐ ${g.stars}",color=Blue,fontWeight=FontWeight.Bold)}}}
@Composable private fun ProfileScreen(modifier:Modifier,name:String,username:String,avatar:Uri?,balance:Int,gifts:List<Gift>,pinned:List<String>,attachNft:Boolean,language:String,onEdit:()->Unit,onPin:(Gift)->Unit,onAttach:()->Unit){
    Column(modifier.fillMaxSize().padding(18.dp)){Row(verticalAlignment=Alignment.CenterVertically){Box(Modifier.size(76.dp).clip(CircleShape).background(Blue),contentAlignment=Alignment.Center){if(avatar!=null) AsyncImage(model=avatar,contentDescription="Profile photo",modifier=Modifier.fillMaxSize()) else Text("FG",color=Color.White,fontSize=25.sp,fontWeight=FontWeight.Bold)};Spacer(Modifier.width(14.dp));Column(Modifier.weight(1f)){Text(name,fontSize=22.sp,fontWeight=FontWeight.Bold);Text(username,color=Blue);Text("⭐ $balance",color=Color.Gray)};IconButton(onClick=onEdit){Icon(Icons.Default.Edit,null)}}
        Spacer(Modifier.height(20.dp));Text(if(language=="Русский")"Подарки" else "Gifts",fontWeight=FontWeight.Bold,fontSize=19.sp)
        if(gifts.isEmpty())Text(if(language=="Русский")"Здесь будут ваши подарки и NFT." else "Your gifts and NFTs will appear here.",color=Color.Gray,modifier=Modifier.padding(vertical=12.dp))
        gifts.forEach{g->Row(Modifier.fillMaxWidth().padding(vertical=7.dp).background(Color.White).padding(10.dp),verticalAlignment=Alignment.CenterVertically){Text(g.emoji,fontSize=28.sp);Spacer(Modifier.width(10.dp));Column(Modifier.weight(1f)){Text(g.title,fontWeight=FontWeight.SemiBold);Text(if(g.nft)"NFT" else "Gift",color=Color.Gray,fontSize=11.sp)};TextButton(onClick={onPin(g)}){Text(if(pinned.contains(g.title))"📌" else "Закрепить")}}}
        if(gifts.any{it.nft})Row(Modifier.fillMaxWidth().clickable{onAttach()}.padding(vertical=12.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.Diamond,null,tint=Blue);Spacer(Modifier.width(8.dp));Text(if(language=="Русский")"NFT рядом с ником" else "NFT next to username",Modifier.weight(1f));Switch(attachNft,{onAttach()})}
        if(pinned.isNotEmpty())Text((if(language=="Русский")"Закреплено: " else "Pinned: ")+pinned.joinToString(),color=Blue,fontSize=12.sp)
    }
}
