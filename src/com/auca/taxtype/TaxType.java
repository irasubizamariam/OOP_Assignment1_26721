package com.auca.taxtype;

import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import java.math.BigDecimal;

/** A (fictional) tax type with a percentage rate. */
public class TaxType implements Identifiable, Validatable {
    private String taxTypeId;
    private String taxCode;
    private String taxName;
    private BigDecimal rate;
    private String filingFrequency;
    private boolean active;

    public TaxType(String taxTypeId, String taxCode, String taxName, BigDecimal rate, String filingFrequency) {
        this(taxTypeId, taxCode, taxName, rate, filingFrequency, true);   // constructor chaining
    }

    public TaxType(String taxTypeId, String taxCode, String taxName, BigDecimal rate, String filingFrequency, boolean active) {
        this.taxTypeId = taxTypeId == null ? null : taxTypeId.trim();
        this.taxCode = taxCode == null ? null : taxCode.trim();
        this.taxName = taxName == null ? null : taxName.trim();
        this.rate = rate;
        this.filingFrequency = filingFrequency == null ? null : filingFrequency.trim().toUpperCase();
        this.active = active;
    }

    public String getTaxTypeId() { return taxTypeId; }
    public String getTaxCode() { return taxCode; }
    public String getTaxName() { return taxName; }
    public BigDecimal getRate() { return rate; }
    public String getFilingFrequency() { return filingFrequency; }
    public void setTaxName(String n) { this.taxName = n == null ? null : n.trim(); }
    public void setRate(BigDecimal r) { this.rate = r; }
    public void setFilingFrequency(String f) { this.filingFrequency = f == null ? null : f.trim().toUpperCase(); }
    public void setActive(boolean a) { this.active = a; }

    @Override public String getId() { return taxTypeId; }
    @Override public String getDisplayName() { return taxCode + " - " + taxName; }
    @Override public boolean isActive() { return active; }

    @Override
    public void validate() throws ValidationException {
        Validatable.text("Tax type ID", taxTypeId, 3, 30);
        Validatable.code("Tax code", taxCode, 2, 12);
        Validatable.text("Tax name", taxName, 2, 80);
        if (rate == null) throw new ValidationException("Rate is required.");
        Validatable.moneyRange("Rate", rate, false);
        if (rate.compareTo(new BigDecimal("100")) > 0) throw new ValidationException("Rate must be between 0 and 100 inclusive.");
        Validatable.oneOf("Filing frequency", filingFrequency, "MONTHLY", "QUARTERLY", "ANNUAL");
    }

    @Override
    public void printDetails() {
        System.out.println("=== TAX TYPE ===");
        System.out.println("  Tax type ID    : " + taxTypeId);
        System.out.println("  Tax code       : " + taxCode);
        System.out.println("  Tax name       : " + taxName);
        System.out.println("  Rate (%)       : " + rate);
        System.out.println("  Frequency      : " + filingFrequency);
        System.out.println("  Active         : " + (active ? "YES" : "NO"));
    }

    @Override public String getSummary() { return "[TaxType] " + taxCode + " | " + taxName + " | " + rate + "% | " + filingFrequency + " | " + (active ? "ACTIVE" : "INACTIVE"); }
}
