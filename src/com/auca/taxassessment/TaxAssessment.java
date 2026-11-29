package com.auca.taxassessment;

import com.auca.exceptions.InvalidStatusTransitionException;
import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import com.auca.taxdeclaration.TaxDeclaration;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Official assessment of a declaration. Status: DRAFT, CONFIRMED or CANCELLED. */
public class TaxAssessment implements Identifiable, Validatable {
    private String assessmentId;
    private TaxDeclaration declaration;
    private BigDecimal assessedTax;
    private BigDecimal adjustmentAmount;
    private LocalDate assessmentDate;
    private String status;

    public TaxAssessment(String assessmentId, TaxDeclaration declaration, BigDecimal assessedTax,
                         BigDecimal adjustmentAmount, LocalDate assessmentDate, String status) {
        this.assessmentId = assessmentId == null ? null : assessmentId.trim();
        this.declaration = declaration;
        this.assessedTax = assessedTax;
        this.adjustmentAmount = adjustmentAmount;
        this.assessmentDate = assessmentDate;
        this.status = status == null ? null : status.trim().toUpperCase();
    }

    public String getAssessmentId() { return assessmentId; }
    public TaxDeclaration getDeclaration() { return declaration; }
    public BigDecimal getAssessedTax() { return assessedTax; }
    public BigDecimal getAdjustmentAmount() { return adjustmentAmount; }
    public LocalDate getAssessmentDate() { return assessmentDate; }
    public String getStatus() { return status; }
    public void setAdjustmentAmount(BigDecimal a) { this.adjustmentAmount = a; }

    /** Assessment total = assessedTax + adjustmentAmount. */
    public BigDecimal getTotal() { return assessedTax.add(adjustmentAmount); }

    /** DRAFT->CONFIRMED, DRAFT->CANCELLED, CONFIRMED->CANCELLED. Anything else is rejected. */
    public boolean canChangeTo(String newStatus) {
        return ("DRAFT".equals(status) && ("CONFIRMED".equals(newStatus) || "CANCELLED".equals(newStatus)))
                || ("CONFIRMED".equals(status) && "CANCELLED".equals(newStatus));
    }

    public void changeStatus(String newStatus) throws InvalidStatusTransitionException {
        if (!canChangeTo(newStatus)) throw new InvalidStatusTransitionException("Assessment " + assessmentId + ": cannot change status " + status + " -> " + newStatus + ".");
        this.status = newStatus;
    }

    @Override public String getId() { return assessmentId; }
    @Override public String getDisplayName() { return assessmentId + " (" + declaration.getDeclarationId() + ")"; }
    @Override public boolean isActive() { return !"CANCELLED".equals(status); }

    @Override
    public void validate() throws ValidationException {
        Validatable.text("Assessment ID", assessmentId, 3, 30);
        if (declaration == null) throw new ValidationException("Declaration reference is missing.");
        if ("REJECTED".equals(declaration.getStatus())) throw new ValidationException("A rejected declaration cannot be assessed.");
        Validatable.moneyRange("Assessed tax", assessedTax, false);
        Validatable.moneyRange("Adjustment amount", adjustmentAmount, true);
        if (getTotal().signum() < 0) throw new ValidationException("Assessment total (" + getTotal() + ") cannot be negative.");
        Validatable.moneyRange("Assessment total", getTotal(), false);
        if (assessmentDate == null) throw new ValidationException("Assessment date is required.");
        if (assessmentDate.isAfter(LocalDate.now())) throw new ValidationException("Assessment date cannot be in the future.");
        if (assessmentDate.isBefore(declaration.getFilingDate())) throw new ValidationException("Assessment date cannot precede the filing date.");
        Validatable.oneOf("Assessment status", status, "DRAFT", "CONFIRMED", "CANCELLED");
    }

    @Override
    public void printDetails() {
        System.out.println("=== TAX ASSESSMENT ===");
        System.out.println("  Assessment ID  : " + assessmentId);
        System.out.println("  Declaration    : " + declaration.getDeclarationId() + " (tax " + declaration.getDeclaredTax() + ")");
        System.out.println("  Taxpayer       : " + declaration.getObligation().getTaxpayer().getDisplayName());
        System.out.println("  Assessed tax   : " + assessedTax);
        System.out.println("  Adjustment     : " + adjustmentAmount);
        System.out.println("  TOTAL          : " + getTotal());
        System.out.println("  Assessed on    : " + assessmentDate);
        System.out.println("  Status         : " + status);
    }

    @Override public String getSummary() { return "[Assessment] " + assessmentId + " | decl " + declaration.getDeclarationId() + " | total " + getTotal() + " | " + status; }
}
