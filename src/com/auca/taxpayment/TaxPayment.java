package com.auca.taxpayment;

import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import com.auca.taxassessment.TaxAssessment;
import java.math.BigDecimal;
import java.time.LocalDate;

/** A (partial or full) payment against a CONFIRMED assessment. */
public class TaxPayment implements Identifiable, Validatable {
    private String paymentId;
    private TaxAssessment assessment;
    private String paymentReference;
    private BigDecimal amount;
    private LocalDate paymentDate;
    private String paymentMethod;

    public TaxPayment(String paymentId, TaxAssessment assessment, String paymentReference,
                      BigDecimal amount, LocalDate paymentDate, String paymentMethod) {
        this.paymentId = paymentId == null ? null : paymentId.trim();
        this.assessment = assessment;
        this.paymentReference = paymentReference == null ? null : paymentReference.trim();
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod == null ? null : paymentMethod.trim().toUpperCase();
    }

    public String getPaymentId() { return paymentId; }
    public TaxAssessment getAssessment() { return assessment; }
    public String getPaymentReference() { return paymentReference; }
    public BigDecimal getAmount() { return amount; }
    public LocalDate getPaymentDate() { return paymentDate; }
    public String getPaymentMethod() { return paymentMethod; }

    @Override public String getId() { return paymentId; }
    @Override public String getDisplayName() { return paymentReference + " (" + amount + ")"; }
    @Override public boolean isActive() { return true; }

    @Override
    public void validate() throws ValidationException {
        Validatable.text("Payment ID", paymentId, 3, 30);
        if (assessment == null) throw new ValidationException("Assessment reference is missing.");
        if (!"CONFIRMED".equals(assessment.getStatus())) throw new ValidationException("Payments require a CONFIRMED assessment (current: " + assessment.getStatus() + ").");
        Validatable.text("Payment reference", paymentReference, 5, 40);
        Validatable.moneyRange("Payment amount", amount, false);
        if (amount.signum() <= 0) throw new ValidationException("Payment amount must be greater than zero.");
        if (paymentDate == null) throw new ValidationException("Payment date is required.");
        if (paymentDate.isAfter(LocalDate.now())) throw new ValidationException("Payment date cannot be in the future.");
        if (paymentDate.isBefore(assessment.getAssessmentDate())) throw new ValidationException("Payment date cannot precede the assessment date.");
        Validatable.oneOf("Payment method", paymentMethod, "CASH", "BANK_TRANSFER", "MOBILE_MONEY", "CARD");
    }

    @Override
    public void printDetails() {
        System.out.println("=== TAX PAYMENT ===");
        System.out.println("  Payment ID     : " + paymentId);
        System.out.println("  Assessment     : " + assessment.getAssessmentId());
        System.out.println("  Reference      : " + paymentReference);
        System.out.println("  Amount         : " + amount);
        System.out.println("  Payment date   : " + paymentDate);
        System.out.println("  Method         : " + paymentMethod);
    }

    @Override public String getSummary() { return "[Payment] " + paymentId + " | ref " + paymentReference + " | " + amount + " | " + paymentDate + " | " + paymentMethod; }
}
