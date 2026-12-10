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
    hewanId: Int?,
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

    var namaTouched by remember { mutableStateOf(false) }
    var jenisTouched by remember { mutableStateOf(false) }
    var tanggalTouched by remember { mutableStateOf(false) }
    var hargaTouched by remember { mutableStateOf(false) }

    val lettersOnlyRegex = Regex("""^[a-zA-Z\s]+$""")
    val dateRegex = Regex("""^\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\d|3[01])$""")

    val trimmedNama = nama.trim()
    val trimmedJenis = jenis.trim()

    val isNamaValid = trimmedNama.length >= 2 && trimmedNama.matches(lettersOnlyRegex)
    val isJenisValid = trimmedJenis.length >= 2 && trimmedJenis.matches(lettersOnlyRegex)
    val isTanggalValid = tanggalLahir.trim().matches(dateRegex)
    val hargaInt = hargaText.toIntOrNull()
    val isHargaValid = hargaInt != null && hargaInt > 0

    val isFormValid = isNamaValid && isJenisValid && isTanggalValid && isHargaValid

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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = nama,
                onValueChange = { input ->
                    // Hanya menerima huruf dan spasi (angka & simbol otomatis ditolak)
                    nama = input.filter { it.isLetter() || it == ' ' }
                    namaTouched = true
                },
                label = { Text("Nama Hewan *") },
                placeholder = { Text("Contoh: Sapi Limousin") },
                isError = namaTouched && !isNamaValid,
                supportingText = {
                    if (namaTouched && !isNamaValid) {
                        Text("Nama hewan hanya boleh berisi huruf (minimal 2 huruf, tanpa angka)")
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = jenis,
                onValueChange = { input ->
                    // Hanya menerima huruf dan spasi (angka & simbol otomatis ditolak)
                    jenis = input.filter { it.isLetter() || it == ' ' }
                    jenisTouched = true
                },
                label = { Text("Jenis Ternak *") },
                placeholder = { Text("Contoh: Sapi, Kambing, Domba") },
                isError = jenisTouched && !isJenisValid,
                supportingText = {
                    if (jenisTouched && !isJenisValid) {
                        Text("Jenis ternak hanya boleh berisi huruf (minimal 2 huruf, tanpa angka)")
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = tanggalLahir,
                onValueChange = {
                    tanggalLahir = it
                    tanggalTouched = true
                },
                label = { Text("Tanggal Lahir (YYYY-MM-DD) *") },
                placeholder = { Text("Contoh: 2025-08-17") },
                isError = tanggalTouched && !isTanggalValid,
                supportingText = {
                    if (tanggalTouched && !isTanggalValid) {
                        Text("Format tanggal wajib YYYY-MM-DD (contoh: 2025-08-17)")
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = hargaText,
                onValueChange = { input ->
                    hargaText = input.filter { it.isDigit() }
                    hargaTouched = true
                },
                label = { Text("Harga (Rp) *") },
                placeholder = { Text("Contoh: 25000000") },
                isError = hargaTouched && !isHargaValid,
                supportingText = {
                    if (hargaTouched && !isHargaValid) {
                        Text("Harga wajib diisi dengan angka lebih dari 0")
                    }
                },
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

            if (uiState.errorMessage != null) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = uiState.errorMessage!!,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (isFormValid) {
                        if (isEditMode) {
                            katalogViewModel.updateHewan(hewanId!!, trimmedNama, trimmedJenis, tanggalLahir.trim(), hargaInt!!, status)
                        } else {
                            katalogViewModel.createHewan(trimmedNama, trimmedJenis, tanggalLahir.trim(), hargaInt!!, status)
                        }
                    }
                },
                enabled = isFormValid && !uiState.isLoading,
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