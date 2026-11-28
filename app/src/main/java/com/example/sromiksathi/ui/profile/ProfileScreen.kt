package com.example.sromiksathi.ui.profile

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.WorkHistory
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.sromiksathi.core.datastore.AppSettings
import com.example.sromiksathi.core.localization.AppLanguage
import com.example.sromiksathi.core.localization.AppStrings
import com.example.sromiksathi.core.localization.Formatters
import com.example.sromiksathi.core.util.WageStructureSpec
import com.example.sromiksathi.data.model.WorkerProfile
import com.example.sromiksathi.notifications.ReminderScheduler
import com.example.ui.theme.ThemeMode

@Composable
fun ProfileScreen(
    profile: WorkerProfile?,
    profileExistsInDb: Boolean,
    wageStructures: List<WageStructureSpec>,
    settings: AppSettings,
    strings: AppStrings,
    onSaveProfile: (WorkerProfile, Boolean) -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onUpdateReminders: (Boolean, Boolean, Boolean, Boolean, Boolean) -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit
) {
    val context = LocalContext.current
    val language = settings.language
    val p = profile ?: WorkerProfile()

    var showProfileEditor by remember { mutableStateOf(false) }
    var showWageStructures by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            ReminderScheduler.showNotificationNow(
                context = context,
                notificationId = 2001,
                title = strings.appName,
                body = if (language == AppLanguage.BN) "রিমাইন্ডার নোটিফিকেশন চালু হয়েছে।" else "Reminder notifications enabled."
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = strings.profileTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            // Worker Identity & Salary Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Person, contentDescription = "Profile", tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = p.fullName.ifBlank { if (language == AppLanguage.BN) "নাম যোগ করুন" else "Add Name" },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${p.designation.ifBlank { "RMG Worker" }} • ${p.factoryName.ifBlank { "-" }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = "গ্রেড: ${p.salaryGrade} | মূল বেতন: ${Formatters.formatTaka(p.basicSalary, language)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { showProfileEditor = true },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("edit_profile_btn")
                            ) {
                                Text(strings.editProfile)
                            }
                            OutlinedButton(
                                onClick = { showWageStructures = true },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("view_wage_structures_btn")
                            ) {
                                Icon(Icons.Default.WorkHistory, contentDescription = strings.wageStructureTitle)
                            }
                        }
                    }
                }
            }

            // Language & Theme Settings
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(strings.languageSetting, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = settings.language == lang,
                                    onClick = { onSetLanguage(lang) },
                                    label = { Text(lang.displayName) }
                                )
                            }
                        }
                        HorizontalDivider()
                        Text(strings.themeSetting, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = settings.themeMode == mode,
                                    onClick = { onSetThemeMode(mode) },
                                    label = { Text(mode.name) }
                                )
                            }
                        }
                    }
                }
            }

            // Reminders & Lock-screen Privacy
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = strings.remindersTitle, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                            Text(strings.remindersTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        ToggleRow(
                            label = if (language == AppLanguage.BN) "দৈনিক ওভারটাইম রিমাইন্ডার" else "Daily OT Entry Reminder",
                            checked = settings.dailyOtReminderEnabled,
                            onCheckedChange = {
                                onUpdateReminders(it, settings.salaryReminderEnabled, settings.shopDueReminderEnabled, settings.loanDueReminderEnabled, settings.showAmountsOnLockScreen)
                            }
                        )
                        ToggleRow(
                            label = if (language == AppLanguage.BN) "মাসিক বেতন রিমাইন্ডার" else "Monthly Salary Reminder",
                            checked = settings.salaryReminderEnabled,
                            onCheckedChange = {
                                onUpdateReminders(settings.dailyOtReminderEnabled, it, settings.shopDueReminderEnabled, settings.loanDueReminderEnabled, settings.showAmountsOnLockScreen)
                            }
                        )
                        ToggleRow(
                            label = if (language == AppLanguage.BN) "দোকানের বাকি ও ধার রিমাইন্ডার" else "Shop & Loan Due Reminders",
                            checked = settings.shopDueReminderEnabled,
                            onCheckedChange = {
                                onUpdateReminders(settings.dailyOtReminderEnabled, settings.salaryReminderEnabled, it, it, settings.showAmountsOnLockScreen)
                            }
                        )
                        ToggleRow(
                            label = if (language == AppLanguage.BN) "লক স্ক্রিনে টাকার অঙ্ক দেখান (সতর্কতা)" else "Show amounts on lock screen",
                            checked = settings.showAmountsOnLockScreen,
                            onCheckedChange = {
                                onUpdateReminders(settings.dailyOtReminderEnabled, settings.salaryReminderEnabled, settings.shopDueReminderEnabled, settings.loanDueReminderEnabled, it)
                            }
                        )
                        OutlinedButton(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !ReminderScheduler.hasNotificationPermission(context)) {
                                    notifPermLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    ReminderScheduler.showNotificationNow(
                                        context = context,
                                        notificationId = 2002,
                                        title = strings.appName,
                                        body = if (settings.showAmountsOnLockScreen) {
                                            "দোকানের বাকি ও ওভারটাইম হিসাব আপডেট করুন।"
                                        } else {
                                            "আপনার একটি হিসাব রিমাইন্ডার রয়েছে।"
                                        }
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (language == AppLanguage.BN) "টেস্ট নোটিফিকেশন পাঠান" else "Send Test Reminder")
                        }
                    }
                }
            }

            // Legal, Privacy, Sign Out & Delete Account
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Policy, contentDescription = "Legal", tint = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                            Text(
                                text = if (language == AppLanguage.BN) "নিরাপত্তা ও নীতিমালা" else "Privacy & Play Store Compliance",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(onClick = { showPrivacyDialog = true }, modifier = Modifier.weight(1f)) {
                                Text(strings.privacyPolicy, maxLines = 1)
                            }
                            OutlinedButton(onClick = { showTermsDialog = true }, modifier = Modifier.weight(1f)) {
                                Text(strings.termsConditions, maxLines = 1)
                            }
                        }
                        HorizontalDivider()
                        OutlinedButton(
                            onClick = onSignOut,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("sign_out_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = strings.signOut)
                            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                            Text(strings.signOut)
                        }
                        Button(
                            onClick = { showDeleteConfirm = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("delete_account_btn")
                        ) {
                            Icon(Icons.Default.DeleteForever, contentDescription = strings.deleteAccount)
                            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                            Text(strings.deleteAccount)
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showProfileEditor) {
        ProfileEditorDialog(
            initial = p,
            strings = strings,
            onDismiss = { showProfileEditor = false },
            onSave = { updated ->
                onSaveProfile(updated, profileExistsInDb)
                showProfileEditor = false
            }
        )
    }

    if (showWageStructures) {
        WageStructuresDialog(
            structures = wageStructures,
            language = language,
            onDismiss = { showWageStructures = false }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text(strings.privacyPolicy) },
            text = {
                Text(
                    "শ্রমিক সাথী আপনার বেতন, ওভারটাইম, হাজিরা, দোকানের বাকি ও ধার-দেনার তথ্য শুধুমাত্র আপনার ব্যক্তিগত গুগল অ্যাকাউন্টের অধীনে নিরাপদ ফায়ারবেস ডেটাবেসে সংরক্ষণ করে। কোনো ব্যবহারকারীর আর্থিক তথ্য অন্য কোনো ব্যবহারকারীর সাথে শেয়ার করা হয় না। আপনি যেকোনো সময় সম্পূর্ণ ডেটা ব্যাকআপ নিতে বা অ্যাকাউন্ট মুছে ফেলতে পারেন।"
                )
            },
            confirmButton = { TextButton(onClick = { showPrivacyDialog = false }) { Text("ঠিক আছে") } }
        )
    }

    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            title = { Text(strings.termsConditions) },
            text = {
                Text(
                    "এই অ্যাপটি বাংলাদেশ সরকার, ন্যূনতম মজুরি বোর্ড বা বিজিএমইএ-এর সাথে সরকারিভাবে যুক্ত নয়। ২০২৬ সালের ঘোষিত মজুরি কাঠামো সরকারি গেজেট প্রকাশ না হওয়া পর্যন্ত ঘোষিত/যাচাইয়ের অপেক্ষায় হিসেবে দেখানো হয়েছে। সব হিসাব আপনার প্রদত্ত স্যালারি স্লিপ অনুযায়ী গণনা করা হয়।"
                )
            },
            confirmButton = { TextButton(onClick = { showTermsDialog = false }) { Text("ঠিক আছে") } }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(strings.deleteAccount) },
            text = { Text("আপনার অ্যাকাউন্ট ও সকল আর্থিক রেকর্ড স্থায়ীভাবে মুছে ফেলা হবে। এই কাজটি আর ফেরানো যাবে না।") },
            confirmButton = {
                TextButton(onClick = { showDeleteConfirm = false; onDeleteAccount() }) {
                    Text(strings.delete, color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text(strings.cancel) } }
        )
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ProfileEditorDialog(
    initial: WorkerProfile,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (WorkerProfile) -> Unit
) {
    var fullName by remember { mutableStateOf(initial.fullName) }
    var phone by remember { mutableStateOf(initial.phoneNumber) }
    var factoryName by remember { mutableStateOf(initial.factoryName) }
    var factoryLoc by remember { mutableStateOf(initial.factoryLocation) }
    var designation by remember { mutableStateOf(initial.designation) }
    var empId by remember { mutableStateOf(initial.employeeId) }
    var joiningDate by remember { mutableStateOf(initial.joiningDate) }
    var grade by remember { mutableStateOf(initial.salaryGrade) }
    var basic by remember { mutableStateOf(Formatters.formatEditableDecimal(initial.basicSalary)) }
    var houseRent by remember { mutableStateOf(Formatters.formatEditableDecimal(initial.houseRentAllowance)) }
    var medical by remember { mutableStateOf(Formatters.formatEditableDecimal(initial.medicalAllowance)) }
    var conveyance by remember { mutableStateOf(Formatters.formatEditableDecimal(initial.conveyanceAllowance)) }
    var food by remember { mutableStateOf(Formatters.formatEditableDecimal(initial.foodAllowance)) }
    var dearness by remember { mutableStateOf(Formatters.formatEditableDecimal(initial.dearnessAllowance)) }
    var other by remember { mutableStateOf(Formatters.formatEditableDecimal(initial.otherAllowance)) }
    var validationError by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.editProfile) },
        text = {
            LazyColumn(
                modifier = Modifier.height(380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (validationError.isNotBlank()) {
                    item {
                        Text(
                            text = validationError,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                item { OutlinedTextField(value = fullName, onValueChange = { fullName = it; validationError = "" }, label = { Text("পূর্ণ নাম*") }, singleLine = true) }
                item { OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("মোবাইল নম্বর") }, singleLine = true) }
                item { OutlinedTextField(value = factoryName, onValueChange = { factoryName = it }, label = { Text("কারখানার নাম (ঐচ্ছিক)") }, singleLine = true) }
                item { OutlinedTextField(value = factoryLoc, onValueChange = { factoryLoc = it }, label = { Text("কারখানার অবস্থান") }, singleLine = true) }
                item { OutlinedTextField(value = designation, onValueChange = { designation = it }, label = { Text("পদবি (যেমন: অপারেটর)") }, singleLine = true) }
                item { OutlinedTextField(value = empId, onValueChange = { empId = it }, label = { Text("আইডি নম্বর (ঐচ্ছিক)") }, singleLine = true) }
                item { OutlinedTextField(value = joiningDate, onValueChange = { joiningDate = it; validationError = "" }, label = { Text("যোগদানের তারিখ (DD-MM-YYYY)") }, singleLine = true) }
                item { OutlinedTextField(value = grade, onValueChange = { grade = it }, label = { Text("বেতন গ্রেড (Grade 1-4 / Custom)") }, singleLine = true) }
                item { OutlinedTextField(value = basic, onValueChange = { basic = it; validationError = "" }, label = { Text("মূল বেতন (Basic ৳)*") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true) }
                item { OutlinedTextField(value = houseRent, onValueChange = { houseRent = it }, label = { Text("বাড়ি ভাড়া ভাতা (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true) }
                item { OutlinedTextField(value = medical, onValueChange = { medical = it }, label = { Text("চিকিৎসা ভাতা (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true) }
                item { OutlinedTextField(value = conveyance, onValueChange = { conveyance = it }, label = { Text("যাতায়াত ভাতা (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true) }
                item { OutlinedTextField(value = food, onValueChange = { food = it }, label = { Text("খাদ্য ভাতা (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true) }
                item { OutlinedTextField(value = dearness, onValueChange = { dearness = it }, label = { Text("মহার্ঘ / অন্তর্বর্তী ভাতা (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true) }
                item { OutlinedTextField(value = other, onValueChange = { other = it }, label = { Text("অন্যান্য ভাতা (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true) }
            }
        },
        confirmButton = {
            Button(onClick = {
                val trimmedName = fullName.trim()
                val trimmedJoin = joiningDate.trim()
                val parsedBasic = basic.toDoubleOrNull()
                when {
                    trimmedName.isBlank() -> {
                        validationError = "অনুগ্রহ করে আপনার পূর্ণ নাম লিখুন।"
                    }
                    trimmedJoin.isNotBlank() && !Formatters.isValidDdMmYyyy(trimmedJoin) -> {
                        validationError = "যোগদানের তারিখ DD-MM-YYYY ফরম্যাটে দিন।"
                    }
                    parsedBasic == null || parsedBasic < 0.0 -> {
                        validationError = "সঠিক মূল বেতন (৳) লিখুন।"
                    }
                    else -> {
                        onSave(
                            initial.copy(
                                fullName = trimmedName,
                                phoneNumber = phone.trim(),
                                factoryName = factoryName.trim(),
                                factoryLocation = factoryLoc.trim(),
                                designation = designation.trim(),
                                employeeId = empId.trim(),
                                joiningDate = trimmedJoin,
                                salaryGrade = grade.trim(),
                                basicSalary = parsedBasic,
                                houseRentAllowance = (houseRent.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                                medicalAllowance = (medical.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                                conveyanceAllowance = (conveyance.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                                foodAllowance = (food.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                                dearnessAllowance = (dearness.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                                otherAllowance = (other.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
                            )
                        )
                    }
                }
            }) { Text(strings.save) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
    )
}

@Composable
private fun WageStructuresDialog(
    structures: List<WageStructureSpec>,
    language: AppLanguage,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (language == AppLanguage.BN) "মজুরি কাঠামো (২০২৬ ও ২০২৩)" else "RMG Wage Structures") },
        text = {
            LazyColumn(
                modifier = Modifier.height(360.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(structures.size) { idx ->
                    val s = structures[idx]
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "${s.yearLabel} • কার্যকর: ${s.effectiveDate}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (language == AppLanguage.BN) s.statusLabelBn else s.statusLabelEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            s.grades.forEach { g ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(if (language == AppLanguage.BN) g.titleBn else g.titleEn, style = MaterialTheme.typography.bodyMedium)
                                    Text(Formatters.formatTaka(g.announcedGross, language), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("বন্ধ করুন") } }
    )
}
