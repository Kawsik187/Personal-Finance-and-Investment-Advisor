package com.finance.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Financial Planning and Calculation Service
 * Provides calculators for SIP, EMI, Retirement, Tax, etc.
 */
@Service
public class FinancialPlanningService {
    
    /**
     * SIP (Systematic Investment Plan) Calculator
     * Calculates future value of monthly SIP investments
     */
    public SIPCalculation calculateSIP(
            BigDecimal monthlyInvestment,
            BigDecimal expectedReturnRate, // Annual percentage
            int years) {
        
        int months = years * 12;
        BigDecimal monthlyRate = expectedReturnRate
                .divide(new BigDecimal("12"), 10, RoundingMode.HALF_UP)
                .divide(new BigDecimal("100"), 10, RoundingMode.HALF_UP);
        
        // Future Value = P × [(1 + r)^n - 1] / r × (1 + r)
        BigDecimal onePlusRate = BigDecimal.ONE.add(monthlyRate);
        BigDecimal power = onePlusRate.pow(months);
        
        BigDecimal futureValue = monthlyInvestment
                .multiply(power.subtract(BigDecimal.ONE))
                .divide(monthlyRate, 2, RoundingMode.HALF_UP)
                .multiply(onePlusRate);
        
        BigDecimal totalInvested = monthlyInvestment.multiply(new BigDecimal(months));
        BigDecimal totalReturns = futureValue.subtract(totalInvested);
        
        return new SIPCalculation(
                monthlyInvestment,
                years,
                expectedReturnRate,
                totalInvested,
                totalReturns,
                futureValue
        );
    }
    
    /**
     * EMI (Equated Monthly Installment) Calculator
     * Calculates monthly EMI for loan
     */
    public EMICalculation calculateEMI(
            BigDecimal principalAmount,
            BigDecimal annualInterestRate,
            int tenureYears) {
        
        int months = tenureYears * 12;
        BigDecimal monthlyRate = annualInterestRate
                .divide(new BigDecimal("12"), 10, RoundingMode.HALF_UP)
                .divide(new BigDecimal("100"), 10, RoundingMode.HALF_UP);
        
        // EMI = [P × r × (1 + r)^n] / [(1 + r)^n - 1]
        BigDecimal onePlusRate = BigDecimal.ONE.add(monthlyRate);
        BigDecimal power = onePlusRate.pow(months);
        
        BigDecimal emi = principalAmount
                .multiply(monthlyRate)
                .multiply(power)
                .divide(power.subtract(BigDecimal.ONE), 2, RoundingMode.HALF_UP);
        
        BigDecimal totalPayment = emi.multiply(new BigDecimal(months));
        BigDecimal totalInterest = totalPayment.subtract(principalAmount);
        
        return new EMICalculation(
                principalAmount,
                annualInterestRate,
                tenureYears,
                emi,
                totalPayment,
                totalInterest
        );
    }
    
    /**
     * Retirement Planning Calculator
     * Calculates how much you need to save for retirement
     */
    public RetirementPlan calculateRetirementPlan(
            int currentAge,
            int retirementAge,
            BigDecimal currentSavings,
            BigDecimal monthlyExpenses,
            BigDecimal inflationRate,
            BigDecimal expectedReturn,
            int lifeExpectancy) {
        
        int yearsToRetirement = retirementAge - currentAge;
        int yearsInRetirement = lifeExpectancy - retirementAge;
        
        // Calculate future monthly expenses considering inflation
        BigDecimal inflationMultiplier = BigDecimal.ONE.add(
                inflationRate.divide(new BigDecimal("100"), 10, RoundingMode.HALF_UP)
        ).pow(yearsToRetirement);
        
        BigDecimal futureMonthlyExpenses = monthlyExpenses.multiply(inflationMultiplier);
        
        // Calculate corpus needed at retirement
        BigDecimal annualExpenses = futureMonthlyExpenses.multiply(new BigDecimal("12"));
        BigDecimal corpusNeeded = annualExpenses.multiply(new BigDecimal(yearsInRetirement));
        
        // Adjust for investment returns during retirement
        BigDecimal adjustedCorpus = corpusNeeded.multiply(new BigDecimal("0.75")); // Conservative adjustment
        
        // Calculate required monthly SIP
        BigDecimal requiredMonthlySIP = calculateRequiredSIPForTarget(
                currentSavings,
                adjustedCorpus,
                expectedReturn,
                yearsToRetirement
        );
        
        return new RetirementPlan(
                currentAge,
                retirementAge,
                yearsToRetirement,
                yearsInRetirement,
                currentSavings,
                adjustedCorpus,
                requiredMonthlySIP,
                futureMonthlyExpenses
        );
    }
    
