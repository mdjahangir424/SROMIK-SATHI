package com.example.sromiksathi.ui.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ContactEmergency
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.sromiksathi.core.datastore.AppSettings
import com.example.sromiksathi.core.datastore.FontSizePreference
import com.example.sromiksathi.core.localization.AppLanguage
import com.example.sromiksathi.data.model.WorkerProfile
import com.example.sromiksathi.data.model.AttendanceRecord
import com.example.sromiksathi.data.model.SalaryRecord
import com.example.sromiksathi.data.model.AttendanceStatus
import com.example.sromiksathi.data.model.PaymentStatus
import com.example.sromiksathi.core.localization.Formatters
import com.example.ui.theme.ThemeMode

private data class ProfileMenuItem(val key: String, val bn: String, val en: String, val subtitleBn: String, val subtitleEn: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
fun ProfileSettingsHubScreen(
    language: AppLanguage,
    profile: WorkerProfile?,
    onOpenProfile: () -> Unit,
    onOpenSection: (String) -> Unit
) {
    val bn = language == AppLanguage.BN
    val menuItems = listOf(
        ProfileMenuItem("personal", "ব্যক্তিগত তথ্য", "Personal Information", "ব্যক্তিগত তথ্য ও জরুরি যোগাযোগ", "Personal details and emergency contact", Icons.Filled.ContactEmergency),
        ProfileMenuItem("preferences", "অ্যাপ পছন্দ", "App Preferences", "থিম, ভাষা ও লেখার আকার", "Theme, language and font size", Icons.Filled.Palette),
        ProfileMenuItem("financial", "আর্থিক পছন্দ", "Financial Preferences", "বেতন ও হিসাবের মাসের সেটিংস", "Salary and financial month settings", Icons.Filled.AccountBalanceWallet),
        ProfileMenuItem("notifications", "নোটিফিকেশন", "Notifications", "রিমাইন্ডার, সাউন্ড ও ভাইব্রেশন", "Reminders, sound and vibration", Icons.Filled.Notifications),
        ProfileMenuItem("security", "নিরাপত্তা ও অ্যাপ লক", "Security & App Lock", "পিন, ফিঙ্গারপ্রিন্ট ও অটো-লক", "PIN, fingerprint and auto-lock", Icons.Filled.Fingerprint),
        ProfileMenuItem("backup", "ব্যাকআপ ও ডেটা ব্যবস্থাপনা", "Backup & Data Management", "ব্যাকআপ, রিস্টোর ও রিপোর্ট এক্সপোর্ট", "Backup, restore and report exports", Icons.Filled.Backup),
        ProfileMenuItem("history", "উপস্থিতি ও বেতনের ইতিহাস", "Attendance & Salary History", "উপস্থিতি ও বেতনের রেকর্ড", "Attendance and salary records", Icons.Filled.CalendarMonth),
        ProfileMenuItem("activity", "অ্যাকাউন্ট কার্যক্রম", "Account Activity", "সাম্প্রতিক অ্যাকাউন্ট কার্যক্রম", "Recent account activity", Icons.Filled.History),
        ProfileMenuItem("help", "সাহায্য ও সাপোর্ট", "Help & Support", "সহায়তা, নির্দেশনা ও যোগাযোগ", "Guidance and contact", Icons.Filled.SupportAgent),
        ProfileMenuItem("legal", "আইনি তথ্য ও অ্যাপ সম্পর্কে", "Legal & About", "গোপনীয়তা, শর্তাবলি ও ডেটা মুছে ফেলার তথ্য", "Privacy, terms and data deletion information", Icons.Filled.Badge)
    )
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(bottom = 4.dp)) {
                Text(if (bn) "প্রোফাইল ও সেটিংস" else "Profile & Settings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(if (bn) "আপনার অ্যাকাউন্ট, পছন্দ ও নিরাপত্তা পরিচালনা করুন" else "Manage your account, preferences and security", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenProfile),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                    Column(Modifier.weight(1f)) {
                        Text(if (bn) "ব্যবহারকারীর প্রোফাইল" else "My Profile", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text(profile?.fullName?.takeIf { it.isNotBlank() } ?: if (bn) "আপনার প্রোফাইল সম্পূর্ণ করুন" else "Complete your profile", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }
        items(menuItems.size) { index ->
            val item = menuItems[index]
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onOpenSection(item.key) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Icon(item.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(if (bn) item.bn else item.en, fontWeight = FontWeight.SemiBold)
                        Text(if (bn) item.subtitleBn else item.subtitleEn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSettingsCategoryScreen(
    section: String,
    settings: AppSettings,
    profile: WorkerProfile?,
    attendanceRecords: List<AttendanceRecord>,
    salaryRecords: List<SalaryRecord>,
    language: AppLanguage,
    onBack: () -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetTheme: (ThemeMode) -> Unit,
    onSetFontSize: (FontSizePreference) -> Unit,
    onSetFinancialPreferences: (Int, Int) -> Unit,
    onSetNotificationDelivery: (Boolean, Boolean) -> Unit,
    onUpdateReminders: (Boolean, Boolean, Boolean, Boolean, Boolean) -> Unit,
    onSaveEmergencyContact: (String, String, String) -> Unit,
    onSetAppLockPin: (String) -> Unit,
    onSetBiometric: (Boolean) -> Unit,
    onSetAutoLock: (Int) -> Unit,
    onOpenBackup: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenLegalDocument: (String) -> Unit,
    onEditProfile: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val bn = language == AppLanguage.BN
    val title = when (section) {
        "personal" -> if (bn) "ব্যক্তিগত তথ্য" else "Personal Information"
        "preferences" -> if (bn) "অ্যাপ পছন্দ" else "App Preferences"
        "financial" -> if (bn) "আর্থিক পছন্দ" else "Financial Preferences"
        "notifications" -> if (bn) "নোটিফিকেশন" else "Notifications"
        "security" -> if (bn) "নিরাপত্তা ও অ্যাপ লক" else "Security & App Lock"
        "backup" -> if (bn) "ব্যাকআপ ও ডেটা ব্যবস্থাপনা" else "Backup & Data Management"
        "history" -> if (bn) "উপস্থিতি ও বেতনের ইতিহাস" else "Attendance & Salary History"
        "activity" -> if (bn) "অ্যাকাউন্ট কার্যক্রম" else "Account Activity"
        "legal" -> if (bn) "আইনি তথ্য ও অ্যাপ সম্পর্কে" else "Legal & About"
        else -> if (bn) "সাহায্য ও সাপোর্ট" else "Help & Support"
    }
    var salaryDay by remember(settings.salaryPaymentDay) { mutableStateOf(settings.salaryPaymentDay.toString()) }
    var monthStart by remember(settings.financialMonthStartDay) { mutableStateOf(settings.financialMonthStartDay.toString()) }
    var emergencyName by remember(settings.emergencyContactName) { mutableStateOf(settings.emergencyContactName) }
    var emergencyRelation by remember(settings.emergencyContactRelation) { mutableStateOf(settings.emergencyContactRelation) }
    var emergencyPhone by remember(settings.emergencyContactPhone) { mutableStateOf(settings.emergencyContactPhone) }
    var showPinDialog by remember { mutableStateOf(false) }
    var pendingCsv by remember { mutableStateOf("") }
    val context = LocalContext.current
    val csvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use {
                    it.write("\uFEFF")
                    it.write(pendingCsv)
                } ?: error("Unable to open selected file")
            }.onSuccess {
                onShowMessage(if (bn) "Excel-সামঞ্জস্যপূর্ণ CSV ফাইল সেভ হয়েছে।" else "Excel-compatible CSV saved.")
            }.onFailure {
                onShowMessage(it.localizedMessage ?: "CSV export failed")
            }
        }
    }

    Scaffold(topBar = {
        TopAppBar(title = { Text(title) }, navigationIcon = {
            TextButton(onClick = onBack) { Text(if (bn) "ফিরে যান" else "Back") }
        })
    }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (section) {
                "personal" -> {
                    item {
                        SettingsCard {
                            Text(if (bn) "ব্যক্তিগত তথ্য" else "Personal details", fontWeight = FontWeight.Bold)
                            SettingsValue(if (bn) "নাম" else "Name", profile?.fullName.orEmpty())
                            SettingsValue(if (bn) "মোবাইল" else "Phone", profile?.phoneNumber.orEmpty())
                            SettingsValue(if (bn) "কারখানা" else "Factory", profile?.factoryName.orEmpty())
                            SettingsValue(if (bn) "পদবি" else "Designation", profile?.designation.orEmpty())
                            Button(onClick = onEditProfile, modifier = Modifier.fillMaxWidth()) {
                                Text(if (bn) "প্রোফাইল সম্পাদনা করুন" else "Edit profile")
                            }
                        }
                    }
                    item {
                        SettingsCard {
                            Text(if (bn) "জরুরি যোগাযোগ" else "Emergency contact", fontWeight = FontWeight.Bold)
                            OutlinedTextField(emergencyName, { emergencyName = it }, label = { Text(if (bn) "নাম" else "Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                            OutlinedTextField(emergencyRelation, { emergencyRelation = it }, label = { Text(if (bn) "সম্পর্ক" else "Relationship") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                            OutlinedTextField(emergencyPhone, { emergencyPhone = it }, label = { Text(if (bn) "ফোন নম্বর" else "Phone") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                            Button(onClick = {
                                if (emergencyName.isNotBlank() && emergencyPhone.length >= 7) onSaveEmergencyContact(emergencyName, emergencyRelation, emergencyPhone)
                                else onShowMessage(if (bn) "নাম ও সঠিক ফোন নম্বর দিন।" else "Enter a name and valid phone number.")
                            }, modifier = Modifier.fillMaxWidth()) { Text(if (bn) "সংরক্ষণ" else "Save") }
                        }
                    }
                }
                "preferences" -> {
                    item {
                        SettingsCard {
                            Text(if (bn) "ভাষা" else "Language", fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(selected = language == AppLanguage.BN, onClick = { onSetLanguage(AppLanguage.BN) }, label = { Text("বাংলা") })
                                FilterChip(selected = language == AppLanguage.EN, onClick = { onSetLanguage(AppLanguage.EN) }, label = { Text("English") })
                            }
                            HorizontalDivider()
                            Text(if (bn) "থিম" else "Theme", fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ThemeMode.entries.forEach { mode -> FilterChip(selected = settings.themeMode == mode, onClick = { onSetTheme(mode) }, label = { Text(mode.name) }) }
                            }
                            HorizontalDivider()
                            Text(if (bn) "লেখার আকার" else "Font size", fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FontSizePreference.entries.forEach { size -> FilterChip(selected = settings.fontSizePreference == size, onClick = { onSetFontSize(size) }, label = { Text(when(size){ FontSizePreference.SMALL -> if(bn) "ছোট" else "Small"; FontSizePreference.MEDIUM -> if(bn) "মাঝারি" else "Medium"; FontSizePreference.LARGE -> if(bn) "বড়" else "Large" }) }) }
                            }
                        }
                    }
                }
                "financial" -> {
                    item {
                        SettingsCard {
                            Text(if (bn) "বেতন ও হিসাবের সময়সীমা" else "Salary & financial cycle", fontWeight = FontWeight.Bold)
                            OutlinedTextField(salaryDay, { salaryDay = it.filter(Char::isDigit).take(2) }, label = { Text(if (bn) "বেতন প্রদানের দিন (১-৩১)" else "Salary payment day (1-31)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                            OutlinedTextField(monthStart, { monthStart = it.filter(Char::isDigit).take(2) }, label = { Text(if (bn) "হিসাবের মাস শুরুর দিন (১-২৮)" else "Financial month start (1-28)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                            Button(onClick = {
                                val s = salaryDay.toIntOrNull(); val m = monthStart.toIntOrNull()
                                if (s in 1..31 && m in 1..28) onSetFinancialPreferences(s!!, m!!)
                                else onShowMessage(if (bn) "সঠিক দিন লিখুন।" else "Enter valid days.")
                            }, modifier = Modifier.fillMaxWidth()) { Text(if (bn) "সংরক্ষণ" else "Save preferences") }
                        }
                    }
                }
                "notifications" -> {
                    item {
                        SettingsCard {
                            Text(if (bn) "রিমাইন্ডার" else "Reminders", fontWeight = FontWeight.Bold)
                            SettingsSwitch(if (bn) "দৈনিক ওভারটাইম" else "Daily overtime", settings.dailyOtReminderEnabled) { onUpdateReminders(it, settings.salaryReminderEnabled, settings.shopDueReminderEnabled, settings.loanDueReminderEnabled, settings.showAmountsOnLockScreen) }
                            SettingsSwitch(if (bn) "বেতন রিমাইন্ডার" else "Salary reminder", settings.salaryReminderEnabled) { onUpdateReminders(settings.dailyOtReminderEnabled, it, settings.shopDueReminderEnabled, settings.loanDueReminderEnabled, settings.showAmountsOnLockScreen) }
                            SettingsSwitch(if (bn) "দোকানের বাকি" else "Shop due", settings.shopDueReminderEnabled) { onUpdateReminders(settings.dailyOtReminderEnabled, settings.salaryReminderEnabled, it, settings.loanDueReminderEnabled, settings.showAmountsOnLockScreen) }
                            SettingsSwitch(if (bn) "ধার-দেনা" else "Loan reminder", settings.loanDueReminderEnabled) { onUpdateReminders(settings.dailyOtReminderEnabled, settings.salaryReminderEnabled, settings.shopDueReminderEnabled, it, settings.showAmountsOnLockScreen) }
                            HorizontalDivider()
                            SettingsSwitch(if (bn) "নোটিফিকেশন সাউন্ড" else "Notification sound", settings.notificationSoundEnabled) { onSetNotificationDelivery(it, settings.notificationVibrationEnabled) }
                            SettingsSwitch(if (bn) "ভাইব্রেশন" else "Vibration", settings.notificationVibrationEnabled) { onSetNotificationDelivery(settings.notificationSoundEnabled, it) }
                        }
                    }
                }
                "security" -> {
                    item {
                        SettingsCard {
                            Text(if (bn) "অ্যাপ নিরাপত্তা" else "App security", fontWeight = FontWeight.Bold)
                            SettingsValue(if (bn) "অ্যাপ লক" else "App lock", if (settings.appLockPinHash.isBlank()) if (bn) "বন্ধ" else "Off" else if (bn) "চালু" else "On")
                            Button(onClick = { showPinDialog = true }, modifier = Modifier.fillMaxWidth()) { Text(if (bn) "পিন সেট / পরিবর্তন" else "Set / change PIN") }
                            SettingsSwitch(if (bn) "লক স্ক্রিনে টাকার অঙ্ক দেখান" else "Show amounts on lock screen", settings.showAmountsOnLockScreen) {
                                onUpdateReminders(settings.dailyOtReminderEnabled, settings.salaryReminderEnabled, settings.shopDueReminderEnabled, settings.loanDueReminderEnabled, it)
                            }
                            SettingsSwitch(if (bn) "ফিঙ্গারপ্রিন্ট আনলক" else "Fingerprint unlock", settings.biometricUnlockEnabled) { onSetBiometric(it) }
                            Text(if (bn) "অটো-লক সময়" else "Auto-lock timeout", fontWeight = FontWeight.SemiBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(0, 15, 30, 60, 120, 300).forEach { seconds ->
                                    FilterChip(selected = settings.autoLockTimeoutSeconds == seconds, onClick = { onSetAutoLock(seconds) }, label = { Text(if(seconds==0) if(bn) "তাৎক্ষণিক" else "Now" else "${seconds/60}m") })
                                }
                            }
                        }
                    }
                }
                "backup" -> {
                    item {
                        SettingsCard {
                            Text(if (bn) "ডেটা ব্যাকআপ ও এক্সপোর্ট" else "Backup & exports", fontWeight = FontWeight.Bold)
                            Text(if (bn) "JSON Backup ও Restore এবং বাংলা PDF রিপোর্টের জন্য Reports খুলুন। উপস্থিতি ও বেতনের রেকর্ড CSV হিসেবে Excel-এ খোলা যাবে।" else "Open Reports for JSON backup/restore and Bengali PDF reports. Attendance and salary history can be exported as an Excel-compatible CSV.")
                            Button(onClick = onOpenBackup, modifier = Modifier.fillMaxWidth()) { Text(if (bn) "Backup & PDF Export খুলুন" else "Open Backup & PDF Export") }
                            Button(onClick = {
                                val rows = mutableListOf("Type,Date or Month,Status or Net Salary")
                                attendanceRecords.sortedBy { it.date }.forEach { record ->
                                    rows += listOf("Attendance", record.date, AttendanceStatus.safeValueOf(record.status).name).joinToString(",") { "\"" + it.replace("\"", "\"\"") + "\"" }
                                }
                                salaryRecords.sortedBy { it.monthKey }.forEach { record ->
                                    val amount = if (record.actualSlipSalary > 0) record.actualSlipSalary else record.estimatedNetSalary
                                    rows += listOf("Salary", record.monthKey, amount.toString()).joinToString(",") { "\"" + it.replace("\"", "\"\"") + "\"" }
                                }
                                pendingCsv = rows.joinToString("\\r\\n")
                                csvLauncher.launch("sromik_sathi_history.csv")
                            }, modifier = Modifier.fillMaxWidth()) { Text(if (bn) "Excel Export (CSV)" else "Export for Excel (CSV)") }
                        }
                    }
                }
                "history" -> {
                    item {
                        SettingsCard {
                            Text(if (bn) "উপস্থিতি ও বেতনের ইতিহাস" else "Attendance & salary history", fontWeight = FontWeight.Bold)
                            Text(if (bn) "সাম্প্রতিক উপস্থিতির রেকর্ড" else "Recent attendance records", fontWeight = FontWeight.SemiBold)
                            if (attendanceRecords.isEmpty()) Text(if (bn) "কোনো উপস্থিতির রেকর্ড নেই।" else "No attendance records yet.", style = MaterialTheme.typography.bodySmall)
                            attendanceRecords.sortedByDescending { it.date }.take(15).forEach { record ->
                                SettingsValue(record.date, AttendanceStatus.safeValueOf(record.status).let { if (bn) it.labelBn else it.labelEn })
                            }
                            HorizontalDivider()
                            Text(if (bn) "বেতন রেকর্ড" else "Salary records", fontWeight = FontWeight.SemiBold)
                            if (salaryRecords.isEmpty()) Text(if (bn) "কোনো বেতন রেকর্ড নেই।" else "No salary records yet.", style = MaterialTheme.typography.bodySmall)
                            salaryRecords.sortedByDescending { it.monthKey }.take(15).forEach { record ->
                                SettingsValue(record.monthKey, Formatters.formatTaka(if (record.actualSlipSalary > 0) record.actualSlipSalary else record.estimatedNetSalary, language) + " • " + PaymentStatus.safeValueOf(record.paymentStatus).let { if (bn) it.labelBn else it.labelEn })
                            }
                            Button(onClick = onOpenHistory, modifier = Modifier.fillMaxWidth()) { Text(if (bn) "ক্যালেন্ডার খুলুন" else "Open calendar") }
                        }
                    }
                }
                "activity" -> {
                    item {
                        SettingsCard {
                            Text(if (bn) "সাম্প্রতিক কার্যক্রম" else "Recent activity", fontWeight = FontWeight.Bold)
                            if (settings.accountActivity.isEmpty()) Text(if (bn) "এখনো কোনো কার্যক্রম রেকর্ড হয়নি।" else "No activity recorded yet.")
                            settings.accountActivity.take(50).forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
                        }
                    }
                }
                "legal" -> {
                    item {
                        SettingsCard {
                            Text(if (bn) "নীতিমালা ও আইনি তথ্য" else "Policies & legal information", fontWeight = FontWeight.Bold)
                            Text(if (bn) "শ্রমিক সাথী ব্যবহারের নীতিমালা, শর্তাবলি এবং আপনার ডেটা নিয়ন্ত্রণের তথ্য পড়ুন।" else "Read the policies, terms and information about controlling your data in Sromik Sathi.")
                            val legalItems = listOf(
                                Triple("privacy", if (bn) "গোপনীয়তা নীতি" else "Privacy Policy", if (bn) "কোন তথ্য কীভাবে ব্যবহার ও সংরক্ষণ করা হয়" else "How your information is used and stored"),
                                Triple("delete-account", if (bn) "অ্যাকাউন্ট ও ডেটা মুছে ফেলুন" else "Delete Account & Data", if (bn) "অ্যাকাউন্ট এবং সংরক্ষিত তথ্য মুছে ফেলার নিয়ম" else "How to delete your account and stored data"),
                                Triple("terms", if (bn) "ব্যবহারের শর্তাবলি" else "Terms & Conditions", if (bn) "অ্যাপ ব্যবহারের নিয়ম ও দায়িত্ব" else "Rules and responsibilities when using the app"),
                                Triple("disclaimer", if (bn) "দায়বদ্ধতা-সীমা ও সতর্কীকরণ" else "Disclaimer", if (bn) "হিসাব, তথ্য ও সেবার সীমাবদ্ধতা" else "Limitations of calculations, information and service")
                                ,Triple("about", if (bn) "অ্যাপ ভার্সন ও তথ্য" else "App Version & Info", if (bn) "বর্তমান ভার্সন ও বিল্ড নম্বর দেখুন" else "View the current version and build number")
                            )
                            legalItems.forEach { (document, title, subtitle) ->
                                Card(
                                    modifier = Modifier.fillMaxWidth().clickable { onOpenLegalDocument(document) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                ) {
                                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Icon(Icons.Filled.Badge, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text(title, fontWeight = FontWeight.SemiBold)
                                            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    item {
                        SettingsCard {
                            Text(if (bn) "সাহায্য ও সাপোর্ট" else "Help & Support", fontWeight = FontWeight.Bold)
                            Text(if (bn) "অ্যাপের গুরুত্বপূর্ণ কাজগুলোর নির্দেশনা ও সরাসরি শর্টকাট এখানে দেওয়া হলো।" else "Find quick guidance and shortcuts for the app's main features.")
                            Text(if (bn) "ব্যাকআপ ও রিস্টোর: Reports থেকে JSON ব্যাকআপ তৈরি বা আগের ব্যাকআপ ফিরিয়ে আনুন।" else "Backup & restore: create a JSON backup or restore an earlier file from Reports.")
                            Button(onClick = onOpenBackup, modifier = Modifier.fillMaxWidth()) { Text(if (bn) "ব্যাকআপ ও রিস্টোর খুলুন" else "Open backup & restore") }
                            Text(if (bn) "উপস্থিতি ও বেতন: ক্যালেন্ডার থেকে দৈনিক উপস্থিতি এবং মাসভিত্তিক বেতন দেখুন।" else "Attendance & salary: use Calendar to review daily attendance and monthly salary.")
                            Button(onClick = onOpenHistory, modifier = Modifier.fillMaxWidth()) { Text(if (bn) "উপস্থিতির ক্যালেন্ডার খুলুন" else "Open attendance calendar") }
                            Text(if (bn) "অ্যাপ লক: Security বিভাগে PIN সেট করে Fingerprint ও Auto-lock চালু করুন।" else "App lock: set a PIN in Security, then configure fingerprint and auto-lock.")
                            Text(if (bn) "অতিরিক্ত সহায়তার জন্য অ্যাপের Feedback অপশন ব্যবহার করুন।" else "For further assistance, use the app's Feedback option.")
                        }
                    }
                }
            }
        }
    }
    if (showPinDialog) {
        AppLockPinDialog(
            hasExistingPin = settings.appLockPinHash.isNotBlank(),
            storedPinHash = settings.appLockPinHash,
            language = language,
            onDismiss = { showPinDialog = false },
            onSavePin = onSetAppLockPin
        )
    }
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable
private fun SettingsValue(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value.ifBlank { "—" }, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun SettingsSwitch(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
