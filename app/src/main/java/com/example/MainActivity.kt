package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SophisticatedPurple
import com.example.ui.theme.SophisticatedLilac
import com.example.ui.theme.SophisticatedPink
import com.example.ui.theme.BorderColor
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.HeaderBackground
import com.example.ui.theme.VisualizationBackground

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { innerPadding ->
                    LoanCalculatorScreen(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}

// Data structures for the loan calculations
enum class LoanType {
    HOME, CAR, PERSONAL, EDUCATION, CUSTOM
}

enum class InterestType {
    REDUCING, FLAT
}

data class AmortizationPeriod(
    val periodNumber: Int,
    val openingBalance: Double,
    val emiPaid: Double,
    val principalRepaid: Double,
    val interestPaid: Double,
    val closingBalance: Double
)

data class AmortizationYear(
    val yearNumber: Int,
    val openingBalance: Double,
    val totalEmiPaid: Double,
    val totalPrincipalRepaid: Double,
    val totalInterestPaid: Double,
    val closingBalance: Double
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LoanCalculatorScreen(modifier: Modifier = Modifier) {
    var loanType by remember { mutableStateOf(LoanType.HOME) }
    
    // States for core parameters
    var principalInput by remember { mutableStateOf("0") }
    var interestRateInput by remember { mutableStateOf("0") }
    var tenureInput by remember { mutableStateOf("0") }
    var isTenureYears by remember { mutableStateOf(true) }
    var interestType by remember { mutableStateOf(InterestType.REDUCING) }
    
    // States for additional fees & taxes
    var processingFeePercentInput by remember { mutableStateOf("0") }
    var stampDutyInput by remember { mutableStateOf("0") }
    var deductFeesFromDisbursement by remember { mutableStateOf(false) }
    
    // Hidden Fees & GST states
    var applyInterestGst by remember { mutableStateOf(false) }
    var addLoanInsurance by remember { mutableStateOf(false) }
    var loanInsurancePercentInput by remember { mutableStateOf("0") }
    var legalFeesInput by remember { mutableStateOf("0") }
    var cibilReportFeeInput by remember { mutableStateOf("0") }
    var addMODT by remember { mutableStateOf(false) }
    var modtPercentInput by remember { mutableStateOf("0") }
    
    // Indian Tax Saved States
    var selectedTaxRegimeOld by remember { mutableStateOf(true) }
    var taxBracketPercentInput by remember { mutableStateOf("0") }
    var useOther80CContributions by remember { mutableStateOf(true) }
    var other80CAmountInput by remember { mutableStateOf("0") }
    
    // Dedicated Indian Income Tax Planner Tab States
    var selectedTab by remember { mutableStateOf(0) } // 0 = Loan Calculator, 1 = Income Tax Planner
    var annualIncomeInput by remember { mutableStateOf("0") }
    var includeStandardDeduction by remember { mutableStateOf(true) }
    var medicalInsuranceInput by remember { mutableStateOf("0") }
    
    // HRA Calculator inputs
    var includeHraCalculator by remember { mutableStateOf(false) }
    var basicSalaryInput by remember { mutableStateOf("0") }
    var hraReceivedInput by remember { mutableStateOf("0") }
    var monthlyRentPaidInput by remember { mutableStateOf("0") }
    var liveInMetro by remember { mutableStateOf(true) }
    
    // Expanded visibility and section helpers
    var showTaxSlabsBreakdown by remember { mutableStateOf(true) }
    var showHraCalculatorDeductions by remember { mutableStateOf(false) }
    var applyLoanDeductionsToTaxPlanner by remember { mutableStateOf(true) }
    
    // Loan usage details for tax deductions
    var personalLoanUsedForRepair by remember { mutableStateOf(false) }
    var personalLoanUsedForBusiness by remember { mutableStateOf(false) }
    var carLoanUsedForBusiness by remember { mutableStateOf(false) }

    // Explanatory dialog & expansion states
    var showFeesDetails by remember { mutableStateOf(false) }
    var showTaxDetails by remember { mutableStateOf(true) } // default expanded for educational value!
    var showAmortizationSchedule by remember { mutableStateOf(false) }
    var viewAmortizationByYear by remember { mutableStateOf(true) }
    var scheduleSearchQuery by remember { mutableStateOf("") }

    val context = LocalContext.current

    // Set presets when Loan Type is updated
    LaunchedEffect(loanType) {
        when (loanType) {
            LoanType.HOME -> {
                principalInput = "0"
                interestRateInput = "0"
                tenureInput = "0"
                isTenureYears = true
                processingFeePercentInput = "0"
                stampDutyInput = "0"
                interestType = InterestType.REDUCING
                addMODT = true
                modtPercentInput = "0"
                addLoanInsurance = true
                loanInsurancePercentInput = "0"
                legalFeesInput = "0"
                cibilReportFeeInput = "0"
                applyInterestGst = false
                
                // tax helpers
                personalLoanUsedForRepair = false
                personalLoanUsedForBusiness = false
                carLoanUsedForBusiness = false
            }
            LoanType.CAR -> {
                principalInput = "0"
                interestRateInput = "0"
                tenureInput = "0"
                isTenureYears = true
                processingFeePercentInput = "0"
                stampDutyInput = "0"
                interestType = InterestType.REDUCING
                addMODT = false
                modtPercentInput = "0"
                addLoanInsurance = false
                loanInsurancePercentInput = "0"
                legalFeesInput = "0"
                cibilReportFeeInput = "0"
                applyInterestGst = false
                
                // tax helpers
                personalLoanUsedForRepair = false
                personalLoanUsedForBusiness = false
                carLoanUsedForBusiness = false
            }
            LoanType.PERSONAL -> {
                principalInput = "0"
                interestRateInput = "0"
                tenureInput = "0"
                isTenureYears = true
                processingFeePercentInput = "0"
                stampDutyInput = "0"
                interestType = InterestType.REDUCING
                addMODT = false
                modtPercentInput = "0"
                addLoanInsurance = true
                loanInsurancePercentInput = "0"
                legalFeesInput = "0"
                cibilReportFeeInput = "0"
                applyInterestGst = false
                
                // tax helpers
                personalLoanUsedForRepair = false
                personalLoanUsedForBusiness = false
                carLoanUsedForBusiness = false
            }
            LoanType.EDUCATION -> {
                principalInput = "0"
                interestRateInput = "0"
                tenureInput = "0"
                isTenureYears = true
                processingFeePercentInput = "0"
                stampDutyInput = "0"
                interestType = InterestType.REDUCING
                addMODT = false
                modtPercentInput = "0"
                addLoanInsurance = true
                loanInsurancePercentInput = "0"
                legalFeesInput = "0"
                cibilReportFeeInput = "0"
                applyInterestGst = false

                // tax helpers
                personalLoanUsedForRepair = false
                personalLoanUsedForBusiness = false
                carLoanUsedForBusiness = false
            }
            LoanType.CUSTOM -> {
                // Keep existing numbers but open controls
            }
        }
    }

    // Parse the inputs safely
    val principal = principalInput.toDoubleOrNull() ?: 0.0
    val interestRate = interestRateInput.toDoubleOrNull() ?: 0.0
    val tenureInt = tenureInput.toIntOrNull() ?: 0
    val months = if (isTenureYears) tenureInt * 12 else tenureInt
    val processingFeePercent = processingFeePercentInput.toDoubleOrNull() ?: 0.0
    val stampDuty = stampDutyInput.toDoubleOrNull() ?: 0.0

    // Hidden Fees & GST inputs
    val loanInsurancePercent = loanInsurancePercentInput.toDoubleOrNull() ?: 0.0
    val legalFeesBase = legalFeesInput.toDoubleOrNull() ?: 0.0
    val cibilReportFeeBase = cibilReportFeeInput.toDoubleOrNull() ?: 0.0
    val modtPercent = modtPercentInput.toDoubleOrNull() ?: 0.0

    // Indian TAX Context: Standard GST is 18% on financial services/fees/charges
    val processingFeeBase = principal * (processingFeePercent / 100.0)
    val processingFeeGst = processingFeeBase * 0.18

    val modtBase = if (addMODT) principal * (modtPercent / 100.0) else 0.0
    val modtGst = modtBase * 0.18

    val legalFeesGst = legalFeesBase * 0.18
    val cibilReportFeeGstValue = cibilReportFeeBase * 0.18

    val loanInsuranceBase = if (addLoanInsurance) principal * (loanInsurancePercent / 100.0) else 0.0
    val loanInsuranceGst = loanInsuranceBase * 0.18

    // Total Upfront Fees & Taxes (all processing fees, stamp duty, MODT, CIBIL, Insurance)
    val totalUpfrontFeesAndTaxesBase = processingFeeBase + stampDuty + modtBase + legalFeesBase + cibilReportFeeBase + loanInsuranceBase
    val totalUpfrontGst = processingFeeGst + modtGst + legalFeesGst + cibilReportFeeGstValue + loanInsuranceGst
    val totalFeesAndTaxes = totalUpfrontFeesAndTaxesBase + totalUpfrontGst
    
    // Disbursement detail
    val netDisbursedAmount = if (deductFeesFromDisbursement) {
        (principal - totalFeesAndTaxes).coerceAtLeast(0.0)
    } else {
        principal
    }

    // Calculations based on payment compounding type
    val emi: Double
    val totalInterestPayable: Double
    val amortizationSchedule = mutableListOf<AmortizationPeriod>()
    val interestGstRate = if (applyInterestGst) 0.18 else 0.0

    if (months > 0 && principal > 0) {
        if (interestType == InterestType.REDUCING) {
            val r = (interestRate / 12.0) / 100.0
            if (r == 0.0) {
                emi = principal / months
                totalInterestPayable = 0.0
                var currentOutstanding = principal
                for (m in 1..months) {
                    val pPaid = emi
                    val closing = (currentOutstanding - pPaid).coerceAtLeast(0.0)
                    amortizationSchedule.add(
                        AmortizationPeriod(m, currentOutstanding, emi, pPaid, 0.0, closing)
                    )
                    currentOutstanding = closing
                }
            } else {
                val base = Math.pow(1.0 + r, months.toDouble())
                emi = (principal * r * base) / (base - 1.0)
                totalInterestPayable = (emi * months) - principal

                var currentOutstanding = principal
                for (m in 1..months) {
                    val interestPaid = currentOutstanding * r
                    val interestGstPaid = interestPaid * interestGstRate
                    var principalPaid = emi - interestPaid
                    if (principalPaid > currentOutstanding || m == months) {
                        principalPaid = currentOutstanding
                    }
                    val closing = (currentOutstanding - principalPaid).coerceAtLeast(0.0)
                    amortizationSchedule.add(
                        AmortizationPeriod(
                            periodNumber = m,
                            openingBalance = currentOutstanding,
                            emiPaid = principalPaid + interestPaid + interestGstPaid,
                            principalRepaid = principalPaid,
                            interestPaid = interestPaid,
                            closingBalance = closing
                        )
                    )
                    currentOutstanding = closing
                }
            }
        } else {
            // Flat Interest rates
            totalInterestPayable = principal * (interestRate / 100.0) * (months / 12.0)
            val totalRepayment = principal + totalInterestPayable
            emi = totalRepayment / months
            val interestPerMonth = totalInterestPayable / months
            val principalPerMonth = principal / months

            var currentOutstanding = principal
            for (m in 1..months) {
                var principalPaid = principalPerMonth
                if (principalPaid > currentOutstanding || m == months) {
                    principalPaid = currentOutstanding
                }
                val interestGstPaid = interestPerMonth * interestGstRate
                val closing = (currentOutstanding - principalPaid).coerceAtLeast(0.0)
                amortizationSchedule.add(
                    AmortizationPeriod(
                        periodNumber = m,
                        openingBalance = currentOutstanding,
                        emiPaid = emi + interestGstPaid,
                        principalRepaid = principalPaid,
                        interestPaid = interestPerMonth,
                        closingBalance = closing
                    )
                )
                currentOutstanding = closing
            }
        }
    } else {
        emi = 0.0
        totalInterestPayable = 0.0
    }

    val totalInterestGst = totalInterestPayable * interestGstRate
    val totalCostOfLoan = principal + totalInterestPayable + totalFeesAndTaxes + totalInterestGst

    // Calculate Equivalent Reducing Balance Rate (IRR) if Flat is selected
    val equivalentReducingRate = if (interestType == InterestType.FLAT && emi > 0) {
        calculateReducingRateFromEmi(principal, emi, months)
    } else {
        interestRate
    }

    // Calculate True APR (Annual Percentage Rate inclusive of GST, fees, and charges)
    // APR represents true expense of loan taking into account all the frontend fees
    val trueApr = if (emi > 0 && totalFeesAndTaxes > 0) {
        val principalNetOfFees = principal - totalFeesAndTaxes
        if (principalNetOfFees > 0) {
            calculateReducingRateFromEmi(principalNetOfFees, emi, months)
        } else {
            equivalentReducingRate
        }
    } else {
        equivalentReducingRate
    }

    // Year-wise schedule calculation
    val yearlySchedule = mutableListOf<AmortizationYear>()
    if (amortizationSchedule.isNotEmpty()) {
        val chunks = amortizationSchedule.chunked(12)
        chunks.forEachIndexed { index, monthsList ->
            val yrNumber = index + 1
            val opBal = monthsList.first().openingBalance
            val yrEmiSum = monthsList.sumOf { it.emiPaid }
            val yrPrinSum = monthsList.sumOf { it.principalRepaid }
            val yrIntSum = monthsList.sumOf { it.interestPaid }
            val clBal = monthsList.last().closingBalance
            yearlySchedule.add(
                AmortizationYear(
                    yearNumber = yrNumber,
                    openingBalance = opBal,
                    totalEmiPaid = yrEmiSum,
                    totalPrincipalRepaid = yrPrinSum,
                    totalInterestPaid = yrIntSum,
                    closingBalance = clBal
                )
            )
        }
    }

    val taxRate = (taxBracketPercentInput.toDoubleOrNull() ?: 0.0) / 100.0
    val cessRate = 0.04 // Standard 4% India Health & Education Cess on income tax
    val effectiveTaxRate = taxRate * (1.0 + cessRate)

    // Calculate limit deductions for Section 80C
    val other80CDeduction = if (useOther80CContributions) (other80CAmountInput.toDoubleOrNull() ?: 0.0) else 0.0
    val remaining80CLimit = (150000.0 - other80CDeduction).coerceAtLeast(0.0)

    val yearlyTaxSavingsList = yearlySchedule.map { item ->
        var eligibleDeduction = 0.0
        
        when (loanType) {
            LoanType.HOME -> {
                // Section 24b - Interest deduction on home loan capped at 2L for self-occupied property
                val interestDeduction = (item.totalInterestPaid).coerceAtMost(200000.0)
                
                // Section 80C - Principal repayment capped at remaining 80C limit (which is overall 1.5L ceiling)
                // Includes stamp duty only in Year 1
                val principalWithStamp = item.totalPrincipalRepaid + (if (item.yearNumber == 1) stampDuty else 0.0)
                val principalDeduction = principalWithStamp.coerceAtMost(remaining80CLimit)
                
                eligibleDeduction = interestDeduction + principalDeduction
            }
            LoanType.EDUCATION -> {
                // Section 80E - 100% deduction of interest paid for 8 consecutive years (no capping)
                if (item.yearNumber <= 8) {
                    eligibleDeduction = item.totalInterestPaid
                }
            }
            LoanType.PERSONAL -> {
                if (personalLoanUsedForRepair) {
                    // Section 24b - Interest on loans taken for house repair/reconstruction is capped at ₹30,000 per year
                    eligibleDeduction = (item.totalInterestPaid).coerceAtMost(30000.0)
                } else if (personalLoanUsedForBusiness) {
                    // Section 36(1)(iii) - Interest can be deducted as business expense under regular profit/loss computation
                    eligibleDeduction = item.totalInterestPaid
                }
            }
            LoanType.CAR -> {
                if (carLoanUsedForBusiness) {
                    // Section 36(1)(iii) - Interest can be deducted as business expense (if car is used for business purposes)
                    eligibleDeduction = item.totalInterestPaid
                }
            }
            else -> {
                eligibleDeduction = 0.0
            }
        }
        
        if (selectedTaxRegimeOld) eligibleDeduction * effectiveTaxRate else 0.0
    }

    val totalLifetimeTaxSavings = yearlyTaxSavingsList.sum()
    val netEffectiveLoanCost = (totalCostOfLoan - totalLifetimeTaxSavings).coerceAtLeast(0.0)

    // Indian Income Tax Planner shared calculations
    val annualIncome = annualIncomeInput.toDoubleOrNull() ?: 0.0
    val standardDeductionNew = if (includeStandardDeduction) 75000.0 else 0.0
    val standardDeductionOld = if (includeStandardDeduction) 50000.0 else 0.0
    
    val basicSalaryVal = basicSalaryInput.toDoubleOrNull() ?: 0.0
    val hraReceivedVal = hraReceivedInput.toDoubleOrNull() ?: 0.0
    val rentPaidVal = monthlyRentPaidInput.toDoubleOrNull() ?: 0.0
    val hraExemption = if (includeHraCalculator) calculateHraExemption(basicSalaryVal, hraReceivedVal, rentPaidVal, liveInMetro) else 0.0
    
    val other80CDeductionValue = other80CAmountInput.toDoubleOrNull() ?: 0.0
    val medicalInsuranceValue = medicalInsuranceInput.toDoubleOrNull() ?: 0.0
    
    // Year 1 interest and principal from current loan calculator
    val year1Interest = yearlySchedule.firstOrNull()?.totalInterestPaid ?: 0.0
    val year1PrincipalAndStamp = (yearlySchedule.firstOrNull()?.totalPrincipalRepaid ?: 0.0) + (stampDutyInput.toDoubleOrNull() ?: 0.0)
    
    // Eligible loan deductions for Year 1 (applicable to the Old Regime Planner)
    val loan80CExemption = if (applyLoanDeductionsToTaxPlanner && loanType == LoanType.HOME) {
        year1PrincipalAndStamp
    } else 0.0
    
    val loanInterestExemption24b = if (applyLoanDeductionsToTaxPlanner) {
        when {
            loanType == LoanType.HOME -> year1Interest.coerceAtMost(200000.0)
            loanType == LoanType.PERSONAL && personalLoanUsedForRepair -> year1Interest.coerceAtMost(30000.0)
            else -> 0.0
        }
    } else 0.0
    
    val loanInterestExemption80E = if (applyLoanDeductionsToTaxPlanner && loanType == LoanType.EDUCATION) {
        year1Interest
    } else 0.0
    
    val loanInterestBusinessExemption = if (applyLoanDeductionsToTaxPlanner) {
        when {
            loanType == LoanType.PERSONAL && personalLoanUsedForBusiness -> year1Interest
            loanType == LoanType.CAR && carLoanUsedForBusiness -> year1Interest
            else -> 0.0
        }
    } else 0.0
    
    // Total Chapter VI-A & Other exclusions for Old Regime and New Regime
    val totalPlanner80CDeduction = (other80CDeductionValue + loan80CExemption).coerceAtMost(150000.0)
    val totalPlanner80DDeduction = medicalInsuranceValue.coerceAtMost(75000.0)
    
    val taxableIncomeOld = (annualIncome - standardDeductionOld - hraExemption - totalPlanner80CDeduction - totalPlanner80DDeduction - loanInterestExemption24b - loanInterestExemption80E - loanInterestBusinessExemption).coerceAtLeast(0.0)
    val taxableIncomeNew = (annualIncome - standardDeductionNew).coerceAtLeast(0.0)
    
    val taxResultOld = calculateOldRegimeTax(taxableIncomeOld)
    val taxResultNew = calculateNewRegimeTax(taxableIncomeNew)
    
    // Calculate Old Regime tax WITHOUT the loan deduction to highlight the loan interest benefit
    val taxableIncomeOldNoLoan = (annualIncome - standardDeductionOld - hraExemption - (other80CDeductionValue).coerceAtMost(150000.0) - totalPlanner80DDeduction).coerceAtLeast(0.0)
    val taxResultOldNoLoan = calculateOldRegimeTax(taxableIncomeOldNoLoan)
    val savingsPurelyFromLoan = (taxResultOldNoLoan.totalTax - taxResultOld.totalTax).coerceAtLeast(0.0)

    // Primary Scrolling Column for Scaffold Body
    LazyColumn(
        modifier = modifier
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Payments Icon",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "RupeeLoan",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "INDIA CREDIT SUITE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                
                // Quick Share Action for Loan details
                IconButton(
                    onClick = {
                        val shareText = """
                            🇮🇳 *Smart Loan & Tax Calculation Summary*
                            • Loan Type: ${loanType.name} (${interestType.name} Balance)
                            • Principal Amount: ${formatIndianCurrency(principal)} (${formatIndianAbbreviation(principal)})
                            • Interest Rate: $interestRate% p.a.
                            • Tenure: $tenureInt ${if (isTenureYears) "Years" else "Months"}
                            • Monthly EMI: ${formatIndianCurrency(emi)}
                            • Total Interest: ${formatIndianCurrency(totalInterestPayable)}
                            • Taxes & Fees (Incl. GST): ${formatIndianCurrency(totalFeesAndTaxes)}
                            • Total Repayment: ${formatIndianCurrency(principal + totalInterestPayable)}
                            • True APR (with Fees): ${String.format("%.2f%%", trueApr)}
                            • Outflow Cost of Loan: ${formatIndianCurrency(totalCostOfLoan)}
                            • Lifetime IT Tax Saved: ${formatIndianCurrency(totalLifetimeTaxSavings)}
                            • Net Effective Loan Cost: ${formatIndianCurrency(netEffectiveLoanCost)}
                            Calculated with RupeeLoan App.
                        """.trimIndent()
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, shareText)
                            type = "text/plain"
                        }
                        val shareIntent = Intent.createChooser(sendIntent, "Share Loan Analysis")
                        context.startActivity(shareIntent)
                    },
                    modifier = Modifier
                        .testTag("share_button")
                        .size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share calculation results",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Section 1.1: Top-Level Suite Tabs (Premium Segmented Control design)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, BorderColor.copy(alpha = 0.25f)),
                colors = CardDefaults.cardColors(containerColor = HeaderBackground)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val isLoanTab = selectedTab == 0
                    val isTaxTab = selectedTab == 1

                    val loanBg by animateColorAsState(if (isLoanTab) MaterialTheme.colorScheme.primary else Color.Transparent)
                    val loanContent by animateColorAsState(if (isLoanTab) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
                    val loanBorderColor by animateColorAsState(if (isLoanTab) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else Color.Transparent)

                    val taxBg by animateColorAsState(if (isTaxTab) MaterialTheme.colorScheme.primary else Color.Transparent)
                    val taxContent by animateColorAsState(if (isTaxTab) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
                    val taxBorderColor by animateColorAsState(if (isTaxTab) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else Color.Transparent)

                    // Tab 1: Loan Credit
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(loanBg)
                            .border(BorderStroke(1.dp, loanBorderColor), RoundedCornerShape(18.dp))
                            .clickable { selectedTab = 0 }
                            .testTag("tab_loans_button")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                imageVector = Icons.Default.Home, 
                                contentDescription = "Loans", 
                                tint = loanContent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Credit Loan Suite", 
                                fontSize = 13.sp, 
                                fontWeight = FontWeight.Bold,
                                color = loanContent
                            )
                        }
                    }

                    // Tab 2: Tax Calculator
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(taxBg)
                            .border(BorderStroke(1.dp, taxBorderColor), RoundedCornerShape(18.dp))
                            .clickable { selectedTab = 1 }
                            .testTag("tab_taxes_button")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                imageVector = Icons.Default.Info, 
                                contentDescription = "Tax Planner", 
                                tint = taxContent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "India Tax Planner", 
                                fontSize = 13.sp, 
                                fontWeight = FontWeight.Bold,
                                color = taxContent
                            )
                        }
                    }
                }
            }
        }

        if (selectedTab == 0) {
            // Section 1: Loan Preset Selector Cards
            item {
                LoanTypeSelector(
                    selectedType = loanType,
                    onSelected = { loanType = it }
                )
            }

        // Section 2: Input Sliders & Fields
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, BorderColor.copy(alpha = 0.5f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Adjust Parameters",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    // Principal Field and Preset row
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Loan Principal",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                            val wordRepresentation = formatIndianAbbreviation(principal)
                            Text(
                                text = if (wordRepresentation.isNotEmpty()) "($wordRepresentation)" else "",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = principalInput,
                            onValueChange = {
                                if (it.all { char -> char.isDigit() }) {
                                    principalInput = it
                                }
                            },
                            prefix = { Text("₹ ") },
                            placeholder = { Text("0") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("principal_input")
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Slider(
                            value = principal.coerceAtLeast(0.0).toFloat(),
                            onValueChange = { principalInput = Math.round(it).toString() },
                            valueRange = 0f..15000000f, // 0 to 1.5 Crores
                            modifier = Modifier.testTag("principal_slider")
                        )
                        
                        // Smart presets for Principal in India Context
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val presets = when (loanType) {
                                LoanType.HOME -> listOf("15 L", "30 L", "50 L", "1 Cr")
                                LoanType.CAR -> listOf("4 L", "8 L", "15 L", "25 L")
                                LoanType.PERSONAL -> listOf("50 K", "1 L", "3 L", "5 L")
                                LoanType.EDUCATION -> listOf("4 L", "8 L", "15 L", "35 L")
                                LoanType.CUSTOM -> listOf("2 L", "10 L", "50 L", "1 Cr")
                            }
                            presets.forEach { preset ->
                                val actualVal = when {
                                    preset.endsWith("K") -> preset.replace(" K", "").toDouble() * 1000
                                    preset.endsWith("L") -> preset.replace(" L", "").toDouble() * 100000
                                    preset.endsWith("Cr") -> preset.replace(" Cr", "").toDouble() * 10000000
                                    else -> 0.0
                                }
                                SuggestionChip(
                                    onClick = { principalInput = actualVal.toLong().toString() },
                                    label = { Text(preset) },
                                    modifier = Modifier.height(32.dp)
                                )
                            }
                        }
                    }

                    // Interest rate Section
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Interest Rate (% p.a.)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val currentRate = interestRate
                                IconButton(
                                    onClick = {
                                        val next = (currentRate - 0.25).coerceAtLeast(1.0)
                                        interestRateInput = String.format("%.2f", next)
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Text(
                                        text = "—",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(bottom = 2.dp)
                                    )
                                }
                                Text(
                                    text = "${interestRate}%",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 15.sp
                                )
                                IconButton(
                                    onClick = {
                                        val next = (currentRate + 0.25).coerceAtMost(25.0)
                                        interestRateInput = String.format("%.2f", next)
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.Add, "Increase", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Slider(
                            value = interestRate.coerceIn(0.0, 25.0).toFloat(),
                            onValueChange = { interestRateInput = String.format("%.2f", it) },
                            valueRange = 0.0f..25.0f,
                            modifier = Modifier.testTag("interest_slider")
                        )
                    }

                    // Tenure input Section
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isTenureYears) "Tenure (Years)" else "Tenure (Months)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                            val yearsBgColor by animateColorAsState(
                                targetValue = if (isTenureYears) MaterialTheme.colorScheme.primary else Color.Transparent,
                                animationSpec = tween(durationMillis = 150),
                                label = "yearsBg"
                            )
                            val yearsTextColor by animateColorAsState(
                                targetValue = if (isTenureYears) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                animationSpec = tween(durationMillis = 150),
                                label = "yearsText"
                            )
                            val monthsBgColor by animateColorAsState(
                                targetValue = if (!isTenureYears) MaterialTheme.colorScheme.primary else Color.Transparent,
                                animationSpec = tween(durationMillis = 150),
                                label = "monthsBg"
                            )
                            val monthsTextColor by animateColorAsState(
                                targetValue = if (!isTenureYears) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                animationSpec = tween(durationMillis = 150),
                                label = "monthsText"
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                            ) {
                                Text(
                                    text = "Years",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = yearsTextColor,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(yearsBgColor)
                                        .clickable {
                                            val currentVal = tenureInput.toIntOrNull() ?: 0
                                            if (!isTenureYears) {
                                                val years = (currentVal / 12).coerceAtLeast(0)
                                                tenureInput = years.toString()
                                            }
                                            isTenureYears = true
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                                Text(
                                    text = "Months",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = monthsTextColor,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(monthsBgColor)
                                        .clickable {
                                            val currentVal = tenureInput.toIntOrNull() ?: 0
                                            if (isTenureYears) {
                                                val monthsVal = currentVal * 12
                                                tenureInput = monthsVal.toString()
                                            }
                                            isTenureYears = false
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = tenureInput,
                            onValueChange = {
                                if (it.all { char -> char.isDigit() }) tenureInput = it
                            },
                            suffix = { Text(if (isTenureYears) "Y" else "M") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tenure_input")
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        val maxSlideVal = if (isTenureYears) 30f else 360f
                        Slider(
                            value = tenureInt.coerceIn(0, maxSlideVal.toInt()).toFloat(),
                            onValueChange = { tenureInput = Math.round(it).toString() },
                            valueRange = 0f..maxSlideVal,
                            modifier = Modifier.testTag("tenure_slider")
                        )
                    }

                    // Interest Compositions: Reducing Balance vs Flat Rate
                    Column {
                        Text(
                            text = "Repayment Rest Scheme",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        val isReducing = interestType == InterestType.REDUCING
                        val reducingContainerColor by animateColorAsState(
                            targetValue = if (isReducing) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                            animationSpec = tween(durationMillis = 200, easing = LinearOutSlowInEasing),
                            label = "reducingContainer"
                        )
                        val reducingContentColor by animateColorAsState(
                            targetValue = if (isReducing) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                            animationSpec = tween(durationMillis = 200, easing = LinearOutSlowInEasing),
                            label = "reducingContent"
                        )

                        val flatContainerColor by animateColorAsState(
                            targetValue = if (!isReducing) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                            animationSpec = tween(durationMillis = 200, easing = LinearOutSlowInEasing),
                            label = "flatContainer"
                        )
                        val flatContentColor by animateColorAsState(
                            targetValue = if (!isReducing) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                            animationSpec = tween(durationMillis = 200, easing = LinearOutSlowInEasing),
                            label = "flatContent"
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { interestType = InterestType.REDUCING },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = reducingContainerColor,
                                    contentColor = reducingContentColor
                                )
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Reducing Rest", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Standard / EIR", fontSize = 10.sp)
                                }
                            }

                            Button(
                                onClick = { interestType = InterestType.FLAT },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = flatContainerColor,
                                    contentColor = flatContentColor
                                )
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Flat Interest", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Advertising Base", fontSize = 10.sp)
                                }
                            }
                        }

                        // Dynamic Interactive Comparison & Adjustment Studio when FLAT rate is checked
                        AnimatedVisibility(
                            visible = interestType == InterestType.FLAT,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column {
                                Spacer(modifier = Modifier.height(12.dp))
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f)),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Warning,
                                                contentDescription = "Alert on flat rate conversion",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = "Flat Interest Conversion Studio",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }

                                        Text(
                                            text = "Flat rates can be misleading! Use either of the sliders below to adjust and see how flat rates and reducing rates directly recalculate each other:",
                                            fontSize = 11.sp,
                                            lineHeight = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                        )

                                        Divider(color = MaterialTheme.colorScheme.error.copy(alpha = 0.15f))

                                        // SLIDER 1: ADVERTISE FLAT INT RATE
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Adjust Flat Interest Rate",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = "${String.format("%.2f", interestRate)}% Flat",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            Slider(
                                                value = interestRate.coerceIn(0.0, 25.0).toFloat(),
                                                onValueChange = {
                                                    interestRateInput = String.format("%.2f", it)
                                                },
                                                valueRange = 0.0f..25.0f,
                                                colors = SliderDefaults.colors(
                                                    thumbColor = MaterialTheme.colorScheme.primary,
                                                    activeTrackColor = MaterialTheme.colorScheme.primary
                                                )
                                            )
                                            Text(
                                                text = "Setting a Flat rate of ${String.format("%.2f", interestRate)}% is equivalent to paying a true ${String.format("%.2f", equivalentReducingRate)}% Reducing rate.",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))

                                        // SLIDER 2: REDUCING RATE SLIDER
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Adjust Equivalent Reducing Rate (True EIR)",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = SophisticatedPurple
                                                )
                                                Text(
                                                    text = "${String.format("%.2f", equivalentReducingRate)}% Reducing",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = SophisticatedPurple
                                                )
                                            }
                                            Slider(
                                                value = equivalentReducingRate.coerceIn(0.0, 25.0).toFloat(),
                                                onValueChange = { targetReducing ->
                                                    val calculatedFlat = calculateFlatRateFromReducing(principal, targetReducing.toDouble(), months)
                                                    interestRateInput = String.format("%.2f", calculatedFlat)
                                                },
                                                valueRange = 0.0f..25.0f,
                                                colors = SliderDefaults.colors(
                                                    thumbColor = SophisticatedPurple,
                                                    activeTrackColor = SophisticatedPurple
                                                )
                                            )
                                            Text(
                                                text = "Slide this to dynamically find and input the exact Flat rate needed to achieve a standard ${String.format("%.2f", equivalentReducingRate)}% Reducing rate.",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section 3: Advanced Fees & India GST Toggle
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, BorderColor.copy(alpha = 0.4f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showFeesDetails = !showFeesDetails }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Taxes",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text("Indian Setup Taxes & Hidden Fees", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("Total Upfront & Taxes: ${formatIndianCurrency(totalFeesAndTaxes)}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            }
                        }
                        Icon(
                            imageVector = if (showFeesDetails) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = "Expand taxes"
                        )
                    }

                    AnimatedVisibility(
                        visible = showFeesDetails,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(16.dp))
                            Divider()
                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "UPFRONT FEES & CHARGES",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                // Processing Fee Percentage Input
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Bank Processing Fee (%)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text("Base fee: ${formatIndianCurrency(processingFeeBase)}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                    }
                                    Box(modifier = Modifier.width(100.dp)) {
                                        OutlinedTextField(
                                            value = processingFeePercentInput,
                                            onValueChange = { processingFeePercentInput = it },
                                            suffix = { Text("%") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp, textAlign = TextAlign.End)
                                        )
                                    }
                                }

                                // Stamp Duty / Admin Fee
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Stamp Duty Charges", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text("Flat state/govt agreement stamp cost", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                    }
                                    Box(modifier = Modifier.width(110.dp)) {
                                        OutlinedTextField(
                                            value = stampDutyInput,
                                            onValueChange = { stampDutyInput = it },
                                            prefix = { Text("₹") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp, textAlign = TextAlign.End)
                                        )
                                    }
                                }

                                // MODT charge toggle and percentage (Memorandum of Deposit of Title Deeds)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("MODT Registry Charges", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text("Deposit of title deeds (Home Loans). Calculates: ${formatIndianCurrency(modtBase)}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (addMODT) {
                                            Box(modifier = Modifier.width(80.dp)) {
                                                OutlinedTextField(
                                                    value = modtPercentInput,
                                                    onValueChange = { modtPercentInput = it },
                                                    suffix = { Text("%") },
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    singleLine = true,
                                                    textStyle = LocalTextStyle.current.copy(fontSize = 11.sp, textAlign = TextAlign.End)
                                                )
                                            }
                                        }
                                        Switch(
                                            checked = addMODT,
                                            onCheckedChange = { addMODT = it }
                                        )
                                    }
                                }

                                // Loan Insurance / Credit Protect premium input and toggle
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Loan Insurance Premium", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text("Secures outstanding amount. Calculates: ${formatIndianCurrency(loanInsuranceBase)}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (addLoanInsurance) {
                                            Box(modifier = Modifier.width(80.dp)) {
                                                OutlinedTextField(
                                                    value = loanInsurancePercentInput,
                                                    onValueChange = { loanInsurancePercentInput = it },
                                                    suffix = { Text("%") },
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    singleLine = true,
                                                    textStyle = LocalTextStyle.current.copy(fontSize = 11.sp, textAlign = TextAlign.End)
                                                )
                                            }
                                        }
                                        Switch(
                                            checked = addLoanInsurance,
                                            onCheckedChange = { addLoanInsurance = it }
                                        )
                                    }
                                }

                                // Legal & Technical Evaluation Fee
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Legal & Tech Verification Fees", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text("Flat checks done by advocates/surveyors", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                    }
                                    Box(modifier = Modifier.width(100.dp)) {
                                        OutlinedTextField(
                                            value = legalFeesInput,
                                            onValueChange = { legalFeesInput = it },
                                            prefix = { Text("₹") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp, textAlign = TextAlign.End)
                                        )
                                    }
                                }

                                // CIBIL Score Fetch Fee
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("CIBIL Report Fetch Fee", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text("Credit bureau assessment rate", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                    }
                                    Box(modifier = Modifier.width(100.dp)) {
                                        OutlinedTextField(
                                            value = cibilReportFeeInput,
                                            onValueChange = { cibilReportFeeInput = it },
                                            prefix = { Text("₹") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp, textAlign = TextAlign.End)
                                        )
                                    }
                                }

                                Divider()

                                // Section for GST Breakdown
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "GOVERNMENT INDIRECT TAXES & GST",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        letterSpacing = 1.sp
                                    )
                                    
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("GST rate: 18%", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }
                                }

                                // Apply GST on Interest Toggle
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.04f))
                                        .padding(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1.5f)) {
                                            Text("Apply GST on Monthly Interest", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            Text("Banks/housing finance loans are GST-exempt on interest. Applied on P2P/NBFCs or default penal rates.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                        }
                                        Switch(
                                            checked = applyInterestGst,
                                            onCheckedChange = { applyInterestGst = it }
                                        )
                                    }
                                    
                                    if (applyInterestGst) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Calculated Total GST on Interest:", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
                                            Text(
                                                text = formatIndianCurrency(totalInterestGst),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }

                                // Live dynamic list of GST components
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(1.dp, BorderColor.copy(alpha = 0.3f))
                                        .padding(12.dp)
                                ) {
                                    Text("GST Collection breakdown", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    
                                    val upfrontGstItems = listOf(
                                        "GST on Processing Fee" to processingFeeGst,
                                        "GST on MODT Deeds" to modtGst,
                                        "GST on Loan Insurance" to loanInsuranceGst,
                                        "GST on Legal technical checks" to legalFeesGst,
                                        "GST on Credit Bureau (CIBIL)" to cibilReportFeeGstValue
                                    ).filter { it.second > 0 }

                                    upfrontGstItems.forEach { item ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(item.first, fontSize = 11.sp, color = TextSecondary)
                                            Text(formatIndianCurrency(item.second), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                        }
                                    }

                                    if (applyInterestGst) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("GST on Monthly Interest Payments (Accumulated)", fontSize = 11.sp, color = TextSecondary)
                                            Text(formatIndianCurrency(totalInterestGst), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                        }
                                    }

                                    Divider()
                                    
                                    val accumulatedGstSum = totalUpfrontGst + totalInterestGst
                                    
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Total GST collected by Government:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Text(formatIndianCurrency(accumulatedGstSum), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondary))
                                            Text("CGST (Central Tax 9%)", fontSize = 10.sp, color = TextSecondary)
                                        }
                                        Text(formatIndianCurrency(accumulatedGstSum / 2.0), fontSize = 10.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(MaterialTheme.colorScheme.tertiary))
                                            Text("SGST (State Tax 9%)", fontSize = 10.sp, color = TextSecondary)
                                        }
                                        Text(formatIndianCurrency(accumulatedGstSum / 2.0), fontSize = 10.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
                                    }
                                }

                                Divider()

                                // Deduct from Disbursement toggle
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Deduct upfront setup costs from loan", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text("Net amount ₹${formatIndianAbbreviation(netDisbursedAmount)} disbursed into account", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                    }
                                    Switch(
                                        checked = deductFeesFromDisbursement,
                                        onCheckedChange = { deductFeesFromDisbursement = it }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section 4: Visual Dashboard with Donut Chart
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, SophisticatedPurple.copy(alpha = 0.2f)),
                colors = CardDefaults.cardColors(containerColor = VisualizationBackground)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Cost Breakdown Dashboard",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Flex Donut plot
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(200.dp)
                            .padding(8.dp)
                    ) {
                        val totalElements = principal + totalInterestPayable + totalFeesAndTaxes + totalInterestGst
                        val targetPrincipalSweep = if (totalElements > 0) ((principal / totalElements) * 360f).toFloat() else 0f
                        val targetInterestSweep = if (totalElements > 0) ((totalInterestPayable / totalElements) * 360f).toFloat() else 0f
                        val targetFeesSweep = if (totalElements > 0) (((totalFeesAndTaxes + totalInterestGst) / totalElements) * 360f).toFloat() else 0f

                        val principalSweep by animateFloatAsState(
                            targetValue = targetPrincipalSweep,
                            animationSpec = spring(stiffness = Spring.StiffnessLow),
                            label = "principalSweep"
                        )
                        val interestSweep by animateFloatAsState(
                            targetValue = targetInterestSweep,
                            animationSpec = spring(stiffness = Spring.StiffnessLow),
                            label = "interestSweep"
                        )
                        val feesSweep by animateFloatAsState(
                            targetValue = targetFeesSweep,
                            animationSpec = spring(stiffness = Spring.StiffnessLow),
                            label = "feesSweep"
                        )

                        Canvas(modifier = Modifier.size(170.dp)) {
                            if (totalElements > 0) {
                                // Drawing arcs with dynamic beautiful colors defined in Palette
                                drawArc(
                                    color = SophisticatedPurple,
                                    startAngle = -90f,
                                    sweepAngle = principalSweep,
                                    useCenter = false,
                                    style = Stroke(width = 32f, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = SophisticatedLilac,
                                    startAngle = -90f + principalSweep,
                                    sweepAngle = interestSweep,
                                    useCenter = false,
                                    style = Stroke(width = 30f, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = SophisticatedPink,
                                    startAngle = -90f + principalSweep + interestSweep,
                                    sweepAngle = feesSweep,
                                    useCenter = false,
                                    style = Stroke(width = 28f, cap = StrokeCap.Round)
                                )
                            }
                        }

                        // Center values inside donut
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "MONTHLY EMI",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                            Text(
                                text = formatIndianCurrency(emi),
                                fontSize = 21.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "over $tenureInt ${if (isTenureYears) "Y" else "M"}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                    }

                    // Colored Legends with values
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        maxItemsInEachRow = 3,
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        LegendItem(color = SophisticatedPurple, label = "Principal", amount = principal)
                        LegendItem(color = SophisticatedLilac, label = "Interest", amount = totalInterestPayable)
                        LegendItem(color = SophisticatedPink, label = "Taxes/Fees", amount = totalFeesAndTaxes + totalInterestGst)
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(16.dp))

                    // Grid of full cost outcomes
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            DashboardMetricCard(
                                title = "Net Disbursed",
                                value = formatIndianCurrency(netDisbursedAmount),
                                subtitle = "In Bank Account",
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            DashboardMetricCard(
                                title = "Total Repayable",
                                value = formatIndianCurrency(principal + totalInterestPayable + totalInterestGst),
                                subtitle = "EMI Aggregate",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            DashboardMetricCard(
                                title = "Effective APR",
                                value = String.format("%.2f%%", trueApr),
                                subtitle = "Inclusive of Fees",
                                highlight = true,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            DashboardMetricCard(
                                title = "Total Cost (Net)",
                                value = formatIndianCurrency(totalCostOfLoan),
                                subtitle = "Outflow Sum",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Section 4.5: Indian Income Tax Savings Estimator
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showTaxDetails = !showTaxDetails }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Tax Benefits",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                val savingsPreview = if (totalLifetimeTaxSavings > 0) {
                                    "Save ${formatIndianCurrency(totalLifetimeTaxSavings)} overall!"
                                } else {
                                    if (selectedTaxRegimeOld) "View tax savings details" else "No benefits in New Tax Regime"
                                }
                                Text("🇮🇳 Income Tax Deductions", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(savingsPreview, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Icon(
                            imageVector = if (showTaxDetails) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = "Expand taxes"
                        )
                    }

                    AnimatedVisibility(
                        visible = showTaxDetails,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(16.dp))
                            Divider()
                            Spacer(modifier = Modifier.height(16.dp))

                            // Regime Selector (Old vs New)
                            Text(
                                text = "SELECT INCOME TAX REGIME",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val oldBgColor by animateColorAsState(if (selectedTaxRegimeOld) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                                val oldContentColor by animateColorAsState(if (selectedTaxRegimeOld) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary)
                                val newBgColor by animateColorAsState(if (!selectedTaxRegimeOld) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                                val newContentColor by animateColorAsState(if (!selectedTaxRegimeOld) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary)

                                Button(
                                    onClick = { selectedTaxRegimeOld = true },
                                    modifier = Modifier.weight(1f).height(40.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = oldBgColor, contentColor = oldContentColor)
                                ) {
                                    Text("Old Regime", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = { selectedTaxRegimeOld = false },
                                    modifier = Modifier.weight(1f).height(40.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = newBgColor, contentColor = newContentColor)
                                ) {
                                    Text("New Regime (115BAC)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            if (!selectedTaxRegimeOld) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.15f)),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Warning,
                                            contentDescription = "New Regime Info",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Under the New Tax Regime, standard home loan (Sec 24b, 80C) and education loan (Sec 80E) interest exemptions are waived. Claim with Old Regime.",
                                            fontSize = 11.sp,
                                            lineHeight = 14.sp,
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.height(16.dp))

                                // Select Tax Bracket
                                Text(
                                    text = "YOUR INDIA TAX BRACKET (SLAB RATE + Cess)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val brackets = listOf("5", "20", "30")
                                    brackets.forEach { br ->
                                        val isSelected = taxBracketPercentInput == br
                                        val brHexBg = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                                        val brHexText = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                                        
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(38.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(brHexBg)
                                                .clickable { taxBracketPercentInput = br }
                                        ) {
                                            Text(
                                                text = "$br% Slab",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = brHexText
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Specialized Category Toggles (Personal / Car Loan etc)
                                if (loanType == LoanType.PERSONAL) {
                                    Text(
                                        text = "USE CASE FOR TAX DEDUCTION ELIGIBILITY",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        letterSpacing = 1.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    
                                    // Repairs toggle
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1.5f)) {
                                            Text("Used for Home Renovation/Repair", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Text("Qualifies under Sec 24(b) as house improvement loan, capped at ₹30,000 yearly interest.", fontSize = 10.sp, color = TextSecondary)
                                        }
                                        Switch(
                                            checked = personalLoanUsedForRepair,
                                            onCheckedChange = {
                                                personalLoanUsedForRepair = it
                                                if (it) personalLoanUsedForBusiness = false
                                            }
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Business Expense toggle
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1.5f)) {
                                            Text("Used for Business Expense", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Text("Qualifies under Sec 36(1)(iii). Deduct 100% of interest as legitimate business cost.", fontSize = 10.sp, color = TextSecondary)
                                        }
                                        Switch(
                                            checked = personalLoanUsedForBusiness,
                                            onCheckedChange = {
                                                personalLoanUsedForBusiness = it
                                                if (it) personalLoanUsedForRepair = false
                                            }
                                        )
                                    }
                                } else if (loanType == LoanType.CAR) {
                                    Text(
                                        text = "CAR LOAN INTENT",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        letterSpacing = 1.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1.5f)) {
                                            Text("Convert to Business Utility (Commercial)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Text("Enables deducting 100% of interest under Sec 36(1)(iii). (Additionally, write off car depreciation!)", fontSize = 10.sp, color = TextSecondary)
                                        }
                                        Switch(
                                            checked = carLoanUsedForBusiness,
                                            onCheckedChange = { carLoanUsedForBusiness = it }
                                        )
                                    }
                                } else if (loanType == LoanType.HOME) {
                                    // Section 80C other contributions to show remaining principal limit
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.04f))
                                            .padding(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1.5f)) {
                                                Text("Prior Section 80C Deductions", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                Text("Do you have other contributions (EPF, LIC premium, PPF) sharing the aggregate ₹1.5L aggregate cap?", fontSize = 10.sp, color = TextSecondary)
                                            }
                                            Switch(
                                                checked = useOther80CContributions,
                                                onCheckedChange = { useOther80CContributions = it }
                                            )
                                        }

                                        if (useOther80CContributions) {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("Prior investments total", fontSize = 12.sp, modifier = Modifier.weight(1f))
                                                Box(modifier = Modifier.width(110.dp)) {
                                                    OutlinedTextField(
                                                        value = other80CAmountInput,
                                                        onValueChange = { other80CAmountInput = it },
                                                        prefix = { Text("₹") },
                                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                        singleLine = true,
                                                        textStyle = LocalTextStyle.current.copy(fontSize = 11.sp, textAlign = TextAlign.End),
                                                        modifier = Modifier.height(44.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))
                                Divider()
                                Spacer(modifier = Modifier.height(16.dp))

                                // Dynamic breakdown of the benefits
                                Text(
                                    text = "ELIGIBLE TAX BENEFITS ESTIMATE",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(10.dp))

                                when (loanType) {
                                    LoanType.HOME -> {
                                        // Section 24b and Section 80C
                                        val firstYearInt = yearlySchedule.firstOrNull()?.totalInterestPaid ?: 0.0
                                        val firstYearPrin = yearlySchedule.firstOrNull()?.totalPrincipalRepaid ?: 0.0
                                        
                                        DeductionRow(
                                            section = "Section 24(b) - Home Loan Interest",
                                            detail = "Interest deduction capped at ₹2,00,000 p.a. First year interest: ${formatIndianCurrency(firstYearInt)}",
                                            eligible = firstYearInt.coerceAtMost(200000.0),
                                            rate = effectiveTaxRate
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        DeductionRow(
                                            section = "Section 80C - Principal Repayment",
                                            detail = "Principal + Stamp Duty capped at ₹1.5L aggregate. Remaining limit: ${formatIndianCurrency(remaining80CLimit)}. First year repayment + Stamp: ${formatIndianCurrency(firstYearPrin + stampDuty)}",
                                            eligible = (firstYearPrin + stampDuty).coerceAtMost(remaining80CLimit),
                                            rate = effectiveTaxRate
                                        )
                                    }
                                    LoanType.EDUCATION -> {
                                        // Section 80E
                                        val firstYearInt = yearlySchedule.firstOrNull()?.totalInterestPaid ?: 0.0
                                        DeductionRow(
                                            section = "Section 80E - Education Loan Interest",
                                            detail = "100% of interest is fully deductible. No capping limits! Available for 8 years. First year interest: ${formatIndianCurrency(firstYearInt)}",
                                            eligible = firstYearInt,
                                            rate = effectiveTaxRate
                                        )
                                    }
                                    LoanType.PERSONAL -> {
                                        if (personalLoanUsedForRepair) {
                                            val firstYearInt = yearlySchedule.firstOrNull()?.totalInterestPaid ?: 0.0
                                            DeductionRow(
                                                section = "Section 24(b) - House Repair Loan",
                                                detail = "Home improvement personal loan interest capped at ₹30,000 p.a. First year interest: ${formatIndianCurrency(firstYearInt)}",
                                                eligible = firstYearInt.coerceAtMost(30000.0),
                                                rate = effectiveTaxRate
                                            )
                                        } else if (personalLoanUsedForBusiness) {
                                            val firstYearInt = yearlySchedule.firstOrNull()?.totalInterestPaid ?: 0.0
                                            DeductionRow(
                                                section = "Section 36(1)(iii) - Business Expense",
                                                detail = "100% interest paid is fully deductible against business income. First year interest: ${formatIndianCurrency(firstYearInt)}",
                                                eligible = firstYearInt,
                                                rate = effectiveTaxRate
                                            )
                                        } else {
                                            Text(
                                                text = "Standard personal loans have NO tax deductions in India. Toggle 'Home Renovation' or 'Business Expense' above if eligible.",
                                                fontSize = 11.sp,
                                                color = TextSecondary,
                                                style = androidx.compose.ui.text.TextStyle(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                                            )
                                        }
                                    }
                                    LoanType.CAR -> {
                                        if (carLoanUsedForBusiness) {
                                            val firstYearInt = yearlySchedule.firstOrNull()?.totalInterestPaid ?: 0.0
                                            DeductionRow(
                                                section = "Section 36(1)(iii) - Business Utilities",
                                                detail = "100% interest fully deductible against business earnings. First year interest: ${formatIndianCurrency(firstYearInt)}",
                                                eligible = firstYearInt,
                                                rate = effectiveTaxRate
                                            )
                                        } else {
                                            Text(
                                                text = "Ordinarily, personal car loans carry NO tax relief in India. Toggle 'Business Commercial' above if you use the car for business purposes.",
                                                fontSize = 11.sp,
                                                color = TextSecondary,
                                                style = androidx.compose.ui.text.TextStyle(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                                            )
                                        }
                                    }
                                    else -> {
                                        Text("No automatic benefits calculated for custom categories.", fontSize = 11.sp, color = TextSecondary)
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.06f)),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Year 1 Tax Savings:", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                            val firstYearSave = yearlyTaxSavingsList.firstOrNull() ?: 0.0
                                            Text(formatIndianCurrency(firstYearSave), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        }
                                        
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Lifetime Tax Savings (${yearlySchedule.size} Years):", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Text(formatIndianCurrency(totalLifetimeTaxSavings), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Effective Net Outflow Cost:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Text(formatIndianCurrency(netEffectiveLoanCost), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = SophisticatedPink)
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "By leveraging Indian tax sections, your true loan cost drops significantly from ${formatIndianCurrency(totalCostOfLoan)} to ${formatIndianCurrency(netEffectiveLoanCost)}! (Cumulative tax savings of ${String.format("%.1f%%", (totalLifetimeTaxSavings / (totalCostOfLoan.coerceAtLeast(1.0))) * 100)}).",
                                            fontSize = 9.5.sp,
                                            lineHeight = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section 5: Expandable Amortization Schedule
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showAmortizationSchedule = !showAmortizationSchedule }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Amortization info",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text("Amortization Schedule", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("View complete monthly or yearly table", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            }
                        }
                        Icon(
                            imageVector = if (showAmortizationSchedule) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = "Expand table"
                        )
                    }

                    AnimatedVisibility(
                        visible = showAmortizationSchedule,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(16.dp))
                            Divider()
                            Spacer(modifier = Modifier.height(12.dp))

                            // Schedule controls (Year vs Month toggles)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                ) {
                                    Text(
                                        text = "Yearly Summary",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (viewAmortizationByYear) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (viewAmortizationByYear) MaterialTheme.colorScheme.primary else Color.Transparent)
                                            .clickable { viewAmortizationByYear = true }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                    Text(
                                        text = "Monthly Details",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (!viewAmortizationByYear) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (!viewAmortizationByYear) MaterialTheme.colorScheme.primary else Color.Transparent)
                                            .clickable { viewAmortizationByYear = false }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }

                                // Search / Filter box
                                Box(modifier = Modifier.width(120.dp)) {
                                    OutlinedTextField(
                                        value = scheduleSearchQuery,
                                        onValueChange = { scheduleSearchQuery = it },
                                        placeholder = { Text("Filter #") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        textStyle = LocalTextStyle.current.copy(fontSize = 11.sp),
                                        modifier = Modifier.height(44.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Schedule Table Headers
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.05f))
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(if (viewAmortizationByYear) "Year #" else "Month #", fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.8f))
                                Text("Principal", fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.3f), textAlign = TextAlign.End)
                                Text("Interest", fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.3f), textAlign = TextAlign.End)
                                Text("Balance Left", fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.6f), textAlign = TextAlign.End)
                            }

                            // Displaying table elements inside the inline lazy structure.
                            if (viewAmortizationByYear) {
                                val filteredYears = if (scheduleSearchQuery.isEmpty()) {
                                    yearlySchedule
                                } else {
                                    yearlySchedule.filter { it.yearNumber.toString().contains(scheduleSearchQuery) }
                                }

                                Column {
                                    if (filteredYears.isEmpty()) {
                                        Text("No entries match", fontSize = 11.sp, modifier = Modifier.padding(8.dp))
                                    }
                                    filteredYears.forEach { item ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 8.dp, horizontal = 4.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Year ${item.yearNumber}", fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.8f))
                                            Text(formatIndianCurrency(item.totalPrincipalRepaid), fontSize = 11.sp, modifier = Modifier.weight(1.3f), textAlign = TextAlign.End)
                                            Text(formatIndianCurrency(item.totalInterestPaid), fontSize = 11.sp, modifier = Modifier.weight(1.3f), textAlign = TextAlign.End)
                                            Text(formatIndianCurrency(item.closingBalance), fontSize = 11.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1.6f), textAlign = TextAlign.End)
                                        }
                                    }
                                }
                            } else {
                                val filteredMonths = if (scheduleSearchQuery.isEmpty()) {
                                    amortizationSchedule.take(120) // Cap monthly list to keep compose rendering lightweight
                                } else {
                                    amortizationSchedule.filter { it.periodNumber.toString().contains(scheduleSearchQuery) }
                                }

                                Column {
                                    if (filteredMonths.isEmpty()) {
                                        Text("No entries match", fontSize = 11.sp, modifier = Modifier.padding(8.dp))
                                    }
                                    filteredMonths.forEach { item ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 8.dp, horizontal = 4.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Month ${item.periodNumber}", fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.8f))
                                            Text(formatIndianCurrency(item.principalRepaid), fontSize = 11.sp, modifier = Modifier.weight(1.3f), textAlign = TextAlign.End)
                                            Text(formatIndianCurrency(item.interestPaid), fontSize = 11.sp, modifier = Modifier.weight(1.3f), textAlign = TextAlign.End)
                                            Text(formatIndianCurrency(item.closingBalance), fontSize = 11.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1.6f), textAlign = TextAlign.End)
                                        }
                                    }
                                    if (amortizationSchedule.size > 120 && scheduleSearchQuery.isEmpty()) {
                                        Text(
                                            text = "...capped details for visibility. Search monthly number to see other payments.",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                            modifier = Modifier.padding(8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        } else {
            // DEDICATED INDIA INCOME TAX CALCULATOR TAB
            
            // Item 1: Income details and Salary status
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, BorderColor.copy(alpha = 0.3f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Income Details",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text("Annual Gross Income Details", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                        }

                        Divider(color = BorderColor.copy(alpha = 0.3f))

                        Text("Total Annual Gross Income", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.weight(1.3f)) {
                                OutlinedTextField(
                                    value = annualIncomeInput,
                                    onValueChange = { annualIncomeInput = it },
                                    prefix = { Text("₹") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    textStyle = androidx.compose.ui.text.TextStyle(fontWeight = FontWeight.Bold, fontSize = 15.sp),
                                    modifier = Modifier.fillMaxWidth().testTag("tax_income_input")
                                )
                            }
                            Column(modifier = Modifier.weight(0.7f)) {
                                Text(formatIndianAbbreviation(annualIncome), fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                                Text("net estimation", fontSize = 10.sp, color = TextSecondary)
                            }
                        }

                        // Presets row
                        Text("QUICK INCOME PRESETS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val presetsList = listOf(
                                "500000" to "5 L",
                                "1000000" to "10 L",
                                "1500000" to "15 L",
                                "2500000" to "25 L",
                                "5000000" to "50 L"
                            )
                            presetsList.forEach { (valueStr, label) ->
                                val isSelected = annualIncomeInput == valueStr
                                val bgColor by animateColorAsState(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.05f))
                                val fgColor by animateColorAsState(if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary)
                                
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(34.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(bgColor)
                                        .clickable { annualIncomeInput = valueStr }
                                ) {
                                    Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = fgColor)
                                }
                            }
                        }

                        // Toggle for Salaried Individual
                        Divider(color = BorderColor.copy(alpha = 0.3f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1.5f)) {
                                Text("Salaried Employee", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("Automatically applies Standard Deduction (₹75,000 in New FY 2025-26, and ₹50,000 in Old).", fontSize = 10.sp, color = TextSecondary)
                            }
                            Switch(
                                checked = includeStandardDeduction,
                                onCheckedChange = { includeStandardDeduction = it },
                                modifier = Modifier.testTag("tax_standard_ded_switch")
                            )
                        }
                    }
                }
            }

            // Item 1.5: Comparative Visual Dashboard
            item {
                val oldDeductions = (annualIncome - taxableIncomeOld).coerceAtLeast(0.0)
                val newDeductions = (annualIncome - taxableIncomeNew).coerceAtLeast(0.0)
                val oldTax = taxResultOld.totalTax
                val newTax = taxResultNew.totalTax
                
                val oldIsCheaper = oldTax < newTax
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, BorderColor.copy(alpha = 0.3f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Visuals Icon",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text("Income Distribution Analysis", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                        }

                        Divider(color = BorderColor.copy(alpha = 0.3f))
                        
                        Text(
                            text = "This live-updating visualization tracks how your ₹${formatIndianAbbreviation(annualIncome)} Gross Income is distributed between actual tax outflows, standard/special exemptions, and your remaining net take-home salary.",
                            fontSize = 11.sp,
                            color = TextSecondary,
                            lineHeight = 15.sp
                        )

                        TaxDistributionBar(
                            label = "Old Tax Regime",
                            gross = annualIncome,
                            tax = oldTax,
                            deductions = oldDeductions,
                            activeColor = SophisticatedPink,
                            isActiveRegime = oldIsCheaper
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        TaxDistributionBar(
                            label = "New Tax Regime (Default)",
                            gross = annualIncome,
                            tax = newTax,
                            deductions = newDeductions,
                            activeColor = MaterialTheme.colorScheme.primary,
                            isActiveRegime = !oldIsCheaper
                        )
                        
                        // Mini summary banner highlighting savings
                        val diff = Math.abs(oldTax - newTax)
                        if (diff > 10.0) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = if (oldIsCheaper) SophisticatedPink.copy(alpha = 0.08f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Offer",
                                        tint = if (oldIsCheaper) SophisticatedPink else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Smart Choice: Saving of ${formatIndianCurrency(diff)}/year by choosing ${if (oldIsCheaper) "Old Regime" else "New Regime"}!",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (oldIsCheaper) SophisticatedPink else MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Item 2: Classification, slabs under Old vs New Slabs & Highlights
            item {
                val userTaxClassification = when {
                    annualIncome <= 300000.0 -> "Exempt Income Group"
                    annualIncome <= 700000.0 -> "Rebate Beneficiary (NIL Tax in New Regime!)"
                    annualIncome <= 1500000.0 -> "Progressive Middle Class"
                    annualIncome <= 5000000.0 -> "High Earner Bracket"
                    else -> "Surcharge Bracket Taxpayer"
                }

                val userClassificationDesc = when {
                    annualIncome <= 300000.0 -> "Your income is within the basic non-taxable limit across both Old and New Tax regimes."
                    annualIncome <= 700000.0 -> "Under Section 87A of New regime, taxpayers with net income up to ₹7L pay zero tax! Old regime limits slab rebate strictly up to ₹5L."
                    annualIncome <= 1500000.0 -> "You fall under progressive slabs. Smart investments under Old Regime can save tax, else lower New Regime rates might be optimal."
                    annualIncome <= 5000000.0 -> "You reside in standard peak rate bracket of 30%. Surcharges are not yet active for you."
                    else -> "Gross income exceeds ₹50 Lakhs. Additional surcharges starting with 10% on top of calculated income tax are triggered automatically."
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, BorderColor.copy(alpha = 0.2f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Text("Indian Slab Classification", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }

                        // Classification Badge
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "CLASSIFICATION: $userTaxClassification",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    letterSpacing = 0.5.sp
                                )
                                Text(userClassificationDesc, fontSize = 11.sp, lineHeight = 14.sp)
                            }
                        }

                        // Slabs list and Highlights
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showTaxSlabsBreakdown = !showTaxSlabsBreakdown }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Show FY 2025-26 Slabs Breakdown", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                            Icon(imageVector = if (showTaxSlabsBreakdown) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(16.dp))
                        }

                        if (showTaxSlabsBreakdown) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // New Regime Slabs Column
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("NEW REGIME SLABS (DEFAULT)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    val newSlabs = listOf(
                                        "Uptil ₹3L" to "NIL",
                                        "₹3L - ₹7L" to "5%",
                                        "₹7L - ₹10L" to "10%",
                                        "₹10L - ₹12L" to "15%",
                                        "₹12L - ₹15L" to "20%",
                                        "Above ₹15L" to "30%"
                                    )
                                    val activeNewIdx = when {
                                        taxableIncomeNew <= 300000.0 -> 0
                                        taxableIncomeNew <= 700000.0 -> 1
                                        taxableIncomeNew <= 1000000.0 -> 2
                                        taxableIncomeNew <= 1200000.0 -> 3
                                        taxableIncomeNew <= 1500000.0 -> 4
                                        else -> 5
                                    }
                                    newSlabs.forEachIndexed { idx, (label, rateStr) ->
                                        val isActive = idx == activeNewIdx
                                        val labelColor = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (isActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else Color.Transparent)
                                                .border(if (isActive) 1.dp else 0.dp, if (isActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else Color.Transparent, RoundedCornerShape(6.dp))
                                                .padding(6.dp)
                                        ) {
                                            Row(
                                                horizontalArrangement = Arrangement.SpaceBetween, 
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    if (isActive) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(6.dp)
                                                                .clip(CircleShape)
                                                                .background(MaterialTheme.colorScheme.primary)
                                                        )
                                                    }
                                                    Text(label, fontSize = 9.5.sp, fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal, color = labelColor)
                                                }
                                                Text(rateStr, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = labelColor)
                                            }
                                        }
                                    }
                                }

                                // Old Regime Slabs Column
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("OLD REGIME SLABS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextTertiary)
                                    val oldSlabs = listOf(
                                        "Uptil ₹2.5L" to "NIL",
                                        "₹2.5L - ₹5L" to "5%",
                                        "₹5L - ₹10L" to "20%",
                                        "Above ₹10L" to "30%"
                                    )
                                    val activeOldIdx = when {
                                        taxableIncomeOld <= 250000.0 -> 0
                                        taxableIncomeOld <= 500000.0 -> 1
                                        taxableIncomeOld <= 1000000.0 -> 2
                                        else -> 3
                                    }
                                    oldSlabs.forEachIndexed { idx, (label, rateStr) ->
                                        val isActive = idx == activeOldIdx
                                        val labelColor = if (isActive) SophisticatedPink else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (isActive) SophisticatedPink.copy(alpha = 0.08f) else Color.Transparent)
                                                .border(if (isActive) 1.dp else 0.dp, if (isActive) SophisticatedPink.copy(alpha = 0.2f) else Color.Transparent, RoundedCornerShape(6.dp))
                                                .padding(6.dp)
                                        ) {
                                            Row(
                                                horizontalArrangement = Arrangement.SpaceBetween, 
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    if (isActive) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(6.dp)
                                                                .clip(CircleShape)
                                                                .background(SophisticatedPink)
                                                        )
                                                    }
                                                    Text(label, fontSize = 9.5.sp, fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal, color = labelColor)
                                                }
                                                Text(rateStr, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = labelColor)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Item 3: House Rent Allowance (HRA) Exemption Calculator Row
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, BorderColor.copy(alpha = 0.3f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(imageVector = Icons.Default.Home, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Text("HRA Exemption (Sec 10(13A))", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            Switch(
                                checked = includeHraCalculator,
                                onCheckedChange = { includeHraCalculator = it },
                                modifier = Modifier.testTag("hra_exemption_switch")
                            )
                        }

                        if (includeHraCalculator) {
                            Divider(color = BorderColor.copy(alpha = 0.3f))
                            
                            Text("HRA Exemption requires 3 specific legal limits compared under Indian rules. Old tax regime only.", fontSize = 10.sp, color = TextSecondary)
                            
                            // Basic Salary Input Slider / Field
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Basic Salary per year (usually 40-50% of gross)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    Text(formatIndianCurrency(basicSalaryVal), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                }
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    OutlinedTextField(
                                        value = basicSalaryInput,
                                        onValueChange = { basicSalaryInput = it },
                                        prefix = { Text("₹") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().height(48.dp)
                                    )
                                }
                            }

                            // HRA received per year
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Actual HRA allowance in salary (per year)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    Text(formatIndianCurrency(hraReceivedVal), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                }
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    OutlinedTextField(
                                        value = hraReceivedInput,
                                        onValueChange = { hraReceivedInput = it },
                                        prefix = { Text("₹") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().height(48.dp)
                                    )
                                }
                            }

                            // Monthly rent paid
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Rent Paid per month", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    Text(formatIndianCurrency(rentPaidVal), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                }
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    OutlinedTextField(
                                        value = monthlyRentPaidInput,
                                        onValueChange = { monthlyRentPaidInput = it },
                                        prefix = { Text("₹") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().height(48.dp)
                                    )
                                }
                            }

                            // Metro vs Non-Metro selector
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Metro Location (50% basic limit)", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                Switch(
                                    checked = liveInMetro,
                                    onCheckedChange = { liveInMetro = it }
                                )
                            }

                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.06f)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Eligible Tax Exempt HRA:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text(formatIndianCurrency(hraExemption), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }

            // Item 4: Other standard Chapter VI-A investments / linking loan deductions
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, BorderColor.copy(alpha = 0.3f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(imageVector = Icons.Default.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Text("Other Tax Saving Contributions (Old Regime)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }

                        Divider(color = BorderColor.copy(alpha = 0.3f))

                        // Section 80C Investment: EPF, PPF, Elss
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("General 80C Investments (PPF, EPF, LIC)", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                Text(formatIndianCurrency(other80CDeductionValue), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            Slider(
                                value = other80CDeductionValue.toFloat(),
                                onValueChange = { other80CAmountInput = String.format("%.0f", it) },
                                valueRange = 0f..150000f,
                                steps = 15,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text("Maximum allowable deduction under 80C is ₹1,50,000.", fontSize = 9.5.sp, color = TextSecondary)
                        }

                        // Section 80D: Health Insurance
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Health Insurance Premium (Sec 80D)", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                Text(formatIndianCurrency(medicalInsuranceValue), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            Slider(
                                value = medicalInsuranceValue.toFloat(),
                                onValueChange = { medicalInsuranceInput = String.format("%.0f", it) },
                                valueRange = 0f..75000f,
                                steps = 15,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text("Up to ₹25,000 (self/family) + ₹50,000 for parents (over 60).", fontSize = 9.5.sp, color = TextSecondary)
                        }

                        // Apply Loan Deductions toggle
                        Divider(color = BorderColor.copy(alpha = 0.3f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1.5f)) {
                                Text("Link Year 1 Loan to Old Regime", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                val exemptionDetails = when (loanType) {
                                    LoanType.HOME -> "Applies Year 1 interest (${formatIndianCurrency(year1Interest)}) to Sec 24b (max ₹2L) & principal to 80C."
                                    LoanType.EDUCATION -> "Applies Year 1 interest (${formatIndianCurrency(year1Interest)}) under Sec 80E (100% exempt)."
                                    LoanType.PERSONAL -> if (personalLoanUsedForRepair) "Applies Year 1 interest (${formatIndianCurrency(year1Interest)}) to Sec 24b capped at ₹30k." else if (personalLoanUsedForBusiness) "Deducts 100% of interest (${formatIndianCurrency(year1Interest)}) as business expense." else "No deductions for standard personal loans."
                                    LoanType.CAR -> if (carLoanUsedForBusiness) "Deducts 100% of interest (${formatIndianCurrency(year1Interest)}) as business expense." else "No deductions for standard personal car loans."
                                    else -> "No automatic deductions for custom types."
                                }
                                Text(exemptionDetails, fontSize = 9.5.sp, color = TextSecondary)
                            }
                            Switch(
                                checked = applyLoanDeductionsToTaxPlanner,
                                onCheckedChange = { applyLoanDeductionsToTaxPlanner = it }
                            )
                        }
                    }
                }
            }

            // Dynamic Actionable Tax Saving Suggestions Panel
            item {
                TaxSavingSuggestionsPanel(
                    annualIncome = annualIncome,
                    marginalTaxRate = taxResultOld.highestSlabPercent.toDouble() / 100.0,
                    other80CDeduction = other80CDeductionValue,
                    total80CWithLoan = totalPlanner80CDeduction,
                    medicalInsuranceValue = medicalInsuranceValue,
                    loanType = loanType,
                    year1Interest = year1Interest,
                    applyLoanDeductions = applyLoanDeductionsToTaxPlanner,
                    savingsPurelyFromLoan = savingsPurelyFromLoan,
                    hraExemption = hraExemption,
                    onLinkLoanToggle = { applyLoanDeductionsToTaxPlanner = !applyLoanDeductionsToTaxPlanner }
                )
            }

            // Item 4.5: Visual Regime Comparison Bar Chart
            item {
                TaxRegimeComparisonBarChart(
                    oldRegimeTax = taxResultOld.totalTax,
                    newRegimeTax = taxResultNew.totalTax
                )
            }

            // Item 5: Side-by-side tax metrics & The Verdict Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(SophisticatedPink.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = SophisticatedPink, modifier = Modifier.size(16.dp))
                            }
                            Text("Tax Regime Comparison Table", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                        }

                        Divider()

                        // Regime comparison headers
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text("COMPONENTS", modifier = Modifier.weight(1.1f), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextTertiary)
                            Text("OLD REGIME", modifier = Modifier.weight(0.95f), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SophisticatedPink, textAlign = TextAlign.End)
                            Text("NEW REGIME", modifier = Modifier.weight(0.95f), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.End)
                        }

                        // Component: Gross Income
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text("Gross Income:", modifier = Modifier.weight(1.1f), fontSize = 11.sp, color = TextSecondary)
                            Text(formatIndianCurrency(annualIncome), modifier = Modifier.weight(0.95f), fontSize = 11.sp, textAlign = TextAlign.End, fontWeight = FontWeight.Medium)
                            Text(formatIndianCurrency(annualIncome), modifier = Modifier.weight(0.95f), fontSize = 11.sp, textAlign = TextAlign.End, fontWeight = FontWeight.Medium)
                        }

                        // Component: Standard Deduction
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text("Standard Deduction:", modifier = Modifier.weight(1.1f), fontSize = 11.sp, color = TextSecondary)
                            Text(formatIndianCurrency(standardDeductionOld), modifier = Modifier.weight(0.95f), fontSize = 11.sp, textAlign = TextAlign.End, color = MaterialTheme.colorScheme.error)
                            Text(formatIndianCurrency(standardDeductionNew), modifier = Modifier.weight(0.95f), fontSize = 11.sp, textAlign = TextAlign.End, color = MaterialTheme.colorScheme.error)
                        }

                        // Component: HRA Exemption
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text("HRA exemption:", modifier = Modifier.weight(1.1f), fontSize = 11.sp, color = TextSecondary)
                            Text(formatIndianCurrency(hraExemption), modifier = Modifier.weight(0.95f), fontSize = 11.sp, textAlign = TextAlign.End, color = MaterialTheme.colorScheme.error)
                            Text("₹0", modifier = Modifier.weight(0.95f), fontSize = 11.sp, textAlign = TextAlign.End)
                        }

                        // Component: Section 80C
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text("Sec 80C (PPF/Loan Principal):", modifier = Modifier.weight(1.1f), fontSize = 11.sp, color = TextSecondary)
                            Text(formatIndianCurrency(totalPlanner80CDeduction), modifier = Modifier.weight(0.95f), fontSize = 11.sp, textAlign = TextAlign.End, color = MaterialTheme.colorScheme.error)
                            Text("₹0", modifier = Modifier.weight(0.95f), fontSize = 11.sp, textAlign = TextAlign.End)
                        }

                        // Component: Section 80D
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text("Sec 80D (Health Insurance):", modifier = Modifier.weight(1.1f), fontSize = 11.sp, color = TextSecondary)
                            Text(formatIndianCurrency(totalPlanner80DDeduction), modifier = Modifier.weight(0.95f), fontSize = 11.sp, textAlign = TextAlign.End, color = MaterialTheme.colorScheme.error)
                            Text("₹0", modifier = Modifier.weight(0.95f), fontSize = 11.sp, textAlign = TextAlign.End)
                        }

                        // Component: Loan Interest (Sec 24b / 80E / regular business)
                        val totalLoanIntExemption = loanInterestExemption24b + loanInterestExemption80E + loanInterestBusinessExemption
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text("Loan Interest Deductions:", modifier = Modifier.weight(1.1f), fontSize = 11.sp, color = TextSecondary)
                            Text(formatIndianCurrency(totalLoanIntExemption), modifier = Modifier.weight(0.95f), fontSize = 11.sp, textAlign = TextAlign.End, color = MaterialTheme.colorScheme.error)
                            Text("₹0", modifier = Modifier.weight(0.95f), fontSize = 11.sp, textAlign = TextAlign.End)
                        }

                        Divider(color = BorderColor.copy(alpha = 0.2f))

                        // Component: Net Taxable Income
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text("Net Taxable Income:", modifier = Modifier.weight(1.1f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(formatIndianCurrency(taxableIncomeOld), modifier = Modifier.weight(0.95f), fontSize = 11.sp, textAlign = TextAlign.End, fontWeight = FontWeight.Bold, color = SophisticatedPink)
                            Text(formatIndianCurrency(taxableIncomeNew), modifier = Modifier.weight(0.95f), fontSize = 11.sp, textAlign = TextAlign.End, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }

                        // Component: Base Taxes
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text("Base Slab Tax:", modifier = Modifier.weight(1.1f), fontSize = 11.sp, color = TextSecondary)
                            Text(formatIndianCurrency(taxResultOld.baseTax), modifier = Modifier.weight(0.95f), fontSize = 11.sp, textAlign = TextAlign.End)
                            Text(formatIndianCurrency(taxResultNew.baseTax), modifier = Modifier.weight(0.95f), fontSize = 11.sp, textAlign = TextAlign.End)
                        }

                        // Component: Rebate 87A
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text("Sec 87A Tax Rebate:", modifier = Modifier.weight(1.1f), fontSize = 11.sp, color = TextSecondary)
                            Text("-" + formatIndianCurrency(taxResultOld.rebate87A), modifier = Modifier.weight(0.95f), fontSize = 11.sp, textAlign = TextAlign.End, color = Color(0xFF2E7D32))
                            Text("-" + formatIndianCurrency(taxResultNew.rebate87A), modifier = Modifier.weight(0.95f), fontSize = 11.sp, textAlign = TextAlign.End, color = Color(0xFF2E7D32))
                        }

                        // Component: Cess & Surcharges
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text("Cess + Surcharges (4%):", modifier = Modifier.weight(1.1f), fontSize = 11.sp, color = TextSecondary)
                            Text(formatIndianCurrency(taxResultOld.cess + taxResultOld.surcharge), modifier = Modifier.weight(0.95f), fontSize = 11.sp, textAlign = TextAlign.End)
                            Text(formatIndianCurrency(taxResultNew.cess + taxResultNew.surcharge), modifier = Modifier.weight(0.95f), fontSize = 11.sp, textAlign = TextAlign.End)
                        }

                        Divider()

                        // FINAL TOTALS
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text("TOTAL TAX PAYABLE:", modifier = Modifier.weight(1.1f), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(formatIndianCurrency(taxResultOld.totalTax), modifier = Modifier.weight(0.95f), fontSize = 13.sp, textAlign = TextAlign.End, fontWeight = FontWeight.ExtraBold, color = SophisticatedPink)
                            Text(formatIndianCurrency(taxResultNew.totalTax), modifier = Modifier.weight(0.95f), fontSize = 13.sp, textAlign = TextAlign.End, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                        }

                        // DYNAMIC VERDICT CARD
                        val oldIsCheaper = taxResultOld.totalTax < taxResultNew.totalTax
                        val difference = Math.abs(taxResultOld.totalTax - taxResultNew.totalTax)
                        
                        val verdictBgColors = if (difference < 10.0) {
                            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                        } else if (oldIsCheaper) {
                            CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9).copy(alpha = 0.8f))
                        } else {
                            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = verdictBgColors,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (difference < 10.0) {
                                    Text("Regimes break exactly even!", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                                    Text("Both Old and New Regimes result in the exact same tax liability of ${formatIndianCurrency(taxResultNew.totalTax)}. You can file under either.", fontSize = 11.sp)
                                } else if (oldIsCheaper) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(16.dp))
                                        Text("Verdict: Choose OLD Tax Regime", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1B5E20))
                                    }
                                    Text("You save ${formatIndianCurrency(difference)} per year under the Old Tax Regime by claiming house, medical, or loan deductions. Make sure to claim these during filing!", fontSize = 11.sp, color = Color(0xFF1B5E20))
                                } else {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                        Text("Verdict: Choose NEW Tax Regime (Sec 115BAC)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                    }
                                    Text("You save ${formatIndianCurrency(difference)} per year under the New Tax Regime! Because of lower base tax rates, standard deductions are enough without forcing separate investments.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                }

                                if (applyLoanDeductionsToTaxPlanner && savingsPurelyFromLoan > 0.0) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(imageVector = Icons.Default.Star, contentDescription = "Loan Reward", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                                        Text(
                                            text = "Your linked Year 1 Loan saved you ${formatIndianCurrency(savingsPurelyFromLoan)} under the Old regime compared to having no loan!",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

// Compact selector for preset categories (Modern horizontal scrollable chip list)
@Composable
fun LoanTypeSelector(
    selectedType: LoanType,
    onSelected: (LoanType) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val types = listOf(
            LoanType.HOME to "Home Loan",
            LoanType.CAR to "Car Loan",
            LoanType.PERSONAL to "Personal Loan",
            LoanType.EDUCATION to "Education Loan",
            LoanType.CUSTOM to "Custom"
        )
        types.forEach { (type, title) ->
            val isSelected = selectedType == type
            val icon = when (type) {
                LoanType.HOME -> Icons.Default.Home
                LoanType.CAR -> Icons.Default.Star
                LoanType.PERSONAL -> Icons.Default.Person
                LoanType.EDUCATION -> Icons.Default.Info
                LoanType.CUSTOM -> Icons.Default.Settings
            }
            val animatedBgColor by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f),
                animationSpec = tween(durationMillis = 200, easing = LinearOutSlowInEasing),
                label = "tabBg"
            )
            val animatedBorderColor by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primary else BorderColor.copy(alpha = 0.3f),
                animationSpec = tween(durationMillis = 200, easing = LinearOutSlowInEasing),
                label = "tabBorder"
            )
            val animatedContentColor by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else TextSecondary,
                animationSpec = tween(durationMillis = 200, easing = LinearOutSlowInEasing),
                label = "tabColor"
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(animatedBgColor)
                    .border(BorderStroke(1.dp, animatedBorderColor), RoundedCornerShape(16.dp))
                    .clickable { onSelected(type) }
                    .padding(vertical = 10.dp, horizontal = 14.dp)
                    .testTag("loan_type_tab_${type.name.lowercase()}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = "$title Icon",
                        tint = animatedContentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = title,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = animatedContentColor,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun LegendItem(color: Color, label: String, amount: Double) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Column {
            Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            Text(formatIndianCurrency(amount), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun DashboardMetricCard(
    title: String,
    value: String,
    subtitle: String,
    highlight: Boolean = false,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        border = if (highlight) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
        colors = CardDefaults.cardColors(
            containerColor = if (highlight) MaterialTheme.colorScheme.primary.copy(alpha = 0.05f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.03f)
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        }
    }
}

// Indian Currency and Numbers Notation Format Helpers (Grouped by lakhs and crores)
fun formatIndianCurrency(amount: Double): String {
    if (amount.isNaN() || amount.isInfinite()) return "₹0"
    
    val rounded = Math.round(amount)
    if (rounded == 0L) return "₹0"
    
    val valueStr = rounded.toString()
    val isNegative = rounded < 0
    val absStr = if (isNegative) valueStr.substring(1) else valueStr
    
    val len = absStr.length
    val result = java.lang.StringBuilder()
    
    if (len <= 3) {
        result.append(absStr)
    } else {
        val lastThree = absStr.substring(len - 3)
        val rest = absStr.substring(0, len - 3)
        result.append(lastThree)
        
        var i = rest.length - 1
        var count = 0
        while (i >= 0) {
            result.insert(0, rest[i])
            count++
            if (count == 2 && i > 0) {
                result.insert(0, ',')
                count = 0
            }
            i--
        }
        result.insert(result.length - 3, ',')
    }
    
    return if (isNegative) "-₹$result" else "₹$result"
}

fun formatIndianAbbreviation(amount: Double): String {
    if (amount <= 0) return ""
    return when {
        amount >= 1_00_00_000 -> String.format("%.2f Crores", amount / 1_00_00_000.0)
        amount >= 1_00_000 -> String.format("%.2f Lakhs", amount / 1_00_000.0)
        amount >= 1_000 -> String.format("%.2f K", amount / 1_000.0)
        else -> String.format("%.0f", amount)
    }
}

// Bisection helper to find Reducing Rate equivalent of a flat EMI
fun calculateReducingRateFromEmi(principal: Double, emi: Double, months: Int): Double {
    if (principal <= 0.0 || emi <= 0.0 || months <= 0) return 0.0
    if (emi * months <= principal) return 0.0
    
    var rLow = 0.0
    var rHigh = 1.0 
    var rMid = 0.0
    
    for (i in 1..40) {
        rMid = (rLow + rHigh) / 2.0
        val pow = Math.pow(1.0 + rMid, -months.toDouble())
        val computedEmi = if (rMid == 0.0) principal / months else (principal * rMid) / (1.0 - pow)
        if (Math.abs(computedEmi - emi) < 1e-4) {
            break
        }
        if (computedEmi < emi) {
            rLow = rMid
        } else {
            rHigh = rMid
        }
    }
    return rMid * 12.0 * 100.0
}

fun calculateFlatRateFromReducing(principal: Double, reducingRate: Double, months: Int): Double {
    if (principal <= 0.0 || reducingRate <= 0.0 || months <= 0) return 0.0
    val r = (reducingRate / 12.0) / 100.0
    if (r == 0.0) return 0.0
    val pow = Math.pow(1.0 + r, months.toDouble())
    val emi = (principal * r * pow) / (pow - 1.0)
    val flatRate = 1200.0 * (emi / principal - 1.0 / months)
    return flatRate.coerceAtLeast(0.0)
}

@Composable
fun DeductionRow(
    section: String,
    detail: String,
    eligible: Double,
    rate: Double
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.03f))
            .border(0.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(section, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1.2f))
            Text("Save: " + formatIndianCurrency(eligible * rate), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.End, modifier = Modifier.weight(0.8f))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(detail, fontSize = 9.5.sp, color = TextSecondary, lineHeight = 13.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text("Eligible deduction portion: " + formatIndianCurrency(eligible), fontSize = 10.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
    }
}

data class TaxCalculationResult(
    val grossIncome: Double,
    val netTaxableIncome: Double,
    val baseTax: Double,
    val rebate87A: Double,
    val surcharge: Double,
    val cess: Double,
    val totalTax: Double,
    val slabBreakdowns: List<Double>,
    val highestSlabPercent: Int
)

fun calculateNewRegimeTax(netTaxableIncome: Double): TaxCalculationResult {
    // Slabs for FY 2025-26 under New Regime:
    // Up to 3L: 0%
    // 3L - 7L: 5% (max 20,000)
    // 7L - 10L: 10% (max 30,000)
    // 10L - 12L: 15% (max 30,000)
    // 12L - 15L: 20% (max 60,000)
    // Above 15L: 30%
    
    val slabTaxes = mutableListOf<Double>()
    
    // Slab 1: Up to 3,00,000 (0%)
    slabTaxes.add(0.0)
    
    // Slab 2: 3,00,001 to 7,00,000 (5%)
    val slab2Amt = (netTaxableIncome - 300000.0).coerceIn(0.0, 400000.0)
    val slab2Val = slab2Amt * 0.05
    slabTaxes.add(slab2Val)
    
    // Slab 3: 7,00,001 to 10,00,000 (10%)
    val slab3Amt = (netTaxableIncome - 700000.0).coerceIn(0.0, 300000.0)
    val slab3Val = slab3Amt * 0.10
    slabTaxes.add(slab3Val)
    
    // Slab 4: 10,00,001 to 12,00,000 (15%)
    val slab4Amt = (netTaxableIncome - 1000000.0).coerceIn(0.0, 200000.0)
    val slab4Val = slab4Amt * 0.15
    slabTaxes.add(slab4Val)
    
    // Slab 5: 12,00,001 to 15,00,000 (20%)
    val slab5Amt = (netTaxableIncome - 1200000.0).coerceIn(0.0, 300000.0)
    val slab5Val = slab5Amt * 0.20
    slabTaxes.add(slab5Val)
    
    // Slab 6: Above 15,00,000 (30%)
    val slab6Amt = (netTaxableIncome - 1500000.0).coerceAtLeast(0.0)
    val slab6Val = slab6Amt * 0.30
    slabTaxes.add(slab6Val)
    
    val baseTax = slabTaxes.sum()
    
    // Rebate under Section 87A:
    // Net income <= ₹7,00,000 qualifies for full tax rebate (max ₹20,000)
    var rebate = 0.0
    if (netTaxableIncome <= 700000.0) {
        rebate = baseTax
    } else {
        // Marginal relief applies for income slightly above ₹7,00,000
        val excessIncome = netTaxableIncome - 700000.0
        if (baseTax > excessIncome && netTaxableIncome < 727778.0) {
            rebate = baseTax - excessIncome
        }
    }
    
    val taxAfterRebate = (baseTax - rebate).coerceAtLeast(0.0)
    
    // Surcharge
    var surcharge = 0.0
    if (netTaxableIncome > 5000000.0 && netTaxableIncome <= 10000000.0) {
        surcharge = taxAfterRebate * 0.10
    } else if (netTaxableIncome > 10000000.0 && netTaxableIncome <= 20000000.0) {
        surcharge = taxAfterRebate * 0.15
    } else if (netTaxableIncome > 20000000.0) {
        surcharge = taxAfterRebate * 0.25
    }
    
    val cess = (taxAfterRebate + surcharge) * 0.04
    val totalTax = taxAfterRebate + surcharge + cess
    
    val highestSlab = when {
        netTaxableIncome <= 300000.0 -> 0
        netTaxableIncome <= 700000.0 -> 5
        netTaxableIncome <= 1000000.0 -> 10
        netTaxableIncome <= 1200000.0 -> 15
        netTaxableIncome <= 1500000.0 -> 20
        else -> 30
    }
    
    return TaxCalculationResult(
        grossIncome = netTaxableIncome,
        netTaxableIncome = netTaxableIncome,
        baseTax = baseTax,
        rebate87A = rebate,
        surcharge = surcharge,
        cess = cess,
        totalTax = totalTax,
        slabBreakdowns = slabTaxes,
        highestSlabPercent = highestSlab
    )
}

fun calculateOldRegimeTax(netTaxableIncome: Double): TaxCalculationResult {
    // Slabs for FY 2025-26 under Old Regime:
    // Up to 2.5L: 0%
    // 2.5L - 5L: 5% (max 12,500)
    // 5L - 10L: 20% (max 1,00,000)
    // Above 10L: 30%
    
    val slabTaxes = mutableListOf<Double>()
    
    // Slab 1: Up to 2,50,000 (0%)
    slabTaxes.add(0.0)
    
    // Slab 2: 2,50,001 to 5,00,000 (5%)
    val slab2Amt = (netTaxableIncome - 250000.0).coerceIn(0.0, 250000.0)
    val slab2Val = slab2Amt * 0.05
    slabTaxes.add(slab2Val)
    
    // Slab 3: 5,00,001 to 10,00,000 (20%)
    val slab3Amt = (netTaxableIncome - 500000.0).coerceIn(0.0, 500000.0)
    val slab3Val = slab3Amt * 0.20
    slabTaxes.add(slab3Val)
    
    // Slab 4: Above 10,00,000 (30%)
    val slab4Amt = (netTaxableIncome - 1000000.0).coerceAtLeast(0.0)
    val slab4Val = slab4Amt * 0.30
    slabTaxes.add(slab4Val)
    
    val baseTax = slabTaxes.sum()
    
    // Rebate under Section 87A:
    // Net Income <= ₹5,00,000 qualifies for full tax rebate (max ₹12,500)
    var rebate = 0.0
    if (netTaxableIncome <= 500000.0) {
        rebate = baseTax
    }
    
    val taxAfterRebate = (baseTax - rebate).coerceAtLeast(0.0)
    
    // Surcharge
    var surcharge = 0.0
    if (netTaxableIncome > 5000000.0 && netTaxableIncome <= 10000000.0) {
        surcharge = taxAfterRebate * 0.10
    } else if (netTaxableIncome > 10000000.0 && netTaxableIncome <= 20000000.0) {
        surcharge = taxAfterRebate * 0.15
    } else if (netTaxableIncome > 20000000.0 && netTaxableIncome <= 50000000.0) {
        surcharge = taxAfterRebate * 0.25
    } else if (netTaxableIncome > 50000000.0) {
        surcharge = taxAfterRebate * 0.37
    }
    
    val cess = (taxAfterRebate + surcharge) * 0.04
    val totalTax = taxAfterRebate + surcharge + cess
    
    val highestSlab = when {
        netTaxableIncome <= 250000.0 -> 0
        netTaxableIncome <= 500000.0 -> 5
        netTaxableIncome <= 1000000.0 -> 20
        else -> 30
    }
    
    return TaxCalculationResult(
        grossIncome = netTaxableIncome,
        netTaxableIncome = netTaxableIncome,
        baseTax = baseTax,
        rebate87A = rebate,
        surcharge = surcharge,
        cess = cess,
        totalTax = totalTax,
        slabBreakdowns = slabTaxes,
        highestSlabPercent = highestSlab
    )
}

fun calculateHraExemption(
    basicSalary: Double,
    hraReceived: Double,
    monthlyRentPaid: Double,
    isMetro: Boolean
): Double {
    if (basicSalary <= 0.0 || hraReceived <= 0.0 || monthlyRentPaid <= 0.0) return 0.0
    val totalRent = monthlyRentPaid * 12.0
    val tenPercentBasic = basicSalary * 0.10
    val rentPaidOverTenBasic = (totalRent - tenPercentBasic).coerceAtLeast(0.0)
    val percentageOfBasic = basicSalary * (if (isMetro) 0.50 else 0.40)
    
    return minOf(hraReceived, rentPaidOverTenBasic, percentageOfBasic)
}


@Composable
fun TaxDistributionBar(
    label: String,
    gross: Double,
    tax: Double,
    deductions: Double,
    activeColor: Color,
    isActiveRegime: Boolean
) {
    val netTakeHome = (gross - tax - deductions).coerceAtLeast(0.0)
    
    // Calculate proportions of gross
    val total = if (gross > 0) gross else 1.0
    val takeHomePct = if (gross > 0) (netTakeHome / total).toFloat() else 0.8f
    val deductionPct = if (gross > 0) (deductions / total).toFloat() else 0.1f
    val taxPct = if (gross > 0) (tax / total).toFloat() else 0.1f
    
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(activeColor)
                )
                Text(
                    text = label, 
                    fontSize = 13.sp, 
                    fontWeight = FontWeight.Bold, 
                    color = if (isActiveRegime) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
                if (isActiveRegime) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text("RECOMMENDED", fontSize = 8.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            Text(
                text = "Effective Rate: ${String.format("%.1f%%", (tax/total)*100)}", 
                fontSize = 11.sp, 
                fontWeight = FontWeight.SemiBold,
                color = TextSecondary
            )
        }
        
        // Stacked track
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f))
                .border(if (isActiveRegime) BorderStroke(1.5.dp, activeColor.copy(alpha = 0.5f)) else BorderStroke(0.dp, Color.Transparent), RoundedCornerShape(8.dp))
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                if (takeHomePct > 0.01f) {
                    Box(
                        modifier = Modifier
                            .weight(takeHomePct)
                            .fillMaxHeight()
                            .background(Color(0xFF2E7D32)) // Rich deep green for take home
                            .padding(horizontal = 6.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text("Take-Home", fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
                if (deductionPct > 0.01f) {
                    Box(
                        modifier = Modifier
                            .weight(deductionPct)
                            .fillMaxHeight()
                            .background(SophisticatedPurple) // Lilac/Purple for tax exempt investments
                            .padding(horizontal = 6.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text("Exempt", fontSize = 9.sp, color = Color.Black, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
                if (taxPct > 0.01f) {
                    Box(
                        modifier = Modifier
                            .weight(taxPct)
                            .fillMaxHeight()
                            .background(SophisticatedPink) // Pinkish Red for government tax
                            .padding(horizontal = 6.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text("Tax", fontSize = 9.sp, color = Color.Black, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
        }
        
        // Detailed legends with currency amounts
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column {
                    Text("TAKE-HOME", fontSize = 8.sp, color = TextTertiary, fontWeight = FontWeight.Bold)
                    Text(formatIndianAbbreviation(netTakeHome), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF81C784))
                }
                Column {
                    Text("EXEMPTIONS", fontSize = 8.sp, color = TextTertiary, fontWeight = FontWeight.Bold)
                    Text(formatIndianAbbreviation(deductions), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SophisticatedPurple)
                }
                Column {
                    Text("TOTAL TAX", fontSize = 8.sp, color = TextTertiary, fontWeight = FontWeight.Bold)
                    Text(formatIndianAbbreviation(tax), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SophisticatedPink)
                }
            }
        }
    }
}


@Composable
fun TaxRegimeComparisonBarChart(
    oldRegimeTax: Double,
    newRegimeTax: Double,
    modifier: Modifier = Modifier
) {
    val maxTax = Math.max(oldRegimeTax, newRegimeTax).coerceAtLeast(1000.0)
    
    // Width animation proportions
    val oldTaxRatio = if (maxTax > 0) (oldRegimeTax / maxTax).toFloat() else 0f
    val newTaxRatio = if (maxTax > 0) (newRegimeTax / maxTax).toFloat() else 0f
    
    val animatedOldRatio by animateFloatAsState(
        targetValue = oldTaxRatio,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "oldTaxRatio"
    )
    val animatedNewRatio by animateFloatAsState(
        targetValue = newTaxRatio,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "newTaxRatio"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Tax Regime Comparison Chart",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Dynamic, native comparisons of actual tax liability",
                            fontSize = 10.sp,
                            color = TextSecondary
                        )
                    }
                }
                
                // Native Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "D3 COGNITIVE",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Divider(color = BorderColor.copy(alpha = 0.2f))

            // Bars
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Old Regime Bar Actionable
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(SophisticatedPink)
                            )
                            Text(
                                text = "Old Regime Tax Liability",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = TextPrimary
                            )
                        }
                        Text(
                            text = formatIndianCurrency(oldRegimeTax),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = SophisticatedPink
                        )
                    }
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.08f))
                            .border(BorderStroke(0.5.dp, BorderColor.copy(alpha = 0.15f)), RoundedCornerShape(8.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(fraction = animatedOldRatio.coerceIn(0.01f, 1.0f))
                                .clip(RoundedCornerShape(8.dp))
                                .background(SophisticatedPink)
                        )
                        
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (oldRegimeTax > 0) "${Math.round(oldTaxRatio * 100)}%" else "100% Tax Free (NIL)",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (oldRegimeTax > 0) Color(0xFF1C1B1F) else Color(0xFF81C784)
                            )
                        }
                    }
                }

                // New Regime Bar Actionable
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(SophisticatedPurple)
                            )
                            Text(
                                text = "New Regime Tax Liability",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = TextPrimary
                            )
                        }
                        Text(
                            text = formatIndianCurrency(newRegimeTax),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = SophisticatedPurple
                        )
                    }
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.08f))
                            .border(BorderStroke(0.5.dp, BorderColor.copy(alpha = 0.15f)), RoundedCornerShape(8.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(fraction = animatedNewRatio.coerceIn(0.01f, 1.0f))
                                .clip(RoundedCornerShape(8.dp))
                                .background(SophisticatedPurple)
                        )
                        
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (newRegimeTax > 0) "${Math.round(newTaxRatio * 100)}%" else "100% Tax Free (NIL)",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (newRegimeTax > 0) Color(0xFF1C1B1F) else Color(0xFF81C784)
                            )
                        }
                    }
                }
            }
            
            // X-Axis Scales
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("NIL", fontSize = 9.sp, color = TextTertiary)
                Text(formatIndianAbbreviation(maxTax * 0.25), fontSize = 9.sp, color = TextTertiary)
                Text(formatIndianAbbreviation(maxTax * 0.5), fontSize = 9.sp, color = TextTertiary)
                Text(formatIndianAbbreviation(maxTax * 0.75), fontSize = 9.sp, color = TextTertiary)
                Text(formatIndianAbbreviation(maxTax), fontSize = 9.sp, color = TextTertiary)
            }

            // Summary Savings Alert
            val diff = Math.abs(oldRegimeTax - newRegimeTax)
            if (diff > 1.0) {
                val winner = if (oldRegimeTax < newRegimeTax) "Old Regime" else "New Regime"
                val winnerColor = if (oldRegimeTax < newRegimeTax) SophisticatedPink else SophisticatedPurple
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = winnerColor.copy(alpha = 0.08f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = winnerColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Estimated Saving: Choose the $winner to save ${formatIndianCurrency(diff)} per year!",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun TaxSavingSuggestionsPanel(
    annualIncome: Double,
    marginalTaxRate: Double,
    other80CDeduction: Double,
    total80CWithLoan: Double,
    medicalInsuranceValue: Double,
    loanType: LoanType,
    year1Interest: Double,
    applyLoanDeductions: Boolean,
    savingsPurelyFromLoan: Double,
    hraExemption: Double,
    onLinkLoanToggle: () -> Unit
) {
    // Determine the user's tax bracket / marginal rate description
    val marginalPercent = marginalTaxRate * 100.0
    val formattedMarginal = String.format("%.1f%%", marginalPercent)
    
    val slabAdvice = when {
        annualIncome <= 300000.0 -> {
            "Your income is up to ₹3 Lakhs, which is fully exempt from tax in both regimes. No tax savings are necessary right now."
        }
        annualIncome <= 700000.0 -> {
            "Rebate Eligible: Your income is below ₹7 Lakhs. The New Regime is 100% tax-free under Sec 87A rebate without any investments! If choosing the Old Regime, you need deductions to bring taxable income under ₹5 Lakhs to get a similar rebate."
        }
        annualIncome <= 1500000.0 -> {
            "Progressive Taxpayer: You fall into the 10% - 20% slab. Utilizing Section 80C and 80D deductions offers clean, high-ROI savings that can tip the balance in favor of the Old Regime!"
        }
        else -> {
            "High income earner (30% Peak Marginal Rate): Every ₹10,000 you claim in deductions directly saves you ₹3,120 in actual cash (including 4% Cess) under the Old Regime. Maximizing exemptions is extremely rewarding!"
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.5.dp, Color(0xFFFFB300).copy(alpha = 0.4f)), // Warm premium gold border for ideas/saving panel
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFB300).copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Suggestions",
                        tint = Color(0xFFFFB300),
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column {
                    Text(
                        text = "Dynamic Tax-Saving Recommendations",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = Color(0xFFFFB300)
                    )
                    Text(
                        text = "Real-time personalized plan based on your limits",
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                }
            }

            Divider(color = BorderColor.copy(alpha = 0.2f))

            // Slab-based status badge
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFB300).copy(alpha = 0.05f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ESTIMATED MARGINAL SLAB RATE",
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            color = Color(0xFFFFB300),
                            letterSpacing = 0.5.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFFFFB300).copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (marginalPercent > 0) "$formattedMarginal Slab" else "0% Slab (NIL Tax)",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFB300)
                            )
                        }
                    }
                    Text(
                        text = slabAdvice,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = TextPrimary
                    )
                }
            }

            // Suggestions List
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // SUGGESTION 1: SECTION 80C
                val max80C = 150000.0
                val rem80C = (max80C - total80CWithLoan).coerceAtLeast(0.0)
                val pct80C = (total80CWithLoan / max80C).coerceIn(0.0, 1.0).toFloat()
                
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(SophisticatedPink)
                            )
                            Text("Sec 80C Investment: PPF, Life Insurance, ELSS", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "${formatIndianAbbreviation(total80CWithLoan)} / 1.5L",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                    }
                    
                    // Simple progress track
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(BorderColor.copy(alpha = 0.2f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(pct80C)
                                .clip(CircleShape)
                                .background(SophisticatedPink)
                        )
                    }

                    if (rem80C > 1000.0) {
                        val cashSaving = rem80C * marginalTaxRate
                        Text(
                            text = "💡 Advice: Claim up to ₹${formatIndianAbbreviation(rem80C)} more under Section 80C by investing in tax-free Public Provident Fund (PPF) or ELSS mutual funds. This will save you ₹${formatIndianAbbreviation(cashSaving)} in actual tax!",
                            fontSize = 10.sp,
                            lineHeight = 13.sp,
                            color = TextSecondary
                        )
                    } else {
                        Text(
                            text = "🎉 Section 80C is fully maximized! Excellent work shielding ₹1,50,000 from taxation.",
                            fontSize = 10.sp,
                            color = Color(0xFF81C784),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // SUGGESTION 2: SECTION 80D
                val max80D = 75000.0
                val pct80D = (medicalInsuranceValue / max80D).coerceIn(0.0, 1.0).toFloat()
                val rem80D = (max80D - medicalInsuranceValue).coerceAtLeast(0.0)

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(SophisticatedPurple)
                            )
                            Text("Sec 80D Health Insurance Deduction", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "${formatIndianAbbreviation(medicalInsuranceValue)} / 75K",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                    }
                    
                    // Simple progress track
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(BorderColor.copy(alpha = 0.2f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(pct80D)
                                .clip(CircleShape)
                                .background(SophisticatedPurple)
                        )
                    }

                    if (rem80D > 1000.0) {
                        val maxSaving = rem80D * marginalTaxRate
                        Text(
                            text = "💡 Advice: Deduct health insurance premiums up to ₹25,000 for self/family, plus an extra ₹50,000 for senior parents under Sec 80D. Full use can reduce your tax liability by up to ₹${formatIndianAbbreviation(maxSaving)}.",
                            fontSize = 10.sp,
                            lineHeight = 13.sp,
                            color = TextSecondary
                        )
                    } else {
                        Text(
                            text = "🎉 Section 80D is fully utilized! You've achieved maximum health tax shielding.",
                            fontSize = 10.sp,
                            color = Color(0xFF81C784),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // SUGGESTION 3: ADDITIONAL NPS DEDUCTION (Section 80CCD(1B))
                if (marginalTaxRate > 0.0) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.03f))
                            .border(BorderStroke(1.dp, BorderColor.copy(alpha = 0.2f)), RoundedCornerShape(12.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                "NPS (National Pension Scheme) Extra ₹50,000",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        val npsActualSaving = 50000.0 * marginalTaxRate
                        Text(
                            text = "Section 80CCD(1B) offers a separate deductible allowance of ₹50,000 for NPS contributions on top of Section 80C. Placing ₹50k in NPS saves you ₹${formatIndianAbbreviation(npsActualSaving)} in cash outflows!",
                            fontSize = 10.sp,
                            lineHeight = 13.sp,
                            color = TextSecondary
                        )
                    }
                }

                // SUGGESTION 4: THE HOME LOAN SHIELD
                when {
                    loanType == LoanType.HOME -> {
                        if (!applyLoanDeductions) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.error.copy(alpha = 0.05f))
                                    .border(BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.2f)), RoundedCornerShape(12.dp))
                                    .padding(10.dp)
                                    .clickable { onLinkLoanToggle() },
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(
                                            imageVector = Icons.Default.Home,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            "Home Loan Deductions Unlinked!",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                    Text(
                                        "TAP TO LINK",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                                Text(
                                    text = "Your Home Loan is calculated but NOT linked to your Tax Planner. Click here to instantly deduct ₹${formatIndianAbbreviation(year1Interest)} in interest under Sec 24b and principal under Sec 80C to lower your Old Regime income tax!",
                                    fontSize = 10.sp,
                                    lineHeight = 13.sp,
                                    color = TextSecondary
                                )
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF2E7D32).copy(alpha = 0.05f))
                                    .border(BorderStroke(1.dp, Color(0xFF2E7D32).copy(alpha = 0.2f)), RoundedCornerShape(12.dp))
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(
                                        imageVector = Icons.Default.Home,
                                        contentDescription = null,
                                        tint = Color(0xFF81C784),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        "Home Loan Tax Shield Active!",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF81C784)
                                    )
                                }
                                Text(
                                    text = "Your Year 1 Home Loan interest of ₹${formatIndianAbbreviation(year1Interest)} is claimed under Sec 24b. This linked benefit is reducing your taxes by ₹${formatIndianAbbreviation(savingsPurelyFromLoan)} under the Old Tax Regime!",
                                    fontSize = 10.sp,
                                    lineHeight = 13.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                    else -> {
                        // For other loan types or general home loan tips
                        if (annualIncome > 1000000.0) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.02f))
                                    .border(BorderStroke(1.dp, BorderColor.copy(alpha = 0.15f)), RoundedCornerShape(12.dp))
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(
                                        imageVector = Icons.Default.Home,
                                        contentDescription = null,
                                        tint = TextSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        "Property Acquisition Shield (Sec 24b)",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                }
                                Text(
                                    text = "Taking a Home Loan allows a massive tax shelter under Section 24b of up to ₹2,00,000 for interest payments and ₹1,50,000 for principal repayment under Sec 80C. This is highly recommended for high earners.",
                                    fontSize = 10.sp,
                                    lineHeight = 13.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


