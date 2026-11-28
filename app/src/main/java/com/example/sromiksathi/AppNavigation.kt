package com.example.sromiksathi

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.sromiksathi.core.datastore.AppSettings
import com.example.sromiksathi.core.datastore.SettingsRepository
import com.example.sromiksathi.core.localization.AppLanguage
import com.example.sromiksathi.core.localization.StringsProvider
import com.example.sromiksathi.data.model.LoanType
import com.example.sromiksathi.data.repository.AuthHelper
import com.example.sromiksathi.data.repository.BackupRepository
import com.example.sromiksathi.data.repository.LedgerRepository
import com.example.sromiksathi.data.repository.WorkerRepository
import com.example.sromiksathi.data.repository.authStateFlow
import com.example.sromiksathi.ui.auth.AuthScreen
import com.example.sromiksathi.ui.calendar.CalendarScreen
import com.example.sromiksathi.ui.dashboard.DashboardScreen
import com.example.sromiksathi.ui.hisab.HisabHubScreen
import com.example.sromiksathi.ui.hisab.IncomeExpenseScreen
import com.example.sromiksathi.ui.hisab.LoansScreen
import com.example.sromiksathi.ui.hisab.OvertimeScreen
import com.example.sromiksathi.ui.hisab.SalaryCalculatorScreen
import com.example.sromiksathi.ui.hisab.ShopCreditScreen
import com.example.sromiksathi.ui.profile.ProfileScreen
import com.example.sromiksathi.ui.reports.ReportsScreen
import com.example.sromiksathi.ui.viewmodel.MainDataBundle
import com.example.sromiksathi.ui.viewmodel.MainViewModel
import com.example.sromiksathi.ui.viewmodel.UiState
import com.example.ui.theme.SromikSathiTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

