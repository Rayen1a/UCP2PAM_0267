package com.example.ternakku.local.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ternakku.viewmodel.KatalogViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormKatalogScreen(
    hewanId: Int?, // null = mode Tambah, tidak null = mode Edit
    katalogViewModel: KatalogViewModel,
    onNavigateBack: () -> Unit,
    onSessionExpired: () -> Unit
) {
    val isEditMode = hewanId != null
    val uiState by katalogViewModel.uiState.collectAsState()

    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var tanggalLahir by remember { mutableStateOf("") }
    var hargaText by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("tersedia") }
    var validationError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(hewanId) {
        if (hewanId != null) {
            katalogViewModel.loadHewanDetail(hewanId)
        }
    }

    LaunchedEffect(uiState.selectedHewan) {
        if (isEditMode && uiState.selectedHewan != null) {
            val hewan = uiState.selectedHewan!!
            nama = hewan.nama
            jenis = hewan.jenis
            tanggalLahir = hewan.tanggalLahir ?: ""
            hargaText = hewan.harga.toString()
            status = hewan.status
        }
    }

    LaunchedEffect(uiState.actionSuccessMessage) {
        if (uiState.actionSuccessMessage != null) {
            katalogViewModel.clearMessages()
            onNavigateBack()
        }
    }

    LaunchedEffect(uiState.isUnauthorized) {
        if (uiState.isUnauthorized) {
            onSessionExpired()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Edit Data Ternak" else "Tambah Data Ternak") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = nama,
                onValueChange = { nama = it },
                label = { Text("Nama Hewan *") },
                placeholder = { Text("Contoh: Sapi Limousin A1") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = jenis,
                onValueChange = { jenis = it },
                label = { Text("Jenis Ternak *") },
                placeholder = { Text("Contoh: Sapi, Kambing, Domba") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = tanggalLahir,
                onValueChange = { tanggalLahir = it },
                label = { Text("Tanggal Lahir (YYYY-MM-DD)") },
                placeholder = { Text("Contoh: 2025-08-17") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = hargaText,
                onValueChange = { input -> hargaText = input.filter { it.isDigit() } },
                label = { Text("Harga (Rp) *") },
                placeholder = { Text("Contoh: 25000000") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Status Ketersediaan",
                style = MaterialTheme.typography.labelLarge
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                listOf("tersedia", "terjual").forEach { option ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = status == option,
                            onClick = { status = option }
                        )
                        Text(text = option.replaceFirstChar { it.uppercase() })
                    }
                }
            }

            val displayedError = validationError ?: uiState.errorMessage
            if (displayedError != null) {
                Text(
                    text = displayedError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val harga = hargaText.toIntOrNull()
                    if (nama.isBlank() || jenis.isBlank() || harga == null) {
                        validationError = "Nama, jenis, dan harga wajib diisi dengan benar"
                    } else {
                        validationError = null
                        if (isEditMode) {
                            katalogViewModel.updateHewan(hewanId!!, nama, jenis, tanggalLahir, harga, status)
                        } else {
                            katalogViewModel.createHewan(nama, jenis, tanggalLahir, harga, status)
                        }
                    }
                },
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(if (isEditMode) "Simpan Perubahan" else "Simpan Data")
                }
            }
        }
    }
}