package com.auca.revenueofficer;

import com.auca.abstracts.TaxParty;
import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Validatable;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Concrete party: a tax-administration employee who can approve refunds / clearances (12 fields). */
public class RevenueOfficer extends TaxParty {
    private String staffNumber;
    private String department;
    private String role;
    private LocalDate hireDate;
    private BigDecimal approvalLimit;
    private boolean active;

    public RevenueOfficer(String partyId, String firstName, String lastName, String email, String phoneNumber,
                          LocalDate dateOfBirth, String staffNumber, String department, String role,
                          LocalDate hireDate, BigDecimal approvalLimit, boolean active) {
        super(partyId, firstName, lastName, email, phoneNumber, dateOfBirth);
        this.staffNumber = staffNumber == null ? null : staffNumber.trim();
        this.department = department == null ? null : department.trim();
        this.role = role == null ? null : role.trim();
        this.hireDate = hireDate;
        this.approvalLimit = approvalLimit;
        this.active = active;
    }

    public String getStaffNumber() { return staffNumber; }
    public String getDepartment() { return department; }
    public String getRole() { return role; }
    public LocalDate getHireDate() { return hireDate; }
    public BigDecimal getApprovalLimit() { return approvalLimit; }
    public void setDepartment(String d) { this.department = d == null ? null : d.trim(); }
    public void setRole(String r) { this.role = r == null ? null : r.trim(); }
    public void setApprovalLimit(BigDecimal l) { this.approvalLimit = l; }
    public void setActive(boolean a) { this.active = a; }

    /** Business operation: can this officer approve the given amount? */
    public boolean canApprove(BigDecimal amount) { return active && approvalLimit != null && amount != null && amount.compareTo(approvalLimit) <= 0; }

    @Override public boolean isActive() { return active; }
    @Override public String getRoleDescription() { return "Revenue officer - " + role + " (" + department + "), limit " + approvalLimit; }
    @Override public String getDisplayName() { return "Officer " + super.getDisplayName(); }

    @Override
    public void validate() throws ValidationException {
        super.validate();
        Validatable.text("Staff number", staffNumber, 4, 20);
        Validatable.text("Department", department, 2, 60);
        Validatable.text("Role", role, 2, 40);
        if (hireDate == null) throw new ValidationException("Hire date is required.");
        if (hireDate.isAfter(LocalDate.now())) throw new ValidationException("Hire date cannot be in the future.");
        if (!hireDate.isAfter(getDateOfBirth())) throw new ValidationException("Hire date must be after the date of birth.");
        Validatable.moneyRange("Approval limit", approvalLimit, false);
    }

    @Override
    public void printDetails() {
        System.out.println("=== REVENUE OFFICER ===");
        super.printDetails();
        System.out.println("  Staff number   : " + staffNumber);
        System.out.println("  Department     : " + department);
        System.out.println("  Role           : " + role);
        System.out.println("  Hire date      : " + hireDate);
        System.out.println("  Approval limit : " + approvalLimit);
        System.out.println("  Active         : " + (active ? "YES" : "NO"));
    }

    @Override public String getSummary() { return "[Officer] " + staffNumber + " | " + super.getSummary() + " | limit " + approvalLimit + " | " + (active ? "ACTIVE" : "INACTIVE"); }
}
