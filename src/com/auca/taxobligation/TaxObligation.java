package com.auca.taxobligation;

import com.auca.abstracts.RegisteredTaxpayer;
import com.auca.exceptions.InvalidTaxPeriodException;
import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import com.auca.taxtype.TaxType;
import java.time.LocalDate;

/** A duty of one taxpayer to file/pay one tax type for one period. */
public class TaxObligation implements Identifiable, Validatable {
    private String obligationId;
    private RegisteredTaxpayer taxpayer;
    private TaxType taxType;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private LocalDate dueDate;
    private boolean active = true;   // extra field: false once the obligation is withdrawn

    public TaxObligation(String obligationId, RegisteredTaxpayer taxpayer, TaxType taxType,
                         LocalDate periodStart, LocalDate periodEnd, LocalDate dueDate) {
        this.obligationId = obligationId == null ? null : obligationId.trim();
        this.taxpayer = taxpayer;
        this.taxType = taxType;
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
        this.dueDate = dueDate;
    }

    public String getObligationId() { return obligationId; }
    public RegisteredTaxpayer getTaxpayer() { return taxpayer; }
    public TaxType getTaxType() { return taxType; }
    public LocalDate getPeriodStart() { return periodStart; }
    public LocalDate getPeriodEnd() { return periodEnd; }
    public LocalDate getDueDate() { return dueDate; }

    /** True when the two obligations belong to the same taxpayer and tax type and their periods overlap. */
    public boolean overlaps(TaxObligation o) {
        return o != null && o.taxpayer == taxpayer && o.taxType == taxType
                && !periodStart.isAfter(o.periodEnd) && !o.periodStart.isAfter(periodEnd);
    }

    @Override public String getId() { return obligationId; }
    @Override public String getDisplayName() { return obligationId + " [" + taxType.getTaxCode() + " " + periodStart + ".." + periodEnd + "]"; }
    @Override public boolean isActive() { return active; }

    @Override
    public void validate() throws ValidationException {
        Validatable.text("Obligation ID", obligationId, 3, 30);
        if (taxpayer == null) throw new ValidationException("Taxpayer reference is missing.");
        if (taxType == null) throw new ValidationException("Tax type reference is missing.");
        if (!taxpayer.isActive()) throw new ValidationException("Taxpayer " + taxpayer.getTin() + " is not ACTIVE.");
        if (!taxType.isActive()) throw new ValidationException("Tax type " + taxType.getTaxCode() + " is not active.");
        if (periodStart == null || periodEnd == null || dueDate == null) throw new ValidationException("Period start, end and due date are required.");
        if (periodStart.isAfter(periodEnd)) throw new InvalidTaxPeriodException("Period start " + periodStart + " is after period end " + periodEnd + ".");
        if (dueDate.isBefore(periodEnd)) throw new InvalidTaxPeriodException("Due date " + dueDate + " cannot precede period end " + periodEnd + ".");
    }

    @Override
    public void printDetails() {
        System.out.println("=== TAX OBLIGATION ===");
        System.out.println("  Obligation ID  : " + obligationId);
        System.out.println("  Taxpayer       : " + taxpayer.getDisplayName());
        System.out.println("  Tax type       : " + taxType.getDisplayName());
        System.out.println("  Period start   : " + periodStart);
        System.out.println("  Period end     : " + periodEnd);
        System.out.println("  Due date       : " + dueDate);
    }

    @Override public String getSummary() { return "[Obligation] " + obligationId + " | TIN " + taxpayer.getTin() + " | " + taxType.getTaxCode() + " | " + periodStart + " to " + periodEnd + " | due " + dueDate; }
}
