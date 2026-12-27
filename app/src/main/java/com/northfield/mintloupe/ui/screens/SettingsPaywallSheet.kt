package com.northfield.mintloupe.ui.screens

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.mintloupe.BuildConfig
import com.northfield.mintloupe.R
import com.northfield.mintloupe.data.billing.BillingProducts
import com.northfield.mintloupe.ui.MintLoupeUiState
import com.northfield.mintloupe.ui.MintLoupeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsPaywallSheet(
    state: MintLoupeUiState,
    viewModel: MintLoupeViewModel,
    onDismiss: () -> Unit,
) {
    val activity = LocalContext.current as? Activity
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineSmall,
                )
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("btn_close_settings"),
                ) {
                    Text(stringResource(R.string.settings_close))
                }
            }

            // MintLoupe Pro Studio Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.settings_pro_card_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = stringResource(R.string.settings_pro_card_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )

                    val yearlyOffer = state.billing.offers.firstOrNull { it.productId == BillingProducts.PRO_YEARLY }
                    val monthlyOffer = state.billing.offers.firstOrNull { it.productId == BillingProducts.PRO_MONTHLY }
                    val lifetimeOffer = state.billing.offers.firstOrNull { it.productId == BillingProducts.PRO_LIFETIME }

                    Button(
                        onClick = { viewModel.launchBillingPlan(activity, BillingProducts.PRO_YEARLY) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_plan_yearly"),
                    ) {
                        Text(
                            yearlyOffer?.let { "${it.title} — ${it.formattedPrice}" }
                                ?: stringResource(R.string.settings_plan_yearly),
                        )
                    }

                    OutlinedButton(
                        onClick = { viewModel.launchBillingPlan(activity, BillingProducts.PRO_MONTHLY) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_plan_monthly"),
                    ) {
                        Text(
                            monthlyOffer?.let { "${it.title} — ${it.formattedPrice}" }
                                ?: stringResource(R.string.settings_plan_monthly),
                        )
                    }

                    OutlinedButton(
                        onClick = { viewModel.launchBillingPlan(activity, BillingProducts.PRO_LIFETIME) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_plan_lifetime"),
                    ) {
                        Text(
                            lifetimeOffer?.let { "${it.title} — ${it.formattedPrice}" }
                                ?: stringResource(R.string.settings_plan_lifetime),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.settings_billing_status, state.billing.statusMessage),
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(
                            onClick = viewModel::restorePurchases,
                            modifier = Modifier.testTag("btn_restore_purchases"),
                        ) {
                            Text(stringResource(R.string.settings_restore_purchases))
                        }
                    }
                }
            }

            if (BuildConfig.DEBUG) {
                // Debug / Test Pro Preview Switch (disabled in Play release builds)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = stringResource(R.string.settings_debug_pro_preview),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = stringResource(R.string.settings_debug_pro_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = state.billing.debugProPreview,
                        onCheckedChange = viewModel::setDebugProPreview,
                        modifier = Modifier.testTag("switch_debug_pro"),
                    )
                }

                HorizontalDivider()
            }

            // Material You Dynamic Color Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = stringResource(R.string.settings_dynamic_color),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = stringResource(R.string.settings_dynamic_color_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = state.preferences.useDynamicColor,
                    onCheckedChange = viewModel::setDynamicColor,
                    modifier = Modifier.testTag("switch_dynamic_color"),
                )
            }

            HorizontalDivider()

            // Optional Tenant-Isolated Cloud Sync
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.settings_cloud_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                val email = state.cloudAuth.displayEmail
                Text(
                    text = if (email != null) {
                        stringResource(R.string.settings_cloud_signed_in, email)
                    } else {
                        stringResource(R.string.settings_cloud_signed_out)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (email == null) {
                    OutlinedButton(
                        onClick = { viewModel.signInWithGoogle(activity) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_google_signin"),
                    ) {
                        Text(stringResource(R.string.settings_cloud_signin_btn))
                    }
                } else {
                    OutlinedButton(
                        onClick = viewModel::signOutCloud,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_google_signout"),
                    ) {
                        Text(stringResource(R.string.settings_cloud_signout_btn))
                    }
                }
            }

            Text(
                text = stringResource(R.string.settings_privacy_note),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}
