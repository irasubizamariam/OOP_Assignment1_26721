package com.auca.penalty;

import com.auca.exceptions.InvalidTaxCalculationException;
import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import com.auca.taxobligation.TaxObligation;
import java.math.BigDecimal;
import java.math.RoundingMode;

/** Fictional penalty on an obligation: amount = base x rate / 100 (HALF_UP, 2 decimals). */
public class Penalty implements Identifiable, Validatable {
    private String penaltyId;
    private TaxObligation obligation;
    private String penaltyType;
    private BigDecimal baseAmount;
    private BigDecimal penaltyRate;
    private BigDecimal penaltyAmount;

    public Penalty(String penaltyId, TaxObligation obligation, String penaltyType,
                   BigDecimal baseAmount, BigDecimal penaltyRate, BigDecimal penaltyAmount) {
        this.penaltyId = penaltyId == null ? null : penaltyId.trim();
        this.obligation = obligation;
        this.penaltyType = penaltyType == null ? null : penaltyType.trim().toUpperCase();
        this.baseAmount = baseAmount;
        this.penaltyRate = penaltyRate;
        this.penaltyAmount = penaltyAmount;
    }

    public static BigDecimal calculate(BigDecimal base, BigDecimal rate) {
        return base.multiply(rate).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
    }

    public String getPenaltyId() { return penaltyId; }
    public TaxObligation getObligation() { return obligation; }
    public String getPenaltyType() { return penaltyType; }
    public BigDecimal getBaseAmount() { return baseAmount; }
    public BigDecimal getPenaltyRate() { return penaltyRate; }
    public BigDecimal getPenaltyAmount() { return penaltyAmount; }

    @Override public String getId() { return penaltyId; }
    @Override public String getDisplayName() { return penaltyType + " on " + obligation.getObligationId(); }
    @Override public boolean isActive() { return true; }

    @Override
    public void validate() throws ValidationException {
        Validatable.text("Penalty ID", penaltyId, 3, 30);
        if (obligation == null) throw new ValidationException("Obligation reference is missing.");
        Validatable.oneOf("Penalty type", penaltyType, "LATE_FILING", "LATE_PAYMENT");
        Validatable.moneyRange("Base amount", baseAmount, false);
        if (penaltyRate == null) throw new ValidationException("Penalty rate is required.");
        Validatable.moneyRange("Penalty rate", penaltyRate, false);
        if (penaltyRate.compareTo(new BigDecimal("100")) > 0) throw new ValidationException("Penalty rate must be between 0 and 100.");
        Validatable.moneyRange("Penalty amount", penaltyAmount, false);
        BigDecimal expected = calculate(baseAmount, penaltyRate);
        if (expected.compareTo(penaltyAmount) != 0)
            throw new InvalidTaxCalculationException("Penalty amount " + penaltyAmount + " should be " + expected + ".");
    }

    @Override
    public void printDetails() {
        System.out.println("=== PENALTY ===");
        System.out.println("  Penalty ID     : " + penaltyId);
        System.out.println("  Obligation     : " + obligation.getObligationId());
        System.out.println("  Type           : " + penaltyType);
        System.out.println("  Base amount    : " + baseAmount);
        System.out.println("  Rate (%)       : " + penaltyRate);
        System.out.println("  Penalty amount : " + penaltyAmount);
    }

    @Override public String getSummary() { return "[Penalty] " + penaltyId + " | " + penaltyType + " | obligation " + obligation.getObligationId() + " | " + penaltyAmount; }
}
