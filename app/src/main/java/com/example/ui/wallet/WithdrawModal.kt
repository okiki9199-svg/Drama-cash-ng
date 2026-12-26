package com.example.ui.wallet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WithdrawModal(
    availableBalance: Double,
    onDismiss: () -> Unit,
    onVerifyBank: suspend (String, String) -> Result<String>,
    onConfirmWithdrawal: suspend (Double, String, String, String) -> Result<String>
) {
    var amountText by remember { mutableStateOf("") }
    var selectedBank by remember { mutableStateOf("Opay") }
    var accountNumber by remember { mutableStateOf("") }
    var verifiedName by remember { mutableStateOf<String?>(null) }
    var isVerifying by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    val banks = listOf("Opay", "Moniepoint", "Access Bank", "GTBank", "UBA", "First Bank", "Zenith Bank", "Fidelity Bank", "Kuda Bank")
    val coroutineScope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Withdraw to Bank",
                color = TextWhite,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Available Balance: ₦${String.format("%,.2f", availableBalance)}",
                color = GoldPrimary,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(20.dp))

            // Amount Input
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("Withdrawal Amount (₦)") },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldPrimary,
                    unfocusedBorderColor = SurfaceCard,
                    focusedContainerColor = SurfaceCard,
                    unfocusedContainerColor = SurfaceCard,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Bank Selection
            var expanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = selectedBank,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Select Bank") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = SurfaceCard,
                        focusedContainerColor = SurfaceCard,
                        unfocusedContainerColor = SurfaceCard,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    banks.forEach { bank ->
                        DropdownMenuItem(
                            text = { Text(bank) },
                            onClick = {
                                selectedBank = bank
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Account Number
            OutlinedTextField(
                value = accountNumber,
                onValueChange = {
                    accountNumber = it
                    verifiedName = null
                },
                label = { Text("Account Number (10 digits)") },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldPrimary,
                    unfocusedBorderColor = SurfaceCard,
                    focusedContainerColor = SurfaceCard,
                    unfocusedContainerColor = SurfaceCard,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (verifiedName != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(text = "Verified Account Name:", color = TextGray, fontSize = 12.sp)
                        Text(text = verifiedName!!, color = GoldPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (errorMessage != null) {
                Text(text = errorMessage!!, color = ErrorRed, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (successMessage != null) {
                Text(text = successMessage!!, color = SuccessGreen, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (verifiedName == null) {
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                isVerifying = true
                                errorMessage = null
                                val result = onVerifyBank(selectedBank, accountNumber)
                                isVerifying = false
                                result.onSuccess { verifiedName = it }
                                    .onFailure { errorMessage = it.localizedMessage }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SurfaceCard),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        if (isVerifying) CircularProgressIndicator(color = GoldPrimary, modifier = Modifier.size(24.dp))
                        else Text("Verify Account", color = TextWhite)
                    }
                } else {
                    Button(
                        onClick = {
                            val amt = amountText.toDoubleOrNull() ?: 0.0
                            coroutineScope.launch {
                                isSubmitting = true
                                errorMessage = null
                                val result = onConfirmWithdrawal(amt, selectedBank, accountNumber, verifiedName!!)
                                isSubmitting = false
                                result.onSuccess { ref ->
                                    successMessage = "Withdrawal Successful! Ref: $ref"
                                }.onFailure { err ->
                                    errorMessage = err.localizedMessage
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        if (isSubmitting) CircularProgressIndicator(color = BlackBackground, modifier = Modifier.size(24.dp))
                        else Text("Confirm Withdrawal", color = BlackBackground, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