object Routes {
    const val HOME = "home"
    const val CALENDAR = "calendar"
    const val HISAB = "hisab"
    const val REPORTS = "reports"
    const val PROFILE = "profile"
    const val OVERTIME = "overtime"
    const val SALARY_CALC = "salary_calc"
    const val SHOP_CREDIT = "shop_credit"
    const val LENT = "lent"
    const val BORROWED = "borrowed"
    const val INCOME = "income"
    const val EXPENSE = "expense"
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

@Composable
fun SromikSathiAppRoot() {
    val context = LocalContext.current
    val settingsRepo = remember { SettingsRepository(context.applicationContext) }
    val settings by settingsRepo.settingsFlow.collectAsStateWithLifecycle(initialValue = AppSettings())
    val scope = rememberCoroutineScope()

    val currentUser by Firebase.auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    SromikSathiTheme(themeMode = settings.themeMode) {
        val user = currentUser
        if (user == null) {
            AuthScreen(
                language = settings.language,
                onToggleLanguage = {
                    scope.launch {
                        val next = if (settings.language == AppLanguage.BN) AppLanguage.EN else AppLanguage.BN
                        settingsRepo.setLanguage(next)
                    }
                },
                onAuthSuccess = { /* authStateFlow updates automatically */ }
            )
        } else {
            key(user.uid) {
                AuthenticatedAppScaffold(currentUserId = user.uid)
            }
        }
    }
}

@Composable
private fun AuthenticatedAppScaffold(currentUserId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val viewModel: MainViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MainViewModel(
                    currentUserId = currentUserId,
                    workerRepo = WorkerRepository(db),
                    ledgerRepo = LedgerRepository(db),
                    backupRepo = BackupRepository(db),
                    settingsRepo = SettingsRepository(app)
                )
            }
        }
    )

    val dataState by viewModel.dataState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val selectedMonthKey by viewModel.selectedMonthKey.collectAsStateWithLifecycle()
    val wageStructures by viewModel.wageStructures.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val strings = StringsProvider.get(settings.language)
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackbar()
        }
    }

    var otPrefillDate by remember { mutableStateOf<String?>(null) }

    val bottomTabs = listOf(
        BottomNavTab(Routes.HOME, strings.navHome, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
        BottomNavTab(Routes.CALENDAR, strings.navCalendar, Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_calendar"),
        BottomNavTab(Routes.HISAB, strings.navHisab, Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "nav_hisab"),
        BottomNavTab(Routes.REPORTS, strings.navReports, Icons.Filled.Assessment, Icons.Outlined.Assessment, "nav_reports"),
        BottomNavTab(Routes.PROFILE, strings.navProfile, Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
    )

    val showBottomBar = currentRoute in bottomTabs.map { it.route }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(windowInsets = WindowInsets.navigationBars) {
                    bottomTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label, maxLines = 1) },
                            modifier = Modifier.testTag(tab.tag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val state = dataState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Text(strings.loading, modifier = Modifier.padding(top = 12.dp))
                        }
                    }
                }

                is UiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = state.message,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Button(onClick = { AuthHelper.signOut(credentialManager, scope) }, modifier = Modifier.padding(top = 16.dp)) {
                                Text(strings.signOut)
                            }
                        }
                    }
                }

                is UiState.Success<MainDataBundle> -> {
                    val bundle = state.data
                    val summary = remember(bundle, selectedMonthKey) {
                        viewModel.computeDashboardSummary(bundle, selectedMonthKey)
                    }

                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME
                    ) {
                        composable(Routes.HOME) {
                            DashboardScreen(
                                bundle = bundle,
                                summary = summary,
                                strings = strings,
                                language = settings.language,
                                onPrevMonth = { viewModel.shiftMonth(-1) },
                                onNextMonth = { viewModel.shiftMonth(1) },
                                onSetupProfile = { navController.navigate(Routes.PROFILE) },
                                onOpenOvertime = { otPrefillDate = null; navController.navigate(Routes.OVERTIME) },
                                onOpenShopCredit = { navController.navigate(Routes.SHOP_CREDIT) },
                                onOpenLent = { navController.navigate(Routes.LENT) },
                                onOpenBorrowed = { navController.navigate(Routes.BORROWED) },
                                onOpenExpenses = { navController.navigate(Routes.EXPENSE) },
                                onOpenIncome = { navController.navigate(Routes.INCOME) },
                                onOpenSalaryCalculator = { navController.navigate(Routes.SALARY_CALC) }
                            )
                        }

                        composable(Routes.CALENDAR) {
                            CalendarScreen(
                                monthKey = selectedMonthKey,
                                attendanceRecords = bundle.attendanceRecords,
                                overtimeRecords = bundle.overtimeRecords,
                                strings = strings,
                                language = settings.language,
                                onPrevMonth = { viewModel.shiftMonth(-1) },
                                onNextMonth = { viewModel.shiftMonth(1) },
                                onSaveAttendance = { date, status, notes -> viewModel.saveAttendance(date, status, notes) },
                                onOpenOvertimeForDate = { date ->
                                    otPrefillDate = date
                                    navController.navigate(Routes.OVERTIME)
                                }
                            )
                        }

                        composable(Routes.HISAB) {
                            HisabHubScreen(
                                summary = summary,
                                strings = strings,
                                language = settings.language,
                                onOpenOvertime = { otPrefillDate = null; navController.navigate(Routes.OVERTIME) },
                                onOpenSalaryCalculator = { navController.navigate(Routes.SALARY_CALC) },
                                onOpenShopCredit = { navController.navigate(Routes.SHOP_CREDIT) },
                                onOpenLent = { navController.navigate(Routes.LENT) },
                                onOpenBorrowed = { navController.navigate(Routes.BORROWED) },
                                onOpenIncome = { navController.navigate(Routes.INCOME) },
                                onOpenExpenses = { navController.navigate(Routes.EXPENSE) }
                            )
                        }

                        composable(Routes.REPORTS) {
                            ReportsScreen(
                                bundle = bundle,
                                summary = summary,
                                strings = strings,
                                language = settings.language,
                                onPrevMonth = { viewModel.shiftMonth(-1) },
                                onNextMonth = { viewModel.shiftMonth(1) },
                                onGeneratePdf = { type, onReady ->
                                    viewModel.generatePdf(context, type, bundle, onReady)
                                },
                                onExportBackup = { onReady ->
                                    viewModel.exportBackupJson(context, onReady)
                                },
                                onImportBackup = { jsonText ->
                                    viewModel.importBackupJson(jsonText)
                                },
                                onMessage = { viewModel.postMessage(it) }
                            )
                        }

                        composable(Routes.PROFILE) {
                            ProfileScreen(
                                profile = bundle.profile,
                                profileExistsInDb = summary.profileExistsInDb,
                                wageStructures = wageStructures,
                                settings = settings,
                                strings = strings,
                                onSaveProfile = { p, exists -> viewModel.saveProfile(p, exists) },
                                onSetLanguage = { viewModel.setLanguage(it) },
                                onSetThemeMode = { viewModel.setThemeMode(it) },
                                onUpdateReminders = { d, s, sh, l, lock ->
                                    viewModel.updateReminderSettings(d, s, sh, l, lock)
                                },
                                onSignOut = { AuthHelper.signOut(credentialManager, scope) },
                                onDeleteAccount = {
                                    viewModel.deleteAccount {
                                        scope.launch { AuthHelper.clearCredentialStateOnly(credentialManager) }
                                    }
                                }
                            )
                        }

                        composable(Routes.OVERTIME) {
                            OvertimeScreen(
                                initialDate = otPrefillDate,
                                monthKey = selectedMonthKey,
                                profile = bundle.profile,
                                overtimeRecords = bundle.overtimeRecords,
                                strings = strings,
                                language = settings.language,
                                onBack = { navController.popBackStack() },
                                onPrevMonth = { viewModel.shiftMonth(-1) },
                                onNextMonth = { viewModel.shiftMonth(1) },
                                onSaveOvertime = { id, date, hrs, mins, notes ->
                                    viewModel.saveOvertime(id, date, hrs, mins, bundle.profile, notes)
                                },
                                onDeleteOvertime = { viewModel.deleteOvertime(it) }
                            )
                        }

                        composable(Routes.SALARY_CALC) {
                            SalaryCalculatorScreen(
                                monthKey = selectedMonthKey,
                                profile = bundle.profile,
                                monthOtMinutes = summary.monthOtMinutes,
                                monthOtEarnings = summary.monthOtEarnings,
                                salaryRecords = bundle.salaryRecords,
                                strings = strings,
                                language = settings.language,
                                onBack = { navController.popBackStack() },
                                onPrevMonth = { viewModel.shiftMonth(-1) },
                                onNextMonth = { viewModel.shiftMonth(1) },
                                onSaveSalaryRecord = { viewModel.saveSalaryRecord(it) }
                            )
                        }

                        composable(Routes.SHOP_CREDIT) {
                            ShopCreditScreen(
                                shops = bundle.shops,
                                transactions = bundle.shopTransactions,
                                strings = strings,
                                language = settings.language,
                                onBack = { navController.popBackStack() },
                                onCreateShop = { n, k, ph, a, o -> viewModel.createShop(n, k, ph, a, o) },
                                onRecordPurchase = { shop, dt, prod, qty, up, tot, paid, notes ->
                                    viewModel.recordShopPurchase(shop, dt, prod, qty, up, tot, paid, notes)
                                },
                                onRecordPayment = { shop, dt, paid, notes ->
                                    viewModel.recordShopPayment(shop, dt, paid, notes)
                                }
                            )
                        }

                        composable(Routes.LENT) {
                            LoansScreen(
                                loanType = LoanType.LENT,
                                loans = bundle.loans,
                                loanTransactions = bundle.loanTransactions,
                                strings = strings,
                                language = settings.language,
                                onBack = { navController.popBackStack() },
                                onCreateLoan = { per, ph, pr, intr, dt, ret, n ->
                                    viewModel.createLoan(LoanType.LENT, per, ph, pr, intr, dt, ret, n)
                                },
                                onRecordRepayment = { loan, amt, dt, n ->
                                    viewModel.recordLoanRepayment(loan, amt, dt, n)
                                },
                                onDeleteLoan = { viewModel.deleteLoan(it) }
                            )
                        }

                        composable(Routes.BORROWED) {
                            LoansScreen(
                                loanType = LoanType.BORROWED,
                                loans = bundle.loans,
                                loanTransactions = bundle.loanTransactions,
                                strings = strings,
                                language = settings.language,
                                onBack = { navController.popBackStack() },
                                onCreateLoan = { per, ph, pr, intr, dt, ret, n ->
                                    viewModel.createLoan(LoanType.BORROWED, per, ph, pr, intr, dt, ret, n)
                                },
                                onRecordRepayment = { loan, amt, dt, n ->
                                    viewModel.recordLoanRepayment(loan, amt, dt, n)
                                },
                                onDeleteLoan = { viewModel.deleteLoan(it) }
                            )
                        }

                        composable(Routes.INCOME) {
                            IncomeExpenseScreen(
                                initialTab = 0,
                                monthKey = selectedMonthKey,
                                incomes = bundle.incomes,
                                expenses = bundle.expenses,
                                strings = strings,
                                language = settings.language,
                                onBack = { navController.popBackStack() },
                                onPrevMonth = { viewModel.shiftMonth(-1) },
                                onNextMonth = { viewModel.shiftMonth(1) },
                                onSaveIncome = { id, cat, t, amt, dt, n -> viewModel.saveIncome(id, cat, t, amt, dt, n) },
                                onDeleteIncome = { viewModel.deleteIncome(it) },
                                onSaveExpense = { id, cat, t, amt, dt, n -> viewModel.saveExpense(id, cat, t, amt, dt, n) },
                                onDeleteExpense = { viewModel.deleteExpense(it) }
                            )
                        }

                        composable(Routes.EXPENSE) {
                            IncomeExpenseScreen(
                                initialTab = 1,
                                monthKey = selectedMonthKey,
                                incomes = bundle.incomes,
                                expenses = bundle.expenses,
                                strings = strings,
                                language = settings.language,
                                onBack = { navController.popBackStack() },
                                onPrevMonth = { viewModel.shiftMonth(-1) },
                                onNextMonth = { viewModel.shiftMonth(1) },
                                onSaveIncome = { id, cat, t, amt, dt, n -> viewModel.saveIncome(id, cat, t, amt, dt, n) },
                                onDeleteIncome = { viewModel.deleteIncome(it) },
                                onSaveExpense = { id, cat, t, amt, dt, n -> viewModel.saveExpense(id, cat, t, amt, dt, n) },
                                onDeleteExpense = { viewModel.deleteExpense(it) }
                            )
                        }
                    }
                }
            }
        }
    }
}
