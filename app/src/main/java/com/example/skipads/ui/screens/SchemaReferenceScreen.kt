package com.example.skipads.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skipads.R
import com.example.skipads.core.Presets
import com.example.skipads.ui.components.MonoCodePill
import com.example.skipads.ui.components.SkipAdsCard
import com.example.skipads.ui.theme.JetBrainsMono
import com.example.skipads.ui.theme.Slate100
import com.example.skipads.ui.theme.Slate200
import com.example.skipads.ui.theme.Slate500
import com.example.skipads.ui.theme.Slate600
import com.example.skipads.ui.theme.Slate900
import com.example.skipads.ui.theme.Slate950

private data class SchemaFieldRow(
    val field: String,
    val type: String,
    val description: String,
)

private val RootFields = listOf(
    SchemaFieldRow("package", "String", "Obligatorio. Nombre del paquete de la app Android."),
    SchemaFieldRow("rule", "String", "Obligatorio. Puede ser default o custom."),
    SchemaFieldRow("custom_rules", "Array", "Obligatorio cuando rule es custom."),
)

private val CustomRuleFields = listOf(
    SchemaFieldRow("keyword", "String", "Opcional. Subcadena del texto del nodo. Por defecto: 跳过."),
    SchemaFieldRow("class", "String", "Opcional. Filtro por clase Activity o Dialog. Vacío coincide con cualquiera."),
    SchemaFieldRow(
        "action",
        "String",
        "Opcional. click (clic o toque en el centro) o back (botón Atrás global). Por defecto: click.",
    ),
)

@Composable
fun SchemaReferenceScreen(
    onCopiedExample: () -> Unit,
    modifier: Modifier = Modifier,
) {
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 840.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SkipAdsCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(20.dp),
            ) {
                Text(
                    text = stringResource(R.string.schema_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = Slate900,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "La regla por defecto busca",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate600,
                    )
                    MonoCodePill(text = "跳过")
                    Text(
                        text = "con",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate600,
                    )
                    MonoCodePill(text = "click")
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "SkipAds lee un arreglo JSON de objetos de regla por paquete. Cada elemento apunta a un paquete Android usando la regla integrada por defecto o una lista de reglas personalizadas.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate600,
                )
                Spacer(modifier = Modifier.height(16.dp))
                SchemaTable(rows = RootFields)
            }

            SkipAdsCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(20.dp),
            ) {
                Text(
                    text = stringResource(R.string.schema_custom_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = Slate900,
                )
                Spacer(modifier = Modifier.height(12.dp))
                SchemaTable(rows = CustomRuleFields)

                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.schema_example_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = Slate900,
                    )
                    TextButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(Presets.SCHEMA_EXAMPLE_JSON))
                            onCopiedExample()
                        },
                        colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
                            contentColor = Slate600,
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("schema_copy_example_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_copy_json),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Slate950,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = Presets.SCHEMA_EXAMPLE_JSON,
                        fontFamily = JetBrainsMono,
                        fontSize = 12.sp,
                        lineHeight = 19.sp,
                        color = Slate200,
                        modifier = Modifier
                            .horizontalScroll(rememberScrollState())
                            .padding(16.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SchemaTable(rows: List<SchemaFieldRow>) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.schema_col_field),
                style = MaterialTheme.typography.labelMedium,
                color = Slate500,
                modifier = Modifier.weight(1.1f),
            )
            Text(
                text = stringResource(R.string.schema_col_type),
                style = MaterialTheme.typography.labelMedium,
                color = Slate500,
                modifier = Modifier.weight(0.7f),
            )
            Text(
                text = stringResource(R.string.schema_col_desc),
                style = MaterialTheme.typography.labelMedium,
                color = Slate500,
                modifier = Modifier.weight(2f),
            )
        }
        HorizontalDivider(color = Slate200)
        rows.forEachIndexed { idx, row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = row.field,
                    fontFamily = JetBrainsMono,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Slate900,
                    modifier = Modifier.weight(1.1f),
                )
                Text(
                    text = row.type,
                    fontFamily = JetBrainsMono,
                    fontSize = 12.sp,
                    color = Slate600,
                    modifier = Modifier.weight(0.7f),
                )
                Text(
                    text = row.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate600,
                    modifier = Modifier.weight(2f),
                )
            }
            if (idx < rows.lastIndex) {
                HorizontalDivider(color = Slate100)
            }
        }
    }
}
