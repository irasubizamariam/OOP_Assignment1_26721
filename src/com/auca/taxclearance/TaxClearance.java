package com.auca.taxclearance;

import com.auca.abstracts.RegisteredTaxpayer;
import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import com.auca.revenueofficer.RevenueOfficer;
import java.time.LocalDate;

/** Tax-clearance decision. Status: PENDING, APPROVED or REJECTED. */
public class TaxClearance implements Identifiable, Validatable {
    private String clearanceId;
    private RegisteredTaxpayer taxpayer;
    private LocalDate requestDate;
    private LocalDate expiryDate;
    private String status;
    private RevenueOfficer approvedBy;

    public TaxClearance(String clearanceId, RegisteredTaxpayer taxpayer, LocalDate requestDate,
                        LocalDate expiryDate, String status, RevenueOfficer approvedBy) {
        this.clearanceId = clearanceId == null ? null : clearanceId.trim();
        this.taxpayer = taxpayer;
        this.requestDate = requestDate;
        this.expiryDate = expiryDate;
        this.status = status == null ? null : status.trim().toUpperCase();
        this.approvedBy = approvedBy;
    }

    public String getClearanceId() { return clearanceId; }
    public RegisteredTaxpayer getTaxpayer() { return taxpayer; }
    public LocalDate getRequestDate() { return requestDate; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public String getStatus() { return status; }
    public RevenueOfficer getApprovedBy() { return approvedBy; }

    /** A clearance is valid when APPROVED and not yet expired. */
    public boolean isValidNow() { return "APPROVED".equals(status) && !expiryDate.isBefore(LocalDate.now()); }

    @Override public String getId() { return clearanceId; }
    @Override public String getDisplayName() { return clearanceId + " for TIN " + taxpayer.getTin(); }
    @Override public boolean isActive() { return isValidNow(); }

    @Override
    public void validate() throws ValidationException {
        Validatable.text("Clearance ID", clearanceId, 3, 30);
        if (taxpayer == null) throw new ValidationException("Taxpayer reference is missing.");
        if (requestDate == null || expiryDate == null) throw new ValidationException("Request and expiry dates are required.");
        if (requestDate.isAfter(LocalDate.now())) throw new ValidationException("Request date cannot be in the future.");
        if (!expiryDate.isAfter(requestDate)) throw new ValidationException("Expiry date must be after the request date.");
        Validatable.oneOf("Clearance status", status, "PENDING", "APPROVED", "REJECTED");
        if (approvedBy == null) throw new ValidationException("An approving officer reference is required.");
        if (!approvedBy.isActive()) throw new ValidationException("The approving officer is not active.");
    }

    @Override
    public void printDetails() {
        System.out.println("=== TAX CLEARANCE ===");
        System.out.println("  Clearance ID   : " + clearanceId);
        System.out.println("  Taxpayer       : " + taxpayer.getDisplayName());
        System.out.println("  Request date   : " + requestDate);
        System.out.println("  Expiry date    : " + expiryDate);
        System.out.println("  Status         : " + status);
        System.out.println("  Approved by    : " + approvedBy.getDisplayName() + " [" + approvedBy.getStaffNumber() + "]");
    }

    @Override public String getSummary() { return "[Clearance] " + clearanceId + " | TIN " + taxpayer.getTin() + " | " + requestDate + " -> " + expiryDate + " | " + status; }
}
