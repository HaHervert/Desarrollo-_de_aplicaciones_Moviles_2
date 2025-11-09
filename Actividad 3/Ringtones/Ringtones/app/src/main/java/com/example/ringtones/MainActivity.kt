package com.example.ringtones

import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.example.ringtones.ui.theme.RingtonesTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

data class Ringtone(val name: String, val resourceId: Int)

class MainActivity : ComponentActivity() {

    private var mediaPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RingtonesTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val ringtones = listOf(
                        Ringtone("Bolsillo", R.raw.bolsillo),
                        Ringtone("Campana", R.raw.campana),
                        Ringtone("Mario", R.raw.mario),
                        Ringtone("Mensaje", R.raw.mensaje),
                        Ringtone("Mision", R.raw.mision),
                        Ringtone("Notificacion", R.raw.notificacion),
                        Ringtone("Pacman", R.raw.pacman),
                        Ringtone("Pato", R.raw.pato),
                        Ringtone("Tuberia", R.raw.tuberia),
                        Ringtone("Vida", R.raw.vida)
                    )

                    var showDialog by remember { mutableStateOf(false) }

                    Box(modifier = Modifier.fillMaxSize()) {
                        RingtoneGallery(
                            ringtones = ringtones,
                            onPlayClick = { resourceId ->
                                mediaPlayer?.release()
                                mediaPlayer = null
                                mediaPlayer = MediaPlayer.create(this@MainActivity, resourceId)
                                mediaPlayer?.start()

                                mediaPlayer?.setOnCompletionListener { mp ->
                                    mp.release()
                                    mediaPlayer = null
                                }
                            },
                            onShareClick = { resourceId ->
                                shareRingtone(resourceId)
                                showDialog = true
                            }
                        )

                        if (showDialog) {
                            AlertDialog(
                                onDismissRequest = {
                                    showDialog = false
                                },
                                title = { Text("¡FELICIDADES!") },
                                text = { Text("Has ganado un punto.") },
                                confirmButton = {
                                    TextButton(
                                        onClick = {
                                            showDialog = false
                                        }
                                    ) {
                                        Text("ACEPTAR")
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    private fun shareRingtone(resourceId: Int) {
        val packageName = this.packageName
        val audioUri = Uri.parse("android.resource://$packageName/$resourceId")

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "audio/mp3"
            putExtra(Intent.EXTRA_STREAM, audioUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        startActivity(Intent.createChooser(shareIntent, "Compartir Ringtone con..."))
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}

@Composable
fun RingtoneGallery(
    ringtones: List<Ringtone>,
    onPlayClick: (Int) -> Unit,
    onShareClick: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Galería de Ringtones",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        LazyColumn {
            items(ringtones) { ringtone ->
                RingtoneItem(
                    ringtone = ringtone,
                    onPlayClick = onPlayClick,
                    onShareClick = onShareClick
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun RingtoneItem(
    ringtone: Ringtone,
    onPlayClick: (Int) -> Unit,
    onShareClick: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = ringtone.name,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .weight(1f)
                .alignByBaseline()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { onPlayClick(ringtone.resourceId) }) {
                Text("Reproducir")
            }
            Button(onClick = { onShareClick(ringtone.resourceId) }) {
                Text("Compartir")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RingtoneGalleryPreview() {
    RingtonesTheme {
        val previewRingtones = listOf(
            Ringtone("Audio de Prueba 1", R.raw.bolsillo),
            Ringtone("Audio de Prueba 2", R.raw.campana),
            Ringtone("Audio de Prueba 3", R.raw.mario)
        )
        RingtoneGallery(ringtones = previewRingtones, onPlayClick = {}, onShareClick = {})
    }
}