package com.cutetool.cutestore.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.NotificationsPaused
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.cutetool.cutestore.data.model.CatalogSources
import com.cutetool.cutestore.data.prefs.AppPreferences
import com.cutetool.cutestore.ui.components.SourceBadge
import com.cutetool.cutestore.viewmodel.StoreViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourcesSettingsScreen(
    viewModel: StoreViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val showRuStore by AppPreferences.showRuStoreSource
    val showFdroid by AppPreferences.showFdroidSource
    val showCuteTool by AppPreferences.showCuteToolSource
    val dismissedUntil by AppPreferences.keepAndroidBannerDismissedUntil
    var externalUrl by remember { mutableStateOf(AppPreferences.externalCatalogUrl.value) }
    var savedHint by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Источники каталога") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Что показывать в каталоге",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            SourceToggleCard(
                source = CatalogSources.RUSTORE,
                subtitle = "Официальный каталог RuStore",
                checked = showRuStore
            ) { checked ->
                AppPreferences.setSourceEnabled(context, CatalogSources.RUSTORE, checked)
                viewModel.reloadAllData()
            }
            SourceToggleCard(
                source = CatalogSources.FDROID,
                subtitle = "Свободные приложения с открытым исходным кодом",
                checked = showFdroid
            ) { checked ->
                AppPreferences.setSourceEnabled(context, CatalogSources.FDROID, checked)
                viewModel.reloadAllData()
            }
            SourceToggleCard(
                source = CatalogSources.CUTETOOL,
                subtitle = "Приложения CuteTool: Swemory, Местячковое, VistaK",
                checked = showCuteTool
            ) { checked ->
                AppPreferences.setSourceEnabled(context, CatalogSources.CUTETOOL, checked)
                viewModel.reloadAllData()
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Внешний каталог",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Необязательный JSON-эндпоинт для собственных разработчиков и приложений. Если сервер недоступен, CuteStore покажет последнюю сохранённую копию.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = externalUrl,
                        onValueChange = {
                            externalUrl = it
                            savedHint = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("URL JSON-каталога") },
                        placeholder = { Text(AppPreferences.DEFAULT_EXTERNAL_CATALOG_URL) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            imeAction = ImeAction.Done
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                AppPreferences.setExternalCatalogUrl(context, externalUrl.trim())
                                savedHint = true
                                viewModel.reloadAllData()
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Сохранить")
                        }
                        FilledTonalButton(
                            onClick = {
                                AppPreferences.setExternalCatalogUrl(
                                    context,
                                    AppPreferences.DEFAULT_EXTERNAL_CATALOG_URL
                                )
                                externalUrl = AppPreferences.DEFAULT_EXTERNAL_CATALOG_URL
                                savedHint = true
                                viewModel.reloadAllData()
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("По умолчанию")
                        }
                    }
                    if (savedHint) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Сохранено. Каталог обновится автоматически.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Напоминание",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsPaused,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Баннер о 1 января",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (dismissedUntil > System.currentTimeMillis()) {
                                "Скрыт на неделю"
                            } else {
                                "Показывается не больше двух раз за ленту"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilledTonalIconButton(
                        onClick = { AppPreferences.resetKeepAndroidBanner(context) }
                    ) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = "Показать снова")
                    }
                }
            }
        }
    }
}

@Composable
private fun SourceToggleCard(
    source: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SourceBadge(source = source)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = source,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}