    /**
     * Calculate required monthly SIP to reach a target amount
     */
    private BigDecimal calculateRequiredSIPForTarget(
            BigDecimal currentAmount,
            BigDecimal targetAmount,
            BigDecimal annualReturn,
            int years) {
        
        // Future value of current amount
        BigDecimal futureValueOfCurrent = currentAmount.multiply(
                BigDecimal.ONE.add(annualReturn.divide(new BigDecimal("100"), 10, RoundingMode.HALF_UP))
                        .pow(years)
        );
        
        BigDecimal remainingTarget = targetAmount.subtract(futureValueOfCurrent);
        
        if (remainingTarget.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        
        int months = years * 12;
        BigDecimal monthlyRate = annualReturn
                .divide(new BigDecimal("1200"), 10, RoundingMode.HALF_UP);
        
        BigDecimal onePlusRate = BigDecimal.ONE.add(monthlyRate);
        BigDecimal power = onePlusRate.pow(months);
        
        // SIP = FV × r / [(1 + r)^n - 1] × (1 + r)
        BigDecimal requiredSIP = remainingTarget
                .multiply(monthlyRate)
                .divide(power.subtract(BigDecimal.ONE), 2, RoundingMode.HALF_UP)
                .divide(onePlusRate, 2, RoundingMode.HALF_UP);
        
        return requiredSIP;
    }
    
    /**
     * Emergency Fund Calculator
     * Recommends emergency fund size
     */
    public EmergencyFundPlan calculateEmergencyFund(
            BigDecimal monthlyExpenses,
            String employmentType, // SALARIED, SELF_EMPLOYED, BUSINESS
            int dependents) {
        
        // Recommended months of expenses
        int recommendedMonths = 6; // Default
        
        if ("SELF_EMPLOYED".equals(employmentType) || "BUSINESS".equals(employmentType)) {
            recommendedMonths = 9; // More volatile income
        }
        
        // Add buffer for dependents
        if (dependents > 2) {
            recommendedMonths += 3;
        }
        
        BigDecimal recommendedAmount = monthlyExpenses.multiply(new BigDecimal(recommendedMonths));
        
        List<String> recommendations = new ArrayList<>();
        recommendations.add("Keep emergency fund in highly liquid instruments");
        recommendations.add("Consider high-interest savings accounts or liquid funds");
        recommendations.add("Do not invest emergency fund in equity or risky assets");
        recommendations.add("Review and adjust fund size annually");
        
        return new EmergencyFundPlan(
                monthlyExpenses,
                recommendedMonths,
                recommendedAmount,
                recommendations
        );
    }
    
    /**
     * Loan Payoff Calculator
     * Calculate optimal loan repayment strategy
     */
    public LoanPayoffPlan calculateLoanPayoff(
            BigDecimal outstandingPrincipal,
            BigDecimal monthlyEMI,
            BigDecimal interestRate,
            BigDecimal extraPayment) {
        
        BigDecimal monthlyRate = interestRate
                .divide(new BigDecimal("1200"), 10, RoundingMode.HALF_UP);
        
        // Calculate current tenure
        BigDecimal numerator = monthlyEMI
                .divide(monthlyEMI.subtract(outstandingPrincipal.multiply(monthlyRate)), 10, RoundingMode.HALF_UP);
        
        int currentMonths = (int) Math.ceil(Math.log(numerator.doubleValue()) / 
                                           Math.log(1 + monthlyRate.doubleValue()));
        
        // Calculate with extra payment
        BigDecimal newMonthlyPayment = monthlyEMI.add(extraPayment);
        BigDecimal newNumerator = newMonthlyPayment
                .divide(newMonthlyPayment.subtract(outstandingPrincipal.multiply(monthlyRate)), 10, RoundingMode.HALF_UP);
        
        int newMonths = (int) Math.ceil(Math.log(newNumerator.doubleValue()) / 
                                        Math.log(1 + monthlyRate.doubleValue()));
        
        int monthsSaved = currentMonths - newMonths;
        BigDecimal interestSaved = monthlyEMI.multiply(new BigDecimal(currentMonths))
                .subtract(newMonthlyPayment.multiply(new BigDecimal(newMonths)));
        
        return new LoanPayoffPlan(
                outstandingPrincipal,
                monthlyEMI,
                extraPayment,
                currentMonths,
                newMonths,
                monthsSaved,
                interestSaved
        );
    }
    
    /**
     * Tax Optimization Calculator (Indian Tax System)
     * Calculate potential tax savings
     */
    public TaxOptimization calculateTaxSavings(BigDecimal annualIncome) {
        // Old tax regime calculations (with deductions)
        BigDecimal taxableIncome = annualIncome;
        BigDecimal standardDeduction = new BigDecimal("50000");
        taxableIncome = taxableIncome.subtract(standardDeduction);
        
        BigDecimal tax = calculateIncomeTax(taxableIncome);
        
        // Potential savings through 80C (max 1.5 lakh)
        BigDecimal section80CSavings = new BigDecimal("46800"); // 30% of 1.5L for 30% bracket
        
        Map<String, BigDecimal> savingOptions = new HashMap<>();
        savingOptions.put("80C - ELSS/PPF/EPF", new BigDecimal("150000"));
        savingOptions.put("80D - Health Insurance", new BigDecimal("25000"));
        savingOptions.put("80CCD(1B) - NPS", new BigDecimal("50000"));
        savingOptions.put("HRA", new BigDecimal("60000"));
        savingOptions.put("Home Loan Interest", new BigDecimal("200000"));
        
        return new TaxOptimization(
                annualIncome,
                tax,
                section80CSavings,
                savingOptions
        );
    }
    
    /**
     * Calculate income tax based on new slabs (simplified)
     */
    private BigDecimal calculateIncomeTax(BigDecimal taxableIncome) {
        BigDecimal tax = BigDecimal.ZERO;
        
        if (taxableIncome.compareTo(new BigDecimal("1000000")) > 0) {
            tax = tax.add(taxableIncome.subtract(new BigDecimal("1000000"))
                    .multiply(new BigDecimal("0.30")));
            taxableIncome = new BigDecimal("1000000");
        }
        if (taxableIncome.compareTo(new BigDecimal("500000")) > 0) {
            tax = tax.add(taxableIncome.subtract(new BigDecimal("500000"))
                    .multiply(new BigDecimal("0.20")));
            taxableIncome = new BigDecimal("500000");
        }
        if (taxableIncome.compareTo(new BigDecimal("250000")) > 0) {
            tax = tax.add(taxableIncome.subtract(new BigDecimal("250000"))
                    .multiply(new BigDecimal("0.05")));
        }
        
        return tax;
    }
    
    // Inner classes for structured responses
    
    public static class SIPCalculation {
        private BigDecimal monthlyInvestment;
        private int years;
        private BigDecimal returnRate;
        private BigDecimal totalInvested;
        private BigDecimal totalReturns;
        private BigDecimal futureValue;
        
        public SIPCalculation(BigDecimal monthlyInvestment, int years, BigDecimal returnRate,
                            BigDecimal totalInvested, BigDecimal totalReturns, BigDecimal futureValue) {
            this.monthlyInvestment = monthlyInvestment;
            this.years = years;
            this.returnRate = returnRate;
            this.totalInvested = totalInvested;
            this.totalReturns = totalReturns;
            this.futureValue = futureValue;
        }
        
        public BigDecimal getMonthlyInvestment() { return monthlyInvestment; }
        public int getYears() { return years; }
        public BigDecimal getReturnRate() { return returnRate; }
        public BigDecimal getTotalInvested() { return totalInvested; }
        public BigDecimal getTotalReturns() { return totalReturns; }
        public BigDecimal getFutureValue() { return futureValue; }
    }
    
    public static class EMICalculation {
        private BigDecimal principalAmount;
        private BigDecimal interestRate;
        private int tenureYears;
        private BigDecimal monthlyEMI;
        private BigDecimal totalPayment;
        private BigDecimal totalInterest;
        
        public EMICalculation(BigDecimal principalAmount, BigDecimal interestRate, int tenureYears,
                            BigDecimal monthlyEMI, BigDecimal totalPayment, BigDecimal totalInterest) {
            this.principalAmount = principalAmount;
            this.interestRate = interestRate;
            this.tenureYears = tenureYears;
            this.monthlyEMI = monthlyEMI;
            this.totalPayment = totalPayment;
            this.totalInterest = totalInterest;
        }
        
        public BigDecimal getPrincipalAmount() { return principalAmount; }
        public BigDecimal getInterestRate() { return interestRate; }
        public int getTenureYears() { return tenureYears; }
        public BigDecimal getMonthlyEMI() { return monthlyEMI; }
        public BigDecimal getTotalPayment() { return totalPayment; }
        public BigDecimal getTotalInterest() { return totalInterest; }
    }
    
    public static class RetirementPlan {
        private int currentAge;
        private int retirementAge;
        private int yearsToRetirement;
        private int yearsInRetirement;
        private BigDecimal currentSavings;
        private BigDecimal corpusNeeded;
        private BigDecimal requiredMonthlySIP;
        private BigDecimal futureMonthlyExpenses;
        
        public RetirementPlan(int currentAge, int retirementAge, int yearsToRetirement,
                            int yearsInRetirement, BigDecimal currentSavings, BigDecimal corpusNeeded,
                            BigDecimal requiredMonthlySIP, BigDecimal futureMonthlyExpenses) {
            this.currentAge = currentAge;
            this.retirementAge = retirementAge;
            this.yearsToRetirement = yearsToRetirement;
            this.yearsInRetirement = yearsInRetirement;
            this.currentSavings = currentSavings;
            this.corpusNeeded = corpusNeeded;
            this.requiredMonthlySIP = requiredMonthlySIP;
            this.futureMonthlyExpenses = futureMonthlyExpenses;
        }
        
        public int getCurrentAge() { return currentAge; }
        public int getRetirementAge() { return retirementAge; }
        public int getYearsToRetirement() { return yearsToRetirement; }
        public int getYearsInRetirement() { return yearsInRetirement; }
        public BigDecimal getCurrentSavings() { return currentSavings; }
        public BigDecimal getCorpusNeeded() { return corpusNeeded; }
        public BigDecimal getRequiredMonthlySIP() { return requiredMonthlySIP; }
        public BigDecimal getFutureMonthlyExpenses() { return futureMonthlyExpenses; }
    }
    
    public static class EmergencyFundPlan {
        private BigDecimal monthlyExpenses;
        private int recommendedMonths;
        private BigDecimal recommendedAmount;
        private List<String> recommendations;
        
        public EmergencyFundPlan(BigDecimal monthlyExpenses, int recommendedMonths,
                               BigDecimal recommendedAmount, List<String> recommendations) {
            this.monthlyExpenses = monthlyExpenses;
            this.recommendedMonths = recommendedMonths;
            this.recommendedAmount = recommendedAmount;
            this.recommendations = recommendations;
        }
        
        public BigDecimal getMonthlyExpenses() { return monthlyExpenses; }
        public int getRecommendedMonths() { return recommendedMonths; }
        public BigDecimal getRecommendedAmount() { return recommendedAmount; }
        public List<String> getRecommendations() { return recommendations; }
    }
    
    public static class LoanPayoffPlan {
        private BigDecimal outstandingPrincipal;
        private BigDecimal monthlyEMI;
        private BigDecimal extraPayment;
        private int currentMonths;
        private int newMonths;
        private int monthsSaved;
        private BigDecimal interestSaved;
        
        public LoanPayoffPlan(BigDecimal outstandingPrincipal, BigDecimal monthlyEMI, BigDecimal extraPayment,
                            int currentMonths, int newMonths, int monthsSaved, BigDecimal interestSaved) {
            this.outstandingPrincipal = outstandingPrincipal;
            this.monthlyEMI = monthlyEMI;
            this.extraPayment = extraPayment;
            this.currentMonths = currentMonths;
            this.newMonths = newMonths;
            this.monthsSaved = monthsSaved;
            this.interestSaved = interestSaved;
        }
        
        public BigDecimal getOutstandingPrincipal() { return outstandingPrincipal; }
        public BigDecimal getMonthlyEMI() { return monthlyEMI; }
        public BigDecimal getExtraPayment() { return extraPayment; }
        public int getCurrentMonths() { return currentMonths; }
        public int getNewMonths() { return newMonths; }
        public int getMonthsSaved() { return monthsSaved; }
        public BigDecimal getInterestSaved() { return interestSaved; }
    }
    
    public static class TaxOptimization {
        private BigDecimal annualIncome;
        private BigDecimal currentTax;
        private BigDecimal potentialSavings;
        private Map<String, BigDecimal> savingOptions;
        
        public TaxOptimization(BigDecimal annualIncome, BigDecimal currentTax,
                             BigDecimal potentialSavings, Map<String, BigDecimal> savingOptions) {
            this.annualIncome = annualIncome;
            this.currentTax = currentTax;
            this.potentialSavings = potentialSavings;
            this.savingOptions = savingOptions;
        }
        
        public BigDecimal getAnnualIncome() { return annualIncome; }
        public BigDecimal getCurrentTax() { return currentTax; }
        public BigDecimal getPotentialSavings() { return potentialSavings; }
        public Map<String, BigDecimal> getSavingOptions() { return savingOptions; }
    }
}
