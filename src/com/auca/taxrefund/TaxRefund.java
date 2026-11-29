package com.auca.taxrefund;

import com.auca.abstracts.RegisteredTaxpayer;
import com.auca.exceptions.InvalidStatusTransitionException;
import com.auca.exceptions.UnauthorizedApprovalException;
import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import com.auca.revenueofficer.RevenueOfficer;
import com.auca.taxassessment.TaxAssessment;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Refund of an overpayment. Status: PENDING, APPROVED or REJECTED. */
public class TaxRefund implements Identifiable, Validatable {
    private String refundId;
    private RegisteredTaxpayer taxpayer;
    private TaxAssessment assessment;
    private BigDecimal requestedAmount;
    private LocalDate requestDate;
    private String status;
    private RevenueOfficer decidedBy;   // extra: officer who approved/rejected
    private LocalDate decisionDate;     // extra

    public TaxRefund(String refundId, RegisteredTaxpayer taxpayer, TaxAssessment assessment,
                     BigDecimal requestedAmount, LocalDate requestDate, String status) {
        this.refundId = refundId == null ? null : refundId.trim();
        this.taxpayer = taxpayer;
        this.assessment = assessment;
        this.requestedAmount = requestedAmount;
        this.requestDate = requestDate;
        this.status = status == null ? null : status.trim().toUpperCase();
    }

    public String getRefundId() { return refundId; }
    public RegisteredTaxpayer getTaxpayer() { return taxpayer; }
    public TaxAssessment getAssessment() { return assessment; }
    public BigDecimal getRequestedAmount() { return requestedAmount; }
    public LocalDate getRequestDate() { return requestDate; }
    public String getStatus() { return status; }
    public RevenueOfficer getDecidedBy() { return decidedBy; }

    /** Approve or reject a PENDING refund. Officer must be active and (for approval) have an adequate limit. */
    public void decide(RevenueOfficer officer, boolean approve, LocalDate date)
            throws UnauthorizedApprovalException, InvalidStatusTransitionException {
        if (!"PENDING".equals(status)) throw new InvalidStatusTransitionException("Refund " + refundId + " is " + status + ", only PENDING refunds can be decided.");
        if (officer == null || !officer.isActive()) throw new UnauthorizedApprovalException("The officer is not active and cannot decide refunds.");
        if (approve && !officer.canApprove(requestedAmount))
            throw new UnauthorizedApprovalException("Refund " + requestedAmount + " exceeds the officer's approval limit " + officer.getApprovalLimit() + ".");
        this.status = approve ? "APPROVED" : "REJECTED";
        this.decidedBy = officer;
        this.decisionDate = date;
    }

    @Override public String getId() { return refundId; }
    @Override public String getDisplayName() { return refundId + " (" + requestedAmount + ")"; }
    @Override public boolean isActive() { return "PENDING".equals(status) || "APPROVED".equals(status); }

    @Override
    public void validate() throws ValidationException {
        Validatable.text("Refund ID", refundId, 3, 30);
        if (taxpayer == null || assessment == null) throw new ValidationException("Taxpayer and assessment references are required.");
        if (assessment.getDeclaration().getObligation().getTaxpayer() != taxpayer)
            throw new ValidationException("The assessment does not belong to taxpayer " + taxpayer.getTin() + ".");
        Validatable.moneyRange("Requested amount", requestedAmount, false);
        if (requestedAmount.signum() <= 0) throw new ValidationException("Refund amount must be greater than zero.");
        if (requestDate == null) throw new ValidationException("Request date is required.");
        if (requestDate.isAfter(LocalDate.now())) throw new ValidationException("Request date cannot be in the future.");
        Validatable.oneOf("Refund status", status, "PENDING", "APPROVED", "REJECTED");
    }

    @Override
    public void printDetails() {
        System.out.println("=== TAX REFUND ===");
        System.out.println("  Refund ID      : " + refundId);
        System.out.println("  Taxpayer       : " + taxpayer.getDisplayName());
        System.out.println("  Assessment     : " + assessment.getAssessmentId());
        System.out.println("  Requested      : " + requestedAmount);
        System.out.println("  Request date   : " + requestDate);
        System.out.println("  Status         : " + status);
        if (decidedBy != null) System.out.println("  Decided by     : " + decidedBy.getStaffNumber() + " on " + decisionDate);
    }

    @Override public String getSummary() { return "[Refund] " + refundId + " | TIN " + taxpayer.getTin() + " | " + requestedAmount + " | " + status; }
}
