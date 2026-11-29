package com.auca.abstracts;

import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import java.time.LocalDate;

/** Abstract level 1: any person that takes part in the tax system (taxpayer or officer). */
public abstract class TaxParty implements Identifiable, Validatable {
    private String partyId;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private LocalDate dateOfBirth;

    protected TaxParty(String partyId, String firstName, String lastName, String email, String phoneNumber, LocalDate dateOfBirth) {
        this.partyId = partyId == null ? null : partyId.trim();
        this.firstName = firstName == null ? null : firstName.trim();
        this.lastName = lastName == null ? null : lastName.trim();
        this.email = email == null ? null : email.trim();
        this.phoneNumber = phoneNumber == null ? null : phoneNumber.trim();
        this.dateOfBirth = dateOfBirth;
    }

    /** Domain extension (abstract-class level): short description of the party's role, overridden polymorphically. */
    public abstract String getRoleDescription();

    public String getPartyId() { return partyId; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setEmail(String email) { this.email = email == null ? null : email.trim(); }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber == null ? null : phoneNumber.trim(); }

    @Override public String getId() { return partyId; }
    @Override public String getDisplayName() { return firstName + " " + lastName; }
    @Override public boolean isActive() { return true; }

    @Override
    public void validate() throws ValidationException {
        Validatable.text("Party ID", partyId, 4, 30);
        Validatable.text("First name", firstName, 2, 60);
        Validatable.text("Last name", lastName, 2, 60);
        Validatable.email(email);
        Validatable.phone(phoneNumber);
        if (dateOfBirth == null || !dateOfBirth.isBefore(LocalDate.now()))
            throw new ValidationException("Date of birth must be a past date.");
    }

    @Override
    public void printDetails() {
        System.out.println("  Party ID       : " + partyId);
        System.out.println("  First name     : " + firstName);
        System.out.println("  Last name      : " + lastName);
        System.out.println("  Email          : " + email);
        System.out.println("  Phone          : " + phoneNumber);
        System.out.println("  Date of birth  : " + dateOfBirth);
    }

    @Override
    public String getSummary() { return partyId + " | " + getDisplayName() + " | " + email; }
}
