package com.nangtube.app

import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import java.net.URLEncoder

private val Bg = Color(0xFF090B10)
private val Panel = Color(0xFF151923)
private val Accent = Color(0xFF9B7BFF)
private val Muted = Color(0xFF9AA3B2)

class MainActivity : ComponentActivity() {
    private var controllerFuture: ListenableFuture<MediaController>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val token = SessionToken(this, ComponentName(this, PlaybackService::class.java))
        controllerFuture = MediaController.Builder(this, token).buildAsync()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                background = Bg, surface = Panel, primary = Accent,
                onBackground = Color.White, onSurface = Color.White
            )) {
                NangTubeApp(
                    onPlayFile = { uri -> playUri(uri) },
                    onOpenYoutube = { query ->
                        val encoded = URLEncoder.encode(query, "UTF-8")
                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=$encoded")))
                    }
                )
            }
        }
    }

    private fun playUri(uri: Uri) {
        val future = controllerFuture ?: return
        future.addListener({
            val controller = future.get()
            controller.setMediaItem(MediaItem.fromUri(uri))
            controller.prepare()
            controller.play()
        }, ContextCompat.getMainExecutor(this))
    }

    override fun onDestroy() {
        controllerFuture?.let { MediaController.releaseFuture(it) }
        super.onDestroy()
    }
}

@Composable
fun NangTubeApp(onPlayFile: (Uri) -> Unit, onOpenYoutube: (String) -> Unit) {
    var tab by remember { mutableStateOf(0) }
    var query by remember { mutableStateOf("") }
    var sponsorTitle by remember { mutableStateOf("NANG TUBE • Sponsor") }
    var sponsorText by remember { mutableStateOf("Tempat promosi sponsor pilihan owner.") }
    var showAdmin by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val audioPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {}
            onPlayFile(uri)
        }
    }

    Scaffold(
        containerColor = Bg,
        bottomBar = {
            NavigationBar(containerColor = Panel, contentColor = Color.White) {
                NavigationBarItem(selected = tab == 0, onClick = { tab = 0 }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("Home") })
                NavigationBarItem(selected = tab == 1, onClick = { tab = 1 }, icon = { Icon(Icons.Default.MusicNote, null) }, label = { Text("Musik") })
                NavigationBarItem(selected = tab == 2, onClick = { tab = 2 }, icon = { Icon(Icons.Default.PlayCircle, null) }, label = { Text("YouTube") })
                NavigationBarItem(selected = tab == 3, onClick = { tab = 3 }, icon = { Icon(Icons.Default.Settings, null) }, label = { Text("Owner") })
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 24.dp, bottom = 28.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Text("NANG TUBE", fontSize = 27.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Text("YOUR MUSIC • YOUR MOMENT", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                    }
                    Surface(color = Accent.copy(alpha = .16f), shape = RoundedCornerShape(14.dp)) {
                        Icon(Icons.Default.GraphicEq, null, tint = Accent, modifier = Modifier.padding(12.dp).size(25.dp))
                    }
                }
            }
            when (tab) {
                0 -> {
                    item {
                        Surface(color = Panel, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("SELAMAT DATANG", color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text("Dengarkan musik
kapan saja.", fontSize = 25.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold)
                                Text("Putar koleksi audio milikmu dengan background playback.", color = Muted)
                                Button(onClick = { tab = 1 }, colors = ButtonDefaults.buttonColors(containerColor = Accent)) { Text("Mulai dengarkan") }
                            }
                        }
                    }
                    item { SponsorCard(sponsorTitle, sponsorText) }
                    item { Text("PINTASAN", color = Muted, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                    item { ActionCard("Pilih file musik", "Putar MP3 dari penyimpanan HP", Icons.Default.LibraryMusic) { audioPicker.launch(arrayOf("audio/*")) } }
                    item { ActionCard("Cari di YouTube", "Buka pencarian melalui aplikasi atau situs YouTube", Icons.Default.YouTube) { tab = 2 } }
                }
                1 -> {
                    item { Text("MUSIK LOKAL", fontSize = 22.sp, fontWeight = FontWeight.Bold) }
                    item { Text("Pilih MP3 atau audio yang kamu miliki atau berlisensi. Audio dapat terus diputar saat aplikasi berada di latar belakang.", color = Muted) }
                    item { ActionCard("Pilih file audio", "MP3, M4A, WAV, dan format yang didukung Android", Icons.Default.FolderOpen) { audioPicker.launch(arrayOf("audio/*")) } }
                    item { Text("Pemutaran berjalan melalui notifikasi media Android. Gunakan kontrol notifikasi atau layar kunci.", color = Muted) }
                }
                2 -> {
                    item { Text("YOUTUBE", fontSize = 22.sp, fontWeight = FontWeight.Bold) }
                    item { Text("Cari video melalui YouTube resmi. Pemutaran video dan iklan mengikuti aturan serta fitur YouTube.", color = Muted) }
                    item {
                        OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
                            label = { Text("Cari video atau musik") }, singleLine = true,
                            trailingIcon = { IconButton(onClick = { if (query.isNotBlank()) onOpenYoutube(query) }) { Icon(Icons.Default.Search, null) } })
                    }
                    item { Button(onClick = { if (query.isNotBlank()) onOpenYoutube(query) }, modifier = Modifier.fillMaxWidth()) { Text("Cari di YouTube") } }
                    item { Text("Catatan: aplikasi ini tidak mengunduh video, memblokir iklan, atau mengakali batasan background playback YouTube.", color = Muted, fontSize = 12.sp) }
                }
                3 -> {
                    item { Text("OWNER PANEL", fontSize = 22.sp, fontWeight = FontWeight.Bold) }
                    item { Text("Pengaturan sponsor manual tersimpan di perangkat ini. Untuk mengelola sponsor dari jarak jauh atau menerima pembayaran, dibutuhkan backend dan integrasi pembayaran.", color = Muted) }
                    item {
                        OutlinedTextField(value = sponsorTitle, onValueChange = { sponsorTitle = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Judul sponsor") })
                    }
                    item {
                        OutlinedTextField(value = sponsorText, onValueChange = { sponsorText = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Deskripsi sponsor") })
                    }
                    item { Button(onClick = { showAdmin = true }, modifier = Modifier.fillMaxWidth()) { Text("Tampilkan pratinjau sponsor") } }
                    if (showAdmin) item { SponsorCard(sponsorTitle, sponsorText) }
                    item { Text("Keamanan: panel contoh ini belum memakai login owner. Jangan publikasikan sebagai sistem admin produksi sebelum menambahkan autentikasi.", color = Muted, fontSize = 12.sp) }
                }
            }
        }
    }
}

@Composable
private fun SponsorCard(title: String, description: String) {
    Surface(color = Color(0xFF211B35), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("SPONSOR", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                Text("• Iklan dari owner", color = Muted, fontSize = 10.sp)
            }
            Text(title, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text(description, color = Muted, fontSize = 13.sp)
        }
    }
}

@Composable
private fun ActionCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Surface(color = Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Accent, modifier = Modifier.size(27.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = Muted, fontSize = 12.sp)
            }
            Icon(Icons.Default.ChevronRight, null, tint = Muted)
        }
    }
}
