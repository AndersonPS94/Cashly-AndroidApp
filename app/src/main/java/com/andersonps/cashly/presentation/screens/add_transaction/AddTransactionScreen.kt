package com.andersonps.cashly.presentation.screens.add_transaction

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import java.io.File
import java.io.FileOutputStream
import android.content.Context
import com.andersonps.cashly.R
import com.andersonps.cashly.domain.model.Category
import com.andersonps.cashly.domain.model.RecurrenceInterval
import com.andersonps.cashly.domain.model.supportedCurrencies
import com.andersonps.cashly.presentation.components.DesignCategoryItem
import com.andersonps.cashly.presentation.components.DesignSegmentedToggle
import com.andersonps.cashly.presentation.components.IconMapper
import com.andersonps.cashly.presentation.theme.LocalCurrencyCode
import com.andersonps.cashly.presentation.theme.LocalIsDark
import com.andersonps.cashly.presentation.util.SoundEffectHelper
import com.andersonps.cashly.presentation.util.hapticClickable
import com.andersonps.cashly.presentation.util.bounceClick

import java.time.format.DateTimeFormatter
import java.util.Locale
import java.time.ZoneId
import java.time.Instant
import java.time.LocalDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    onNavigateBack: () -> Unit,
    viewModel: AddTransactionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    val haptic = LocalHapticFeedback.current
    val isDark = LocalIsDark.current
    val context = LocalContext.current
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMMM dd, yyyy", Locale.getDefault()) }
    val snackbarHostState = remember { SnackbarHostState() }

    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it.asString(context))
        }
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val path = saveFileToInternalStorage(context, it)
            viewModel.onAttachmentChange(path)
        }
    }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            onNavigateBack()
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = uiState.date.atZone(ZoneId.of("UTC")).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                Button(
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            val date = LocalDateTime.ofInstant(Instant.ofEpochMilli(it), ZoneId.systemDefault())
                            viewModel.onDateChange(date)
                        }
                        showDatePicker = false
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(stringResource(android.R.string.ok), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(android.R.string.cancel), fontWeight = FontWeight.Medium)
                }
            },
            shape = RoundedCornerShape(24.dp),
            colors = DatePickerDefaults.colors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
        ) {
            DatePicker(state = datePickerState)
        }
    }

    val currencyCode = LocalCurrencyCode.current
    val currencySymbol = remember(currencyCode) {
        supportedCurrencies.find { it.code == currencyCode }?.symbol ?: "$"
    }

    Scaffold(
        containerColor = if (isDark) Color(0xFF121212) else Color(0xFFF8F9FA),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        stringResource(R.string.add_transaction),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color.White else Color(0xFF1B5E20)
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        SoundEffectHelper.playClick(context)
                        onNavigateBack()
                    }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack, 
                            contentDescription = stringResource(R.string.back),
                            tint = if (isDark) Color.White else Color.Black
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.amount_label),
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )
            
            // Centered Large Amount Display
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        currencySymbol, 
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 56.sp,
                            color = when {
                                uiState.amountError != null -> MaterialTheme.colorScheme.error
                                isDark -> Color(0xFF2ECC71)
                                else -> Color(0xFF1B5E20)
                            }
                        )
                    )
                    BasicTextField(
                        value = uiState.amount,
                        onValueChange = viewModel::onAmountChange,
                        textStyle = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 56.sp,
                            color = when {
                                uiState.amountError != null -> MaterialTheme.colorScheme.error
                                isDark -> Color(0xFF2ECC71)
                                else -> Color(0xFF1B5E20)
                            },
                            textAlign = TextAlign.Start
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        cursorBrush = SolidColor(if (isDark) Color(0xFF2ECC71) else Color(0xFF1B5E20)),
                        modifier = Modifier.width(IntrinsicSize.Min).padding(start = 4.dp),
                        decorationBox = { innerTextField ->
                            if (uiState.amount.isEmpty()) {
                                Text(
                                    "0.00",
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontWeight = FontWeight.Black,
                                        fontSize = 56.sp,
                                        color = Color.Gray.copy(alpha = 0.3f)
                                    )
                                )
                            }
                            innerTextField()
                        }
                    )
                }
                val amountError = uiState.amountError
                if (amountError != null) {
                    Text(
                        text = stringResource(amountError),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            DesignSegmentedToggle(
                selectedType = uiState.type,
                onTypeSelected = viewModel::onTypeChange
            )

            Spacer(modifier = Modifier.height(32.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.category_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(uiState.categories) { category ->
                        DesignCategoryItem(
                            modifier = Modifier.bounceClick(),
                            category = category,
                            isSelected = uiState.selectedCategory?.id == category.id,
                            onClick = { viewModel.onCategorySelected(category) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Recurrence Toggle
            Surface(
                color = if (isDark) Color(0xFF1E1E1E) else Color.White,
                shape = RoundedCornerShape(16.dp),
                shadowElevation = if (isDark) 0.dp else 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.Gray)
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = stringResource(R.string.recurring_transaction),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = uiState.isRecurring,
                            onCheckedChange = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                SoundEffectHelper.playToggle(context)
                                viewModel.onRecurrenceChange(it)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = if (isDark) Color(0xFF2ECC71) else Color(0xFF1B5E20),
                                checkedTrackColor = (if (isDark) Color(0xFF2ECC71) else Color(0xFF1B5E20)).copy(alpha = 0.5f)
                            )
                        )
                    }
                    if (uiState.isRecurring) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RecurrenceInterval.entries.filter { it != RecurrenceInterval.NONE }.forEach { interval ->
                                val label = when (interval) {
                                    RecurrenceInterval.DAILY -> stringResource(R.string.daily)
                                    RecurrenceInterval.WEEKLY -> stringResource(R.string.weekly)
                                    RecurrenceInterval.MONTHLY -> stringResource(R.string.monthly)
                                    RecurrenceInterval.YEARLY -> stringResource(R.string.yearly)
                                    else -> ""
                                }
                                FilterChip(
                                    selected = uiState.recurrenceInterval == interval,
                                    onClick = { 
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        SoundEffectHelper.playClick(context)
                                        viewModel.onIntervalChange(interval) 
                                    },
                                    label = { 
                                        Text(
                                            text = label,
                                            maxLines = 1,
                                            softWrap = false
                                        ) 
                                    },
                                    shape = CircleShape,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = if (isDark) Color(0xFF2ECC71).copy(alpha = 0.2f) else Color(0xFF1B5E20).copy(alpha = 0.1f),
                                        selectedLabelColor = if (isDark) Color(0xFF2ECC71) else Color(0xFF1B5E20),
                                        selectedLeadingIconColor = if (isDark) Color(0xFF2ECC71) else Color(0xFF1B5E20)
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = uiState.recurrenceInterval == interval,
                                        borderColor = Color.Gray.copy(alpha = 0.2f),
                                        selectedBorderColor = if (isDark) Color(0xFF2ECC71) else Color(0xFF1B5E20)
                                    )
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Form Card
            Surface(
                color = if (isDark) Color(0xFF1E1E1E) else Color.White,
                shape = RoundedCornerShape(16.dp),
                shadowElevation = if (isDark) 0.dp else 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    FormItem(
                        icon = Icons.Default.Edit,
                        label = stringResource(R.string.title_label),
                        value = uiState.title,
                        placeholder = stringResource(R.string.title_placeholder),
                        onValueChange = viewModel::onTitleChange,
                        isError = uiState.titleError != null,
                        errorText = uiState.titleError?.let { stringResource(it) }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp), 
                        color = if (isDark) Color(0xFF2A2A2A) else Color(0xFFF5F5F5)
                    )
                    Box(modifier = Modifier.hapticClickable {
                        SoundEffectHelper.playClick(context)
                        showDatePicker = true 
                    }) {
                        FormItem(
                            icon = Icons.Default.DateRange,
                            label = stringResource(R.string.date_label),
                            value = uiState.date.format(dateFormatter), 
                            placeholder = "",
                            onValueChange = {},
                            enabled = false
                        )
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp), 
                        color = if (isDark) Color(0xFF2A2A2A) else Color(0xFFF5F5F5)
                    )
                    FormItem(
                        icon = Icons.AutoMirrored.Filled.Notes,
                        label = stringResource(R.string.note_label),
                        value = uiState.note,
                        placeholder = stringResource(R.string.note_placeholder),
                        onValueChange = viewModel::onNoteChange
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp), 
                        color = if (isDark) Color(0xFF2A2A2A) else Color(0xFFF5F5F5)
                    )
                    AttachmentItem(
                        path = uiState.attachmentPath,
                        onAddClick = { filePickerLauncher.launch("*/*") },
                        onRemoveClick = { viewModel.onAttachmentChange(null) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.CheckCircle, 
                    contentDescription = null, 
                    tint = if (isDark) Color(0xFF2ECC71) else Color(0xFF2E7D32),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.sync_active),
                    color = if (isDark) Color(0xFF2ECC71) else Color(0xFF2E7D32),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    SoundEffectHelper.playClick(context)
                    viewModel.saveTransaction()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .bounceClick(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) Color(0xFF2ECC71) else Color(0xFF1B5E20),
                    contentColor = if (isDark) Color.Black else Color.White
                ),
                enabled = !uiState.isSaving
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(
                        color = if (isDark) Color.Black else Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Text(
                        stringResource(R.string.save_transaction), 
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun FormItem(
    icon: ImageVector,
    label: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    isError: Boolean = false,
    errorText: String? = null,
    enabled: Boolean = true
) {
    val isDark = LocalIsDark.current
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            icon, 
            contentDescription = null, 
            tint = if (isError) MaterialTheme.colorScheme.error else Color.Gray, 
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (isError) MaterialTheme.colorScheme.error else Color.Gray.copy(alpha = 0.6f),
                fontWeight = FontWeight.Bold
            )
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = when {
                        isError -> MaterialTheme.colorScheme.error
                        isDark -> Color.White
                        else -> Color.Black
                    }
                ),
                cursorBrush = SolidColor(if (isDark) Color(0xFF2ECC71) else Color(0xFF1B5E20)),
                decorationBox = { innerTextField ->
                    if (value.isEmpty()) {
                        Text(placeholder, color = Color.Gray.copy(alpha = 0.4f))
                    }
                    innerTextField()
                }
            )
            if (isError && errorText != null) {
                Text(
                    text = errorText,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
fun AttachmentItem(
    path: String?,
    onAddClick: () -> Unit,
    onRemoveClick: () -> Unit
) {
    val isDark = LocalIsDark.current
    val haptic = LocalHapticFeedback.current
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            Icons.Default.AttachFile, 
            contentDescription = null, 
            tint = Color.Gray, 
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = stringResource(R.string.attachment_label),
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray.copy(alpha = 0.6f),
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            if (path == null) {
                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onAddClick()
                    },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.add_attachment))
                }
            } else {
                val fileName = path.substringAfterLast("/")
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.attachment_added, fileName),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isDark) Color.White else Color.Black,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onRemoveClick()
                    }) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.remove_attachment), tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

private fun saveFileToInternalStorage(context: Context, uri: Uri): String? {
    return try {
        val fileName = getFileName(context, uri) ?: "attachment_${System.currentTimeMillis()}"
        val inputStream = context.contentResolver.openInputStream(uri)
        val file = File(context.filesDir, fileName)
        val outputStream = FileOutputStream(file)
        inputStream?.copyTo(outputStream)
        inputStream?.close()
        outputStream.close()
        file.absolutePath
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

private fun getFileName(context: Context, uri: Uri): String? {
    var result: String? = null
    if (uri.scheme == "content") {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        try {
            if (cursor != null && cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index != -1) {
                    result = cursor.getString(index)
                }
            }
        } finally {
            cursor?.close()
        }
    }
    if (result == null) {
        result = uri.path
        val cut = result?.lastIndexOf('/') ?: -1
        if (cut != -1) {
            result = result?.substring(cut + 1)
        }
    }
    return result
}
