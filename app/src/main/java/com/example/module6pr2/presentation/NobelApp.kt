package com.example.module6pr2.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.module6pr2.domain.model.LaureateDetail
import com.example.module6pr2.domain.model.LaureateSummary
import com.example.module6pr2.domain.model.NobelCategory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NobelApp(
    uiState: NobelUiState,
    onYearChanged: (String) -> Unit,
    onCategorySelected: (NobelCategory) -> Unit,
    onApplyFilters: () -> Unit,
    onResetFilters: () -> Unit,
    onOpenDetail: (LaureateSummary) -> Unit,
    onRetryList: () -> Unit,
    onBack: () -> Unit,
    onRetryDetail: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (uiState.selectedSummary == null) {
                            "Nobel Laureates"
                        } else {
                            "Laureate Details"
                        }
                    )
                }
            )
        }
    ) { innerPadding ->
        if (uiState.selectedSummary == null) {
            LaureatesListScreen(
                uiState = uiState,
                onYearChanged = onYearChanged,
                onCategorySelected = onCategorySelected,
                onApplyFilters = onApplyFilters,
                onResetFilters = onResetFilters,
                onOpenDetail = onOpenDetail,
                onRetryList = onRetryList,
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            LaureateDetailScreen(
                summary = uiState.selectedSummary,
                detail = uiState.detail,
                isLoading = uiState.isDetailLoading,
                error = uiState.detailError,
                onBack = onBack,
                onRetry = onRetryDetail,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun LaureatesListScreen(
    uiState: NobelUiState,
    onYearChanged: (String) -> Unit,
    onCategorySelected: (NobelCategory) -> Unit,
    onApplyFilters: () -> Unit,
    onResetFilters: () -> Unit,
    onOpenDetail: (LaureateSummary) -> Unit,
    onRetryList: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        FilterSection(
            yearInput = uiState.yearInput,
            selectedCategory = uiState.selectedCategory,
            onYearChanged = onYearChanged,
            onCategorySelected = onCategorySelected,
            onApplyFilters = onApplyFilters,
            onResetFilters = onResetFilters
        )
        Spacer(modifier = Modifier.height(16.dp))

        when {
            uiState.isListLoading -> LoadingState(modifier = Modifier.weight(1f))
            uiState.listError != null -> ErrorState(
                message = uiState.listError,
                onRetry = onRetryList,
                modifier = Modifier.weight(1f)
            )
            uiState.laureates.isEmpty() -> EmptyState(modifier = Modifier.weight(1f))
            else -> LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.laureates, key = { "${it.id}_${it.awardYear}_${it.categoryLabel}" }) { item ->
                    LaureateCard(
                        item = item,
                        onClick = { onOpenDetail(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterSection(
    yearInput: String,
    selectedCategory: NobelCategory,
    onYearChanged: (String) -> Unit,
    onCategorySelected: (NobelCategory) -> Unit,
    onApplyFilters: () -> Unit,
    onResetFilters: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Filters",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            OutlinedTextField(
                value = yearInput,
                onValueChange = { onYearChanged(it.filter(Char::isDigit)) },
                label = { Text("Year") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Box {
                OutlinedButton(
                    onClick = { expanded = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(selectedCategory.title)
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    NobelCategory.entries.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(category.title) },
                            onClick = {
                                expanded = false
                                onCategorySelected(category)
                            }
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onApplyFilters,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Apply")
                }
                OutlinedButton(
                    onClick = onResetFilters,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Reset")
                }
            }
        }
    }
}

@Composable
private fun LaureateCard(
    item: LaureateSummary,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "${item.awardYear} • ${item.categoryLabel}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = item.fullName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = item.shortMotivation,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LaureateDetailScreen(
    summary: LaureateSummary,
    detail: LaureateDetail?,
    isLoading: Boolean,
    error: String?,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        isLoading -> LoadingState(modifier = modifier.fillMaxSize())
        error != null -> ErrorState(
            message = error,
            onRetry = onRetry,
            modifier = modifier.fillMaxSize()
        )
        detail != null -> DetailContent(
            summary = summary,
            detail = detail,
            onBack = onBack,
            modifier = modifier
        )
    }
}

@Composable
private fun DetailContent(
    summary: LaureateSummary,
    detail: LaureateDetail,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Button(onClick = onBack) {
            Text("Back")
        }
        PhotoPlaceholder(name = detail.fullName)
        DetailSection("Full name", detail.fullName)
        DetailSection("Year", detail.awardYear)
        DetailSection("Category", detail.categoryLabel)
        DetailSection(
            "Motivation",
            detail.motivation.ifBlank { summary.motivation }
        )
        DetailSection("Birth country", detail.birthCountry ?: "No data")
        DetailSection("Birth place", detail.birthPlace ?: "No data")
        if (detail.referenceUrl != null) {
            TextButton(onClick = { uriHandler.openUri(detail.referenceUrl) }) {
                Text("Open reference")
            }
        }
    }
}

@Composable
private fun PhotoPlaceholder(name: String) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = name.firstOrNull()?.uppercase() ?: "?",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = "Photo is not available in the API response",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
private fun DetailSection(
    title: String,
    value: String
) {
    Card(
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
private fun LoadingState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge
            )
            Button(onClick = onRetry) {
                Text("Retry")
            }
        }
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "No laureates found for the selected filters.",
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
