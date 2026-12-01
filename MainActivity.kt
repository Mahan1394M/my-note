package com.mynote.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Note(val id: Int, val title: String, val body: String, val color: Color)

private val noteColors = listOf(
    Color(0xFFE4ECFF), Color(0xFFFFE9D9), Color(0xFFE3F5E9),
    Color(0xFFF4E5FF), Color(0xFFFFF3C9), Color(0xFFE0F4F4)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MyNoteApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyNoteApp() {
    var dark by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var notes by remember {
        mutableStateOf(listOf(
            Note(1, "به my note خوش اومدی!", "اینجا می‌تونی فکرها، برنامه‌ها و ایده‌هات رو نگه داری.", noteColors[0]),
            Note(2, "کارهای امروز", "□ مرتب کردن میز\n□ انجام تکالیف\n□ ایده‌های اپلیکیشن", noteColors[2]),
            Note(3, "ایده‌های من", "یک جای قشنگ برای ثبت ایده‌های جدید!", noteColors[3])
        ))
    }
    var editing by remember { mutableStateOf<Note?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var nextId by remember { mutableIntStateOf(4) }

    val scheme = if (dark) darkColorScheme(
        primary = Color(0xFF9ABEFF),
        background = Color(0xFF101522),
        surface = Color(0xFF1A2232)
    ) else lightColorScheme(
        primary = Color(0xFF3869D4),
        background = Color(0xFFF5F7FC),
        surface = Color(0xFFFFFFFF)
    )

    MaterialTheme(colorScheme = scheme) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("my note", fontSize = 29.sp, fontWeight = FontWeight.ExtraBold)
                            Text("یادداشت‌های تو، دنیای تو", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                        }
                        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface) {
                            Row(Modifier.padding(horizontal = 11.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CloudDone, contentDescription = null, tint = Color(0xFF21A179), modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("آماده", fontSize = 11.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = query, onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("جست‌وجو در یادداشت‌ها...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        shape = RoundedCornerShape(18.dp), singleLine = true
                    )
                }
            },
            floatingActionButton = {
                FloatingActionButton(onClick = { editing = null; showEditor = true }) {
                    Icon(Icons.Default.Add, contentDescription = "یادداشت جدید")
                }
            },
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(selected = true, onClick = {}, icon = { Icon(Icons.Default.Check, null) }, label = { Text("یادداشت‌ها") })
                    NavigationBarItem(selected = false, onClick = { dark = !dark }, icon = { Text("◐") }, label = { Text("تغییر تم") })
                }
            }
        ) { padding ->
            Column(Modifier.padding(padding).padding(horizontal = 16.dp)) {
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("یادداشت‌های من", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(1f))
                    Text("${notes.size} یادداشت", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }
                LazyVerticalGrid(columns = GridCells.Adaptive(155.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 90.dp)) {
                    items(notes.filter { it.title.contains(query, true) || it.body.contains(query, true) }, key = { it.id }) { note ->
                        Card(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 145.dp).clickable { editing = note; showEditor = true },
                            colors = CardDefaults.cardColors(containerColor = if (dark) note.color.copy(alpha = .18f) else note.color),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Column(Modifier.padding(15.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(note.title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { notes = notes.filterNot { it.id == note.id } }, modifier = Modifier.size(25.dp)) {
                                        Icon(Icons.Default.Delete, null, modifier = Modifier.size(16.dp), tint = Color.Gray)
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(note.body, fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF394253))
                            }
                        }
                    }
                }
            }
        }

        if (showEditor) {
            var title by remember(editing) { mutableStateOf(editing?.title ?: "") }
            var body by remember(editing) { mutableStateOf(editing?.body ?: "") }
            AlertDialog(
                onDismissRequest = { showEditor = false },
                title = { Text(if (editing == null) "یادداشت تازه" else "ویرایش یادداشت") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(title, { title = it }, label = { Text("عنوان") }, singleLine = true)
                        OutlinedTextField(body, { body = it }, label = { Text("متن یادداشت") }, minLines = 4)
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (title.isNotBlank() || body.isNotBlank()) {
                            val old = editing
                            notes = if (old == null) notes + Note(nextId++, title.ifBlank { "بدون عنوان" }, body, noteColors[(nextId - 1) % noteColors.size])
                            else notes.map { if (it.id == old.id) old.copy(title = title, body = body) else it }
                        }
                        showEditor = false
                    }) { Text("ذخیره") }
                },
                dismissButton = { TextButton(onClick = { showEditor = false }) { Text("انصراف") } }
            )
        }
    }
}
