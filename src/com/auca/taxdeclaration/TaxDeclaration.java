package com.auca.taxdeclaration;

import com.auca.exceptions.InvalidStatusTransitionException;
import com.auca.exceptions.InvalidTaxCalculationException;
import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import com.auca.taxobligation.TaxObligation;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/** A taxpayer's declaration for one obligation. Status: SUBMITTED, ASSESSED or REJECTED. */
public class TaxDeclaration implements Identifiable, Validatable {
    private String declarationId;
    private TaxObligation obligation;
    private LocalDate filingDate;
    private BigDecimal taxableAmount;
    private BigDecimal declaredTax;
    private String status;
    private boolean late;   // extra field: set once at filing, filing date is never altered

    public TaxDeclaration(String declarationId, TaxObligation obligation, LocalDate filingDate,
                          BigDecimal taxableAmount, BigDecimal declaredTax, String status) {
        this.declarationId = declarationId == null ? null : declarationId.trim();
        this.obligation = obligation;
        this.filingDate = filingDate;
        this.taxableAmount = taxableAmount;
        this.declaredTax = declaredTax;
        this.status = status == null ? null : status.trim().toUpperCase();
        this.late = obligation != null && filingDate != null && filingDate.isAfter(obligation.getDueDate());
    }

    /** expected tax = taxable x rate / 100, HALF_UP to 2 decimals. */
    public static BigDecimal expectedTax(BigDecimal taxable, BigDecimal rate) {
        return taxable.multiply(rate).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
    }

    public String getDeclarationId() { return declarationId; }
    public TaxObligation getObligation() { return obligation; }
    public LocalDate getFilingDate() { return filingDate; }
    public BigDecimal getTaxableAmount() { return taxableAmount; }
    public BigDecimal getDeclaredTax() { return declaredTax; }
    public String getStatus() { return status; }
    public boolean isLate() { return late; }

    /** Allowed: SUBMITTED->ASSESSED, SUBMITTED->REJECTED, ASSESSED->SUBMITTED (assessment cancelled). */
    public boolean canChangeTo(String newStatus) {
        return ("SUBMITTED".equals(status) && ("ASSESSED".equals(newStatus) || "REJECTED".equals(newStatus)))
                || ("ASSESSED".equals(status) && "SUBMITTED".equals(newStatus));
    }

    public void changeStatus(String newStatus) throws InvalidStatusTransitionException {
        if (!canChangeTo(newStatus)) throw new InvalidStatusTransitionException("Declaration " + declarationId + ": cannot change status " + status + " -> " + newStatus + ".");
        this.status = newStatus;
    }

    @Override public String getId() { return declarationId; }
    @Override public String getDisplayName() { return declarationId + " (" + obligation.getObligationId() + ")"; }
    @Override public boolean isActive() { return !"REJECTED".equals(status); }

    @Override
    public void validate() throws ValidationException {
        Validatable.text("Declaration ID", declarationId, 3, 30);
        if (obligation == null) throw new ValidationException("Obligation reference is missing.");
        if (filingDate == null) throw new ValidationException("Filing date is required.");
        if (filingDate.isAfter(LocalDate.now())) throw new ValidationException("Filing date cannot be in the future.");
        if (filingDate.isBefore(obligation.getPeriodStart())) throw new ValidationException("Filing date cannot precede the period start.");
        Validatable.moneyRange("Taxable amount", taxableAmount, false);
        Validatable.moneyRange("Declared tax", declaredTax, false);
        Validatable.oneOf("Declaration status", status, "SUBMITTED", "ASSESSED", "REJECTED");
        BigDecimal expected = expectedTax(taxableAmount, obligation.getTaxType().getRate());
        if (declaredTax.subtract(expected).abs().compareTo(new BigDecimal("0.01")) > 0)
            throw new InvalidTaxCalculationException("Declared tax " + declaredTax + " does not match expected tax " + expected
                    + " (" + taxableAmount + " x " + obligation.getTaxType().getRate() + "% / 100).");
    }

    @Override
    public void printDetails() {
        System.out.println("=== TAX DECLARATION ===");
        System.out.println("  Declaration ID : " + declarationId);
        System.out.println("  Obligation     : " + obligation.getDisplayName());
        System.out.println("  Taxpayer       : " + obligation.getTaxpayer().getDisplayName());
        System.out.println("  Filing date    : " + filingDate + (late ? "  (LATE - due " + obligation.getDueDate() + ")" : ""));
        System.out.println("  Taxable amount : " + taxableAmount);
        System.out.println("  Declared tax   : " + declaredTax);
        System.out.println("  Status         : " + status);
    }

    @Override public String getSummary() { return "[Declaration] " + declarationId + " | " + obligation.getObligationId() + " | filed " + filingDate + (late ? " LATE" : "") + " | tax " + declaredTax + " | " + status; }
}
