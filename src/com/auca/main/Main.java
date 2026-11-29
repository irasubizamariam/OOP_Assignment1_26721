package com.auca.main;

import com.auca.abstracts.RegisteredTaxpayer;
import com.auca.abstracts.TaxParty;
import com.auca.corporatetaxpayer.CorporateTaxpayer;
import com.auca.exceptions.DuplicateRecordException;
import com.auca.exceptions.InvalidStatusTransitionException;
import com.auca.exceptions.InvalidTaxCalculationException;
import com.auca.exceptions.InvalidTaxPeriodException;
import com.auca.exceptions.OverpaymentException;
import com.auca.exceptions.PrerequisiteMissingException;
import com.auca.exceptions.RecordNotFoundException;
import com.auca.exceptions.UnauthorizedApprovalException;
import com.auca.exceptions.ValidationException;
import com.auca.individualtaxpayer.IndividualTaxpayer;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import com.auca.penalty.Penalty;
import com.auca.revenueofficer.RevenueOfficer;
import com.auca.taxassessment.TaxAssessment;
import com.auca.taxclearance.TaxClearance;
import com.auca.taxdeclaration.TaxDeclaration;
import com.auca.taxobligation.TaxObligation;
import com.auca.taxpayment.TaxPayment;
import com.auca.taxrefund.TaxRefund;
import com.auca.taxtype.TaxType;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Scanner;

/**
 * Tax Administration Management System (TAMS) - teaching simulation only.
 * All rates, deadlines and amounts are fictional and are NOT official tax law.
 * Storage = fixed-size typed arrays + counters (no collection framework).
 */
public class Main {

    /** The single shared Scanner. Only nextLine() is ever used. */
    private static final Scanner SC = new Scanner(System.in);

    // ------------------------------------------------------------ array storage
    private static final IndividualTaxpayer[] INDIVIDUALS = new IndividualTaxpayer[100];
    private static final CorporateTaxpayer[] CORPORATES = new CorporateTaxpayer[100];
    private static final RevenueOfficer[] OFFICERS = new RevenueOfficer[50];
    private static final TaxType[] TAXTYPES = new TaxType[50];
    private static final TaxObligation[] OBLIGATIONS = new TaxObligation[200];
    private static final TaxDeclaration[] DECLARATIONS = new TaxDeclaration[200];
    private static final TaxAssessment[] ASSESSMENTS = new TaxAssessment[200];
    private static final TaxPayment[] PAYMENTS = new TaxPayment[300];
    private static final Penalty[] PENALTIES = new Penalty[200];
    private static final TaxRefund[] REFUNDS = new TaxRefund[100];
    private static final TaxClearance[] CLEARANCES = new TaxClearance[100];
    private static int nInd, nCorp, nOff, nTax, nObl, nDecl, nAss, nPay, nPen, nRef, nClr;

    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2);

    // ============================================================ small helpers
    private static void p(String s) { System.out.println(s); }

    /** Reads one line. If the input stream ends, the program stops cleanly. */
    private static String ask(String prompt) {
        System.out.print(prompt);
        if (!SC.hasNextLine()) {
            System.out.println();
            System.out.println("Input closed. Goodbye.");
            System.exit(0);
        }
        return SC.nextLine();
    }

    private static String m(BigDecimal b) { return b.setScale(2, RoundingMode.HALF_UP).toPlainString(); }

    private static void full(String what) {
        p("  !! Capacity reached for " + what + ". Existing data is untouched; no new record can be added.");
    }

    // ============================================================ lookups (loops over occupied entries)
    private static RegisteredTaxpayer findTaxpayer(String tin) {
        for (int i = 0; i < nInd; i++) if (INDIVIDUALS[i].getTin().equals(tin)) return INDIVIDUALS[i];
        for (int i = 0; i < nCorp; i++) if (CORPORATES[i].getTin().equals(tin)) return CORPORATES[i];
        return null;
    }
    private static boolean partyIdExists(String id) {
        for (int i = 0; i < nInd; i++) if (INDIVIDUALS[i].getPartyId().equalsIgnoreCase(id)) return true;
        for (int i = 0; i < nCorp; i++) if (CORPORATES[i].getPartyId().equalsIgnoreCase(id)) return true;
        for (int i = 0; i < nOff; i++) if (OFFICERS[i].getPartyId().equalsIgnoreCase(id)) return true;
        return false;
    }
    private static boolean nationalIdTaken(String nid) {
        for (int i = 0; i < nInd; i++) if (INDIVIDUALS[i].getNationalId().equals(nid)) return true;
        return false;
    }
    private static boolean companyNoTaken(String no) {
        for (int i = 0; i < nCorp; i++) if (CORPORATES[i].getCompanyRegistrationNo().equals(no)) return true;
        return false;
    }
    private static boolean staffNoTaken(String no) {
        for (int i = 0; i < nOff; i++) if (OFFICERS[i].getStaffNumber().equalsIgnoreCase(no)) return true;
        return false;
    }
    private static RevenueOfficer findOfficer(String staffNo) {
        for (int i = 0; i < nOff; i++) if (OFFICERS[i].getStaffNumber().equalsIgnoreCase(staffNo)) return OFFICERS[i];
        return null;
    }
    private static TaxType findTaxType(String code) {
        for (int i = 0; i < nTax; i++) if (TAXTYPES[i].getTaxCode().equalsIgnoreCase(code)) return TAXTYPES[i];
        return null;
    }
    private static TaxObligation findObligation(String id) {
        for (int i = 0; i < nObl; i++) if (OBLIGATIONS[i].getObligationId().equalsIgnoreCase(id)) return OBLIGATIONS[i];
        return null;
    }
    private static TaxDeclaration findDeclaration(String id) {
        for (int i = 0; i < nDecl; i++) if (DECLARATIONS[i].getDeclarationId().equalsIgnoreCase(id)) return DECLARATIONS[i];
        return null;
    }
    private static TaxAssessment findAssessment(String id) {
        for (int i = 0; i < nAss; i++) if (ASSESSMENTS[i].getAssessmentId().equalsIgnoreCase(id)) return ASSESSMENTS[i];
        return null;
    }
    private static TaxRefund findRefund(String id) {
        for (int i = 0; i < nRef; i++) if (REFUNDS[i].getRefundId().equalsIgnoreCase(id)) return REFUNDS[i];
        return null;
    }
    private static TaxDeclaration activeDeclarationFor(TaxObligation o) {
        for (int i = 0; i < nDecl; i++) if (DECLARATIONS[i].getObligation() == o && DECLARATIONS[i].isActive()) return DECLARATIONS[i];
        return null;
    }
    private static TaxAssessment activeAssessmentFor(TaxDeclaration d) {
        for (int i = 0; i < nAss; i++) if (ASSESSMENTS[i].getDeclaration() == d && ASSESSMENTS[i].isActive()) return ASSESSMENTS[i];
        return null;
    }

    // ---- id uniqueness by record kind
    private static final int K_TAXTYPE = 1, K_OBL = 2, K_DECL = 3, K_ASS = 4, K_PAY = 5, K_PEN = 6, K_REF = 7, K_CLR = 8;

    private static boolean idTaken(int kind, String id) {
        switch (kind) {
            case K_TAXTYPE: for (int i = 0; i < nTax; i++) if (TAXTYPES[i].getTaxTypeId().equalsIgnoreCase(id)) return true; return false;
            case K_OBL: return findObligation(id) != null;
            case K_DECL: return findDeclaration(id) != null;
            case K_ASS: return findAssessment(id) != null;
            case K_PAY: for (int i = 0; i < nPay; i++) if (PAYMENTS[i].getPaymentId().equalsIgnoreCase(id)) return true; return false;
            case K_PEN: for (int i = 0; i < nPen; i++) if (PENALTIES[i].getPenaltyId().equalsIgnoreCase(id)) return true; return false;
            case K_REF: return findRefund(id) != null;
            case K_CLR: for (int i = 0; i < nClr; i++) if (CLEARANCES[i].getClearanceId().equalsIgnoreCase(id)) return true; return false;
            default: return false;
        }
    }

    private static String newId(String label, String v, int kind) throws ValidationException {
        String s = Validatable.text(label, v, 3, 30);
        if (idTaken(kind, s)) throw new DuplicateRecordException(label + " '" + s + "' already exists. Use a different one.");
        return s;
    }

    // ---- reference resolvers: unknown IDs are never accepted
    private static RegisteredTaxpayer requireTaxpayer(String tin) throws ValidationException {
        String t = Validatable.digits("Taxpayer TIN", tin, 9);
        RegisteredTaxpayer r = findTaxpayer(t);
        if (r == null) throw new PrerequisiteMissingException("No taxpayer is registered with TIN " + t + ".", "TAXPAYER");
        return r;
    }
    private static RegisteredTaxpayer requireActiveTaxpayer(String tin) throws ValidationException {
        RegisteredTaxpayer r = requireTaxpayer(tin);
        if (!r.isActive()) throw new ValidationException("Taxpayer " + r.getTin() + " is " + r.getTaxpayerStatus() + ", not ACTIVE.");
        return r;
    }
    private static RevenueOfficer requireOfficer(String staffNo) throws ValidationException {
        String s = Validatable.text("Officer staff number", staffNo, 4, 20);
        RevenueOfficer o = findOfficer(s);
        if (o == null) throw new PrerequisiteMissingException("No revenue officer with staff number " + s + ".", "OFFICER");
        return o;
    }
    private static TaxType requireActiveTaxType(String code) throws ValidationException {
        String c = Validatable.text("Tax code", code, 2, 12);
        TaxType t = findTaxType(c);
        if (t == null) throw new PrerequisiteMissingException("No tax type with code " + c.toUpperCase() + ".", "TAXTYPE");
        if (!t.isActive()) throw new ValidationException("Tax type " + t.getTaxCode() + " is not active.");
        return t;
    }
    private static TaxObligation requireObligation(String id) throws ValidationException {
        String s = Validatable.text("Obligation ID", id, 3, 30);
        TaxObligation o = findObligation(s);
        if (o == null) throw new PrerequisiteMissingException("No obligation with ID " + s + ".", "OBLIGATION");
        return o;
    }
    private static TaxDeclaration requireDeclaration(String id) throws ValidationException {
        String s = Validatable.text("Declaration ID", id, 3, 30);
        TaxDeclaration d = findDeclaration(s);
        if (d == null) throw new PrerequisiteMissingException("No declaration with ID " + s + ".", "DECLARATION");
        return d;
    }
    private static TaxAssessment requireAssessment(String id) throws ValidationException {
        String s = Validatable.text("Assessment ID", id, 3, 30);
        TaxAssessment a = findAssessment(s);
        if (a == null) throw new PrerequisiteMissingException("No assessment with ID " + s + ".", "ASSESSMENT");
        return a;
    }
    private static TaxRefund requireRefund(String id) throws ValidationException {
        String s = Validatable.text("Refund ID", id, 3, 30);
        TaxRefund r = findRefund(s);
        if (r == null) throw new RecordNotFoundException("No refund request with ID " + s + ".");
        return r;
    }

    // ============================================================ money rules
    private static BigDecimal penaltiesFor(TaxObligation o) {
        BigDecimal s = ZERO;
        for (int i = 0; i < nPen; i++) if (PENALTIES[i].getObligation() == o) s = s.add(PENALTIES[i].getPenaltyAmount());
        return s;
    }
    private static BigDecimal paidFor(TaxAssessment a) {
        BigDecimal s = ZERO;
        for (int i = 0; i < nPay; i++) if (PAYMENTS[i].getAssessment() == a) s = s.add(PAYMENTS[i].getAmount());
        return s;
    }
    private static BigDecimal refundedFor(TaxAssessment a) {
        BigDecimal s = ZERO;
        for (int i = 0; i < nRef; i++) if (REFUNDS[i].getAssessment() == a && "APPROVED".equals(REFUNDS[i].getStatus())) s = s.add(REFUNDS[i].getRequestedAmount());
        return s;
    }
    /** assessment total + applicable penalties */
    private static BigDecimal liability(TaxAssessment a) { return a.getTotal().add(penaltiesFor(a.getDeclaration().getObligation())); }
    /** balance = total + penalties - confirmed payments (+ refunds already paid back). Negative = overpayment. */
    private static BigDecimal balance(TaxAssessment a) { return liability(a).subtract(paidFor(a)).add(refundedFor(a)); }
    private static BigDecimal outstanding(TaxAssessment a) { return balance(a).max(ZERO); }
    private static BigDecimal overpayment(TaxAssessment a) { return balance(a).negate().max(ZERO); }

    // ============================================================ FORM ENGINE
    private interface Checker { String check(String raw) throws ValidationException; }
    private interface Calc { void run(boolean show) throws ValidationException; }
    private interface Commit { void run() throws ValidationException; }

    private static final int NEXT = 1, BACK = 2, CANCEL = 3, DONE = 4;

    private static class Field {
        final int step;
        final String label, type, hint, prereq;
        final Checker checker;
        final boolean auto;
        String value;   // null until a valid value has been accepted
        Field(int step, String label, String type, String hint, String prereq, Checker checker, boolean auto) {
            this.step = step; this.label = label; this.type = type; this.hint = hint;
            this.prereq = prereq; this.checker = checker; this.auto = auto;
        }
    }

    private static class Form {
        final String title;
        final String[] stepNames;     // 4 names, step 4 = review
        final Field[] f = new Field[24];
        int n = 0;
        boolean compact = false;      // update forms: skip empty steps
        Calc calc;                    // step-3 validation / calculations (also re-run before save)
        Commit commit;                // the only place data is stored

        Form(String title, String[] stepNames) { this.title = title; this.stepNames = stepNames; }

        int add(int step, String label, String type, String hint, Checker c) { f[n] = new Field(step, label, type, hint, null, c, false); return n++; }
        int addRef(int step, String label, String type, String hint, String prereq, Checker c) { f[n] = new Field(step, label, type, hint, prereq, c, false); return n++; }
        int addAuto(int step, String label, String type, String hint) { f[n] = new Field(step, label, type, hint, null, null, true); return n++; }
        String v(int i) { return f[i].value; }
        void set(int i, String s) { f[i].value = s; }
        LocalDate d(int i) { return LocalDate.parse(f[i].value); }
        BigDecimal b(int i) { return new BigDecimal(f[i].value); }
        boolean hasStep(int s) { for (int i = 0; i < n; i++) if (f[i].step == s) return true; return false; }
    }

    /** Runs a four-step form. Returns true only if the record was saved. Nothing is stored before SAVE. */
    private static boolean runForm(Form fm) {
        int[] order = new int[4];
        int cnt = 0;
        for (int s = 1; s <= 3; s++) if (!fm.compact || fm.hasStep(s)) order[cnt++] = s;
        order[cnt++] = 4;
        int pos = 0;
        while (true) {
            int step = order[pos];
            int r = (step == 4) ? reviewStep(fm, pos + 1, cnt) : fillStep(fm, step, pos + 1, cnt, pos == cnt - 2);
            if (r == CANCEL) { p("\n  Form cancelled. Nothing was saved, no balance or status changed.\n"); return false; }
            if (r == DONE) return true;
            if (r == BACK) { if (pos == 0) p("  (already at the first step)"); else pos--; }
            else if (r == NEXT && pos < cnt - 1) pos++;
        }
    }

    private static void header(Form fm, int step, int pos, int total) {
        p("");
        p("+------------------ " + fm.title + " ------------------+");
        p("| STEP " + pos + " OF " + total + " - " + fm.stepNames[step - 1]);
        p("+------------------------------------------------------------+");
    }

    private static String fieldLine(Form fm, int i) {
        Field fl = fm.f[i];
        String info = fl.type + (fl.hint.isEmpty() ? "" : ", " + fl.hint);
        String val = fl.value != null ? fl.value : (fl.auto ? "(calculated automatically)" : "(not set)");
        return String.format("| %02d %-24s [%s] : %s", i + 1, fl.label, info, val);
    }

    /** Runs calc; returns an error message or null. Never lets a runtime exception escape. */
    private static String runCalc(Form fm, boolean show) {
        if (fm.calc == null) return null;
        try {
            fm.calc.run(show);
            return null;
        } catch (ValidationException e) {
            return e.getMessage();
        } catch (RuntimeException e) {
            return "Some fields are missing or inconsistent (" + e.getClass().getSimpleName() + "). Complete all fields.";
        }
    }

    private static int fillStep(Form fm, int step, int pos, int total, boolean last) {
        while (true) {
            header(fm, step, pos, total);
            for (int i = 0; i < fm.n; i++) {
                Field fl = fm.f[i];
                if (fl.step != step || fl.auto || fl.value != null) continue;
                int r = promptField(fm, i);
                if (r != NEXT) return r;
            }
            String err = null;
            if (last) err = runCalc(fm, false);   // quiet pass fills automatic fields
            for (int i = 0; i < fm.n; i++) if (fm.f[i].step == step) p(fieldLine(fm, i));
            if (last) {
                p("| --- validation / calculations ---");
                err = runCalc(fm, true);
                if (err != null) p("|  !! " + err);
            }
            String in = ask("NEXT / BACK / CANCEL / or a field number to edit : ").trim().toUpperCase();
            if (in.equals("NEXT") || in.equals("N")) {
                if (err != null) { p("  Fix the problem first (edit a field number or go BACK)."); continue; }
                return NEXT;
            }
            if (in.equals("BACK") || in.equals("B")) return BACK;
            if (in.equals("CANCEL")) return CANCEL;
            int idx = parseFieldNumber(fm, in);
            if (idx >= 0) {
                int r = promptField(fm, idx);
                if (r != NEXT) return r;
            } else {
                p("  Unknown option. Type NEXT, BACK, CANCEL or a field number.");
            }
        }
    }

    private static int parseFieldNumber(Form fm, String in) {
        try {
            int k = Integer.parseInt(in.trim());
            if (k >= 1 && k <= fm.n && !fm.f[k - 1].auto) return k - 1;
            if (k >= 1 && k <= fm.n) p("  Field " + k + " is calculated automatically and cannot be edited.");
            return -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** Prompts one field until it is valid (re-prompts ONLY this field). BACK/CANCEL are navigation words. */
    private static int promptField(Form fm, int i) {
        Field fl = fm.f[i];
        String info = fl.type + (fl.hint.isEmpty() ? "" : ", " + fl.hint);
        while (true) {
            String cur = fl.value == null ? "" : " (current: " + fl.value + ")";
            String in = ask(String.format("  %02d %s [%s]%s : ", i + 1, fl.label, info, cur));
            String u = in.trim().toUpperCase();
            if (u.equals("BACK")) return BACK;
            if (u.equals("CANCEL")) return CANCEL;
            try {
                fl.value = fl.checker.check(in);
                return NEXT;
            } catch (PrerequisiteMissingException e) {
                p("  !! " + e.getMessage());
                p("  [1] Register prerequisite now   [0] Cancel this form");
                String c = ask("  Choose : ").trim();
                if (c.equals("1")) registerPrerequisite(e.getPrerequisite());
                else if (c.equals("0")) return CANCEL;
                else p("  Unknown option - please enter the value again.");
            } catch (ValidationException e) {
                p("  !! " + e.getMessage());
            }
        }
    }

    private static int reviewStep(Form fm, int pos, int total) {
        while (true) {
            String err = runCalc(fm, false);
            header(fm, 4, pos, total);
            for (int i = 0; i < fm.n; i++) p(fieldLine(fm, i));
            p("+------------------------------------------------------------+");
            if (err != null) p("  !! Cannot save yet: " + err);
            p("  [1] SAVE   [2] EDIT FIELD   [3] BACK   [0] CANCEL");
            String c = ask("Choose : ").trim();
            if (c.equals("1")) {
                if (err != null) continue;
                try {
                    fm.commit.run();
                    p("\n  SAVED successfully.\n");
                    return DONE;
                } catch (ValidationException e) {
                    p("  !! Save refused: " + e.getMessage() + " (nothing was saved).");
                } catch (RuntimeException e) {
                    p("  !! Save refused because of inconsistent data (" + e.getClass().getSimpleName() + "). Nothing was saved.");
                }
            } else if (c.equals("2")) {
                String num = ask("  Field number to edit : ").trim();
                int idx = parseFieldNumber(fm, num);
                if (idx < 0) { p("  Invalid field number."); continue; }
                int r = promptField(fm, idx);
                if (r == CANCEL) return CANCEL;
                if (r == BACK) return BACK;
            } else if (c.equals("3")) {
                return BACK;
            } else if (c.equals("0")) {
                return CANCEL;
            } else {
                p("  Unknown option.");
            }
        }
    }

    private static void registerPrerequisite(String code) {
        p("\n  --- Registering prerequisite (your entered values are kept) ---");
        switch (code) {
            case "TAXPAYER": {
                String c = ask("  [1] Individual taxpayer  [2] Corporate taxpayer : ").trim();
                if (c.equals("1")) registerIndividual(); else if (c.equals("2")) registerCorporate(); else p("  Unknown option.");
                break;
            }
            case "OFFICER": registerOfficer(); break;
            case "TAXTYPE": registerTaxType(); break;
            case "OBLIGATION": createObligation(); break;
            case "DECLARATION": fileDeclaration(); break;
            case "ASSESSMENT": assessDeclaration(); break;
            default: p("  Unknown prerequisite.");
        }
        p("  --- Back to the original form ---");
    }

    // ============================================================ SHARED FIELD GROUPS
    private static void partyFields(Form f) {
        f.add(1, "Party ID", "String, unique", "4-30 chars", v -> {
            String s = Validatable.text("Party ID", v, 4, 30);
            if (partyIdExists(s)) throw new DuplicateRecordException("Party ID '" + s + "' already exists.");
            return s;
        });
        f.add(1, "First name", "String", "2-60", v -> Validatable.text("First name", v, 2, 60));
        f.add(1, "Last name", "String", "2-60", v -> Validatable.text("Last name", v, 2, 60));
        f.add(1, "Email", "String", "valid email, max 120", Validatable::email);
        f.add(1, "Phone number", "String", "10-15 digits, optional +", Validatable::phone);
        f.add(1, "Date of birth", "LocalDate", "YYYY-MM-DD", v -> Validatable.pastDate("Date of birth", v).toString());
    }

    private static void taxpayerFields(Form f) {
        f.add(2, "TIN", "String, unique", "exactly 9 digits", v -> {
            String s = Validatable.digits("TIN", v, 9);
            RegisteredTaxpayer other = findTaxpayer(s);
            if (other != null) throw new DuplicateRecordException("TIN " + s + " is already used by " + other.getClass().getSimpleName() + " " + other.getPartyId() + ".");
            return s;
        });
        f.add(2, "Registration date", "LocalDate", "YYYY-MM-DD, not future", v -> Validatable.pastDate("Registration date", v).toString());
        f.add(2, "Taxpayer status", "String", "ACTIVE/INACTIVE/SUSPENDED", v -> Validatable.oneOf("Taxpayer status", v, "ACTIVE", "INACTIVE", "SUSPENDED"));
        f.add(2, "District", "String", "2-60", v -> Validatable.text("District", v, 2, 60));
        f.add(2, "Sector", "String", "2-60", v -> Validatable.text("Sector", v, 2, 60));
        f.add(2, "Tax office", "String", "2-60", v -> Validatable.text("Tax office", v, 2, 60));
    }

    private static String[] STEPS4(String s1, String s2, String s3) { return new String[]{s1, s2, s3, "REVIEW AND SAVE"}; }

    // ============================================================ 1 INDIVIDUAL
    private static IndividualTaxpayer buildIndividual(Form f) {
        return new IndividualTaxpayer(f.v(0), f.v(1), f.v(2), f.v(3), f.v(4), f.d(5), f.v(6), f.d(7), f.v(8), f.v(9), f.v(10), f.v(11),
                f.v(12), f.v(13), f.v(14), f.d(15), f.b(16), "YES".equals(f.v(17)));
    }

    private static void verifyIndividual(IndividualTaxpayer t) throws ValidationException {
        t.validate();
        if (partyIdExists(t.getPartyId())) throw new DuplicateRecordException("Party ID '" + t.getPartyId() + "' already exists.");
        if (findTaxpayer(t.getTin()) != null) throw new DuplicateRecordException("TIN " + t.getTin() + " is already registered.");
        if (nationalIdTaken(t.getNationalId())) throw new DuplicateRecordException("National ID " + t.getNationalId() + " is already registered.");
    }

    private static void registerIndividual() {
        if (nInd >= INDIVIDUALS.length) { full("individual taxpayers"); return; }
        Form f = new Form("REGISTER INDIVIDUAL TAXPAYER", STEPS4("PERSONAL DETAILS", "TAX REGISTRATION", "NATIONAL ID AND BUSINESS"));
        partyFields(f);
        taxpayerFields(f);
        f.add(3, "National ID", "String, unique", "exactly 16 digits", v -> {
            String s = Validatable.digits("National ID", v, 16);
            if (nationalIdTaken(s)) throw new DuplicateRecordException("National ID " + s + " is already registered.");
            return s;
        });
        f.add(3, "Occupation", "String", "2-60", v -> Validatable.text("Occupation", v, 2, 60));
        f.add(3, "Business name", "String", "2-120 (N/A if none)", v -> Validatable.text("Business name", v, 2, 120));
        f.add(3, "Business start date", "LocalDate", "YYYY-MM-DD, before registration", v -> Validatable.pastDate("Business start date", v).toString());
        f.add(3, "Annual turnover", "BigDecimal", "0 - 999999999999.99, 2 dp", v -> Validatable.money("Annual turnover", v, false).toPlainString());
        f.add(3, "Resident", "boolean", "YES / NO", v -> Validatable.yesNo("Resident", v));
        f.calc = show -> {
            IndividualTaxpayer t = buildIndividual(f);
            verifyIndividual(t);
            if (show) p("|  OK: all 18 fields valid; TIN, National ID and Party ID are unique.");
        };
        f.commit = () -> {
            IndividualTaxpayer t = buildIndividual(f);
            verifyIndividual(t);
            if (nInd >= INDIVIDUALS.length) throw new ValidationException("Capacity reached for individual taxpayers.");
            INDIVIDUALS[nInd++] = t;
        };
        runForm(f);
    }

    // ============================================================ 2 CORPORATE
    private static CorporateTaxpayer buildCorporate(Form f) {
        return new CorporateTaxpayer(f.v(0), f.v(1), f.v(2), f.v(3), f.v(4), f.d(5), f.v(6), f.d(7), f.v(8), f.v(9), f.v(10), f.v(11),
                f.v(12), f.v(13), f.d(14), f.v(15), f.v(16), f.b(17));
    }

    private static void verifyCorporate(CorporateTaxpayer t) throws ValidationException {
        t.validate();
        if (partyIdExists(t.getPartyId())) throw new DuplicateRecordException("Party ID '" + t.getPartyId() + "' already exists.");
        if (findTaxpayer(t.getTin()) != null) throw new DuplicateRecordException("TIN " + t.getTin() + " is already registered.");
        if (companyNoTaken(t.getCompanyRegistrationNo())) throw new DuplicateRecordException("Company number " + t.getCompanyRegistrationNo() + " is already registered.");
    }

    private static void registerCorporate() {
        if (nCorp >= CORPORATES.length) { full("corporate taxpayers"); return; }
        Form f = new Form("REGISTER CORPORATE TAXPAYER", STEPS4("CONTACT PERSON DETAILS", "TAX REGISTRATION", "COMPANY DETAILS"));
        partyFields(f);
        taxpayerFields(f);
        f.add(3, "Company reg. number", "String, unique", "5-30 UPPERCASE letters/digits/-", v -> {
            String s = Validatable.code("Company registration number", v, 5, 30);
            if (companyNoTaken(s)) throw new DuplicateRecordException("Company number " + s + " is already registered.");
            return s;
        });
        f.add(3, "Legal name", "String", "3-120", v -> Validatable.text("Legal name", v, 3, 120));
        f.add(3, "Incorporation date", "LocalDate", "YYYY-MM-DD, before registration", v -> Validatable.pastDate("Incorporation date", v).toString());
        f.add(3, "Business sector", "String", "2-60", v -> Validatable.text("Business sector", v, 2, 60));
        f.add(3, "Authorized representative", "String", "2-120", v -> Validatable.text("Authorized representative", v, 2, 120));
        f.add(3, "Annual turnover", "BigDecimal", "0 - 999999999999.99, 2 dp", v -> Validatable.money("Annual turnover", v, false).toPlainString());
        f.calc = show -> {
            CorporateTaxpayer t = buildCorporate(f);
            verifyCorporate(t);
            if (show) p("|  OK: all 18 fields valid; TIN, company number and Party ID are unique.");
        };
        f.commit = () -> {
            CorporateTaxpayer t = buildCorporate(f);
            verifyCorporate(t);
            if (nCorp >= CORPORATES.length) throw new ValidationException("Capacity reached for corporate taxpayers.");
            CORPORATES[nCorp++] = t;
        };
        runForm(f);
    }

    // ============================================================ 3 OFFICER
    private static RevenueOfficer buildOfficer(Form f) {
        return new RevenueOfficer(f.v(0), f.v(1), f.v(2), f.v(3), f.v(4), f.d(5), f.v(6), f.v(7), f.v(8), f.d(9), f.b(10), "YES".equals(f.v(11)));
    }

    private static void verifyOfficer(RevenueOfficer o) throws ValidationException {
        o.validate();
        if (partyIdExists(o.getPartyId())) throw new DuplicateRecordException("Party ID '" + o.getPartyId() + "' already exists.");
        if (staffNoTaken(o.getStaffNumber())) throw new DuplicateRecordException("Staff number " + o.getStaffNumber() + " already exists.");
    }

    private static void registerOfficer() {
        if (nOff >= OFFICERS.length) { full("revenue officers"); return; }
        Form f = new Form("REGISTER REVENUE OFFICER", STEPS4("PERSONAL DETAILS", "STAFF DETAILS", "AUTHORITY"));
        partyFields(f);
        f.add(2, "Staff number", "String, unique", "4-20 chars", v -> {
            String s = Validatable.text("Staff number", v, 4, 20);
            if (staffNoTaken(s)) throw new DuplicateRecordException("Staff number " + s + " already exists.");
            return s;
        });
        f.add(2, "Department", "String", "2-60", v -> Validatable.text("Department", v, 2, 60));
        f.add(2, "Role", "String", "2-40", v -> Validatable.text("Role", v, 2, 40));
        f.add(3, "Hire date", "LocalDate", "YYYY-MM-DD, not future", v -> Validatable.pastDate("Hire date", v).toString());
        f.add(3, "Approval limit", "BigDecimal", "0 - 999999999999.99, 2 dp", v -> Validatable.money("Approval limit", v, false).toPlainString());
        f.add(3, "Active", "boolean", "YES / NO", v -> Validatable.yesNo("Active", v));
        f.calc = show -> {
            RevenueOfficer o = buildOfficer(f);
            verifyOfficer(o);
            if (show) p("|  OK: all 12 fields valid; staff number and Party ID are unique.");
        };
        f.commit = () -> {
            RevenueOfficer o = buildOfficer(f);
            verifyOfficer(o);
            if (nOff >= OFFICERS.length) throw new ValidationException("Capacity reached for revenue officers.");
            OFFICERS[nOff++] = o;
        };
        runForm(f);
    }

    // ============================================================ 4 TAX TYPE
    private static TaxType buildTaxType(Form f) {
        return new TaxType(f.v(0), f.v(1), f.v(2), f.b(3), f.v(4), "YES".equals(f.v(5)));
    }

    private static void verifyTaxType(TaxType t) throws ValidationException {
        t.validate();
        if (idTaken(K_TAXTYPE, t.getTaxTypeId())) throw new DuplicateRecordException("Tax type ID '" + t.getTaxTypeId() + "' already exists.");
        if (findTaxType(t.getTaxCode()) != null) throw new DuplicateRecordException("Tax code '" + t.getTaxCode() + "' already exists.");
    }

    private static void registerTaxType() {
        if (nTax >= TAXTYPES.length) { full("tax types"); return; }
        Form f = new Form("REGISTER TAX TYPE (fictional)", STEPS4("IDENTIFICATION", "TAX DETAILS", "FILING RULES"));
        f.add(1, "Tax type ID", "String, unique", "3-30 chars", v -> newId("Tax type ID", v, K_TAXTYPE));
        f.add(1, "Tax code", "String, unique", "2-12 UPPERCASE letters/digits/-", v -> {
            String s = Validatable.code("Tax code", v, 2, 12);
            if (findTaxType(s) != null) throw new DuplicateRecordException("Tax code '" + s + "' already exists.");
            return s;
        });
        f.add(2, "Tax name", "String", "2-80", v -> Validatable.text("Tax name", v, 2, 80));
        f.add(2, "Rate (%)", "BigDecimal", "0 - 100 inclusive, 2 dp", v -> Validatable.rate("Rate", v).toPlainString());
        f.add(3, "Filing frequency", "String", "MONTHLY/QUARTERLY/ANNUAL", v -> Validatable.oneOf("Filing frequency", v, "MONTHLY", "QUARTERLY", "ANNUAL"));
        f.add(3, "Active", "boolean", "YES / NO", v -> Validatable.yesNo("Active", v));
        f.calc = show -> {
            TaxType t = buildTaxType(f);
            verifyTaxType(t);
            if (show) p("|  OK: rate " + t.getRate() + "% is within 0-100; ID and code are unique.");
        };
        f.commit = () -> {
            TaxType t = buildTaxType(f);
            verifyTaxType(t);
            if (nTax >= TAXTYPES.length) throw new ValidationException("Capacity reached for tax types.");
            TAXTYPES[nTax++] = t;
        };
        runForm(f);
    }

    // ============================================================ 5 OBLIGATION
    private static TaxObligation buildObligation(Form f) throws ValidationException {
        return new TaxObligation(f.v(0), requireTaxpayer(f.v(1)), requireActiveTaxType(f.v(2)), f.d(3), f.d(4), f.d(5));
    }

    private static void verifyObligation(TaxObligation o) throws ValidationException {
        o.validate();   // active taxpayer & type, period order, due date
        if (idTaken(K_OBL, o.getObligationId())) throw new DuplicateRecordException("Obligation ID '" + o.getObligationId() + "' already exists.");
        for (int i = 0; i < nObl; i++)
            if (OBLIGATIONS[i].isActive() && o.overlaps(OBLIGATIONS[i]))
                throw new InvalidTaxPeriodException("Period overlaps existing obligation " + OBLIGATIONS[i].getObligationId()
                        + " (" + OBLIGATIONS[i].getPeriodStart() + " to " + OBLIGATIONS[i].getPeriodEnd() + ") for the same taxpayer and tax type.");
    }

    private static void createObligation() {
        if (nObl >= OBLIGATIONS.length) { full("tax obligations"); return; }
        Form f = new Form("CREATE TAX OBLIGATION", STEPS4("IDENTIFICATION / PREREQUISITES", "TAX TYPE AND PERIOD", "DUE DATE"));
        f.add(1, "Obligation ID", "String, unique", "3-30 chars", v -> newId("Obligation ID", v, K_OBL));
        f.addRef(1, "Taxpayer TIN", "RegisteredTaxpayer (by TIN)", "9 digits, ACTIVE", "TAXPAYER", v -> { requireActiveTaxpayer(v); return v.trim(); });
        f.addRef(2, "Tax code", "TaxType (by code)", "existing ACTIVE tax type", "TAXTYPE", v -> { requireActiveTaxType(v); return v.trim().toUpperCase(); });
        f.add(2, "Period start", "LocalDate", "YYYY-MM-DD", v -> Validatable.date("Period start", v).toString());
        f.add(2, "Period end", "LocalDate", "YYYY-MM-DD, >= start", v -> Validatable.date("Period end", v).toString());
        f.add(3, "Due date", "LocalDate", "YYYY-MM-DD, >= period end", v -> Validatable.date("Due date", v).toString());
        f.calc = show -> {
            TaxObligation o = buildObligation(f);
            verifyObligation(o);
            if (show) {
                p("|  Taxpayer : " + o.getTaxpayer().getDisplayName());
                p("|  Tax type : " + o.getTaxType().getDisplayName() + " @ " + o.getTaxType().getRate() + "%");
                p("|  OK: period is valid, no overlap for this taxpayer and tax type.");
            }
        };
        f.commit = () -> {
            TaxObligation o = buildObligation(f);
            verifyObligation(o);
            if (nObl >= OBLIGATIONS.length) throw new ValidationException("Capacity reached for tax obligations.");
            OBLIGATIONS[nObl++] = o;
        };
        runForm(f);
    }

    // ============================================================ 6 DECLARATION
    private static TaxDeclaration buildDeclaration(Form f) throws ValidationException {
        return new TaxDeclaration(f.v(0), requireObligation(f.v(1)), f.d(2), f.b(3), f.b(4), f.v(5));
    }

    private static void verifyDeclaration(TaxDeclaration d) throws ValidationException {
        d.getObligation().validate();
        d.validate();   // includes expected-tax check (InvalidTaxCalculationException)
        if (idTaken(K_DECL, d.getDeclarationId())) throw new DuplicateRecordException("Declaration ID '" + d.getDeclarationId() + "' already exists.");
        TaxDeclaration existing = activeDeclarationFor(d.getObligation());
        if (existing != null) throw new DuplicateRecordException("Obligation " + d.getObligation().getObligationId()
                + " already has an active declaration (" + existing.getDeclarationId() + ").");
    }

    private static void fileDeclaration() {
        if (nDecl >= DECLARATIONS.length) { full("tax declarations"); return; }
        Form f = new Form("FILE TAX DECLARATION", STEPS4("IDENTIFICATION / PREREQUISITE", "AMOUNTS", "CALCULATION AND STATUS"));
        f.add(1, "Declaration ID", "String, unique", "3-30 chars", v -> newId("Declaration ID", v, K_DECL));
        f.addRef(1, "Obligation ID", "TaxObligation (by ID)", "existing obligation", "OBLIGATION", v -> { requireObligation(v); return v.trim(); });
        f.add(2, "Filing date", "LocalDate", "YYYY-MM-DD, not future", v -> Validatable.pastDate("Filing date", v).toString());
        f.add(2, "Taxable amount", "BigDecimal", ">= 0, 2 dp, <= 999999999999.99", v -> Validatable.money("Taxable amount", v, false).toPlainString());
        f.add(2, "Declared tax", "BigDecimal", "must equal taxable x rate/100 (+-0.01)", v -> Validatable.money("Declared tax", v, false).toPlainString());
        f.addAuto(3, "Status", "String", "SUBMITTED on filing");
        f.calc = show -> {
            f.set(5, "SUBMITTED");
            TaxDeclaration d = buildDeclaration(f);
            if (show) {
                BigDecimal exp = TaxDeclaration.expectedTax(d.getTaxableAmount(), d.getObligation().getTaxType().getRate());
                p("|  Obligation   : " + d.getObligation().getDisplayName() + " (due " + d.getObligation().getDueDate() + ")");
                p("|  Expected tax : " + m(d.getTaxableAmount()) + " x " + d.getObligation().getTaxType().getRate() + " / 100 = " + m(exp) + "  (declared " + m(d.getDeclaredTax()) + ")");
                p("|  Timeliness   : " + (d.isLate() ? "LATE (filing date will be kept as entered)" : "on time"));
            }
            verifyDeclaration(d);
        };
        f.commit = () -> {
            f.set(5, "SUBMITTED");
            TaxDeclaration d = buildDeclaration(f);
            verifyDeclaration(d);
            if (nDecl >= DECLARATIONS.length) throw new ValidationException("Capacity reached for tax declarations.");
            DECLARATIONS[nDecl++] = d;
            if (d.isLate()) p("  NOTE: this declaration is LATE. Use option 13 to calculate the late-filing penalty.");
        };
        runForm(f);
    }

    // ============================================================ 7 ASSESS
    private static TaxAssessment buildAssessment(Form f) throws ValidationException {
        return new TaxAssessment(f.v(0), requireDeclaration(f.v(1)), f.b(2), f.b(3), f.d(4), f.v(5));
    }

    private static void verifyAssessment(TaxAssessment a) throws ValidationException {
        a.validate();
        if (idTaken(K_ASS, a.getAssessmentId())) throw new DuplicateRecordException("Assessment ID '" + a.getAssessmentId() + "' already exists.");
        TaxAssessment existing = activeAssessmentFor(a.getDeclaration());
        if (existing != null) throw new DuplicateRecordException("Declaration " + a.getDeclaration().getDeclarationId() + " already has active assessment " + existing.getAssessmentId() + ".");
        if (!"SUBMITTED".equals(a.getDeclaration().getStatus())) throw new InvalidStatusTransitionException("Declaration status is " + a.getDeclaration().getStatus() + "; only SUBMITTED declarations can be assessed.");
    }

    private static void assessDeclaration() {
        if (nAss >= ASSESSMENTS.length) { full("tax assessments"); return; }
        Form f = new Form("ASSESS DECLARATION", STEPS4("IDENTIFICATION / PREREQUISITE", "ASSESSED AMOUNTS", "TOTAL AND STATUS"));
        f.add(1, "Assessment ID", "String, unique", "3-30 chars", v -> newId("Assessment ID", v, K_ASS));
        f.addRef(1, "Declaration ID", "TaxDeclaration (by ID)", "existing, not REJECTED", "DECLARATION", v -> {
            TaxDeclaration d = requireDeclaration(v);
            if ("REJECTED".equals(d.getStatus())) throw new ValidationException("Declaration " + d.getDeclarationId() + " is REJECTED and cannot be assessed.");
            p("      (declared tax of this declaration: " + m(d.getDeclaredTax()) + ")");
            return v.trim();
        });
        f.add(2, "Assessed tax", "BigDecimal", ">= 0, 2 dp", v -> Validatable.money("Assessed tax", v, false).toPlainString());
        f.add(2, "Adjustment amount", "BigDecimal", "may be negative; total must stay >= 0", v -> Validatable.money("Adjustment amount", v, true).toPlainString());
        f.add(2, "Assessment date", "LocalDate", "YYYY-MM-DD, not future", v -> Validatable.pastDate("Assessment date", v).toString());
        f.addAuto(3, "Status", "String", "DRAFT / CONFIRMED / CANCELLED");
        f.calc = show -> {
            f.set(5, "DRAFT");
            TaxAssessment a = buildAssessment(f);
            if (show) p("|  Total = assessed " + m(a.getAssessedTax()) + " + adjustment " + m(a.getAdjustmentAmount()) + " = " + m(a.getTotal()));
            verifyAssessment(a);
        };
        f.commit = () -> {
            f.set(5, "DRAFT");
            TaxAssessment a = buildAssessment(f);
            verifyAssessment(a);
            if (nAss >= ASSESSMENTS.length) throw new ValidationException("Capacity reached for tax assessments.");
            a.getDeclaration().changeStatus("ASSESSED");
            ASSESSMENTS[nAss++] = a;
        };
        runForm(f);
    }

    // ============================================================ 8 CONFIRM / CANCEL ASSESSMENT
    private static void confirmAssessment() {
        Form f = new Form("CONFIRM / CANCEL ASSESSMENT", STEPS4("SELECT ASSESSMENT", "DECISION", "CHECKS AND RESULT"));
        f.addRef(1, "Assessment ID", "TaxAssessment (by ID)", "existing assessment", "ASSESSMENT", v -> { requireAssessment(v); return v.trim(); });
        f.add(2, "Action", "String", "CONFIRM / CANCEL", v -> Validatable.oneOf("Action", v, "CONFIRM", "CANCEL"));
        f.addAuto(3, "Resulting status", "String", "");
        Calc check = show -> {
            TaxAssessment a = requireAssessment(f.v(0));
            String target = "CONFIRM".equals(f.v(1)) ? "CONFIRMED" : "CANCELLED";
            f.set(2, target);
            if (show) p("|  Assessment " + a.getAssessmentId() + ": status " + a.getStatus() + ", total " + m(a.getTotal()) + ", paid " + m(paidFor(a)));
            if (!a.canChangeTo(target)) throw new InvalidStatusTransitionException("Invalid transition " + a.getStatus() + " -> " + target + ".");
            if ("CANCELLED".equals(target) && paidFor(a).signum() > 0)
                throw new InvalidStatusTransitionException("Assessment has payments (" + m(paidFor(a)) + ") and cannot be cancelled.");
        };
        f.calc = check;
        f.commit = () -> {
            check.run(false);
            TaxAssessment a = requireAssessment(f.v(0));
            a.validate();
            a.changeStatus(f.v(2));
            if ("CANCELLED".equals(f.v(2)) && "ASSESSED".equals(a.getDeclaration().getStatus())) a.getDeclaration().changeStatus("SUBMITTED");
        };
        runForm(f);
    }

    // ============================================================ 12 PAYMENT
    private static TaxPayment buildPayment(Form f) throws ValidationException {
        return new TaxPayment(f.v(0), requireAssessment(f.v(1)), f.v(2), f.b(3), f.d(4), f.v(5));
    }

    private static boolean referenceUsed(String ref) {
        for (int i = 0; i < nPay; i++) if (PAYMENTS[i].getPaymentReference().equalsIgnoreCase(ref)) return true;
        return false;
    }

    private static void verifyPayment(TaxPayment pay) throws ValidationException {
        pay.validate();
        if (idTaken(K_PAY, pay.getPaymentId())) throw new DuplicateRecordException("Payment ID '" + pay.getPaymentId() + "' already exists.");
        if (referenceUsed(pay.getPaymentReference())) throw new DuplicateRecordException("Payment reference '" + pay.getPaymentReference() + "' was already used.");
        BigDecimal out = outstanding(pay.getAssessment());
        if (pay.getAmount().compareTo(out) > 0)
            throw new OverpaymentException("Amount " + m(pay.getAmount()) + " exceeds the outstanding balance " + m(out) + ".");
    }

    private static void recordPayment() {
        if (nPay >= PAYMENTS.length) { full("tax payments"); return; }
        Form f = new Form("RECORD TAX PAYMENT", STEPS4("IDENTIFICATION / PREREQUISITE", "PAYMENT DETAILS", "METHOD AND BALANCE CHECK"));
        f.add(1, "Payment ID", "String, unique", "3-30 chars", v -> newId("Payment ID", v, K_PAY));
        f.addRef(1, "Assessment ID", "TaxAssessment (by ID)", "existing, CONFIRMED", "ASSESSMENT", v -> {
            TaxAssessment a = requireAssessment(v);
            if (!"CONFIRMED".equals(a.getStatus())) throw new ValidationException("Payments require a CONFIRMED assessment (this one is " + a.getStatus() + ").");
            p("      (outstanding balance: " + m(outstanding(a)) + ")");
            return v.trim();
        });
        f.add(2, "Payment reference", "String, unique", "5-40 chars, never reused", v -> {
            String s = Validatable.text("Payment reference", v, 5, 40);
            if (referenceUsed(s)) throw new DuplicateRecordException("Payment reference '" + s + "' was already used.");
            return s;
        });
        f.add(2, "Amount", "BigDecimal", "> 0, <= outstanding balance", v -> {
            BigDecimal b = Validatable.money("Amount", v, false);
            if (b.signum() <= 0) throw new ValidationException("Payment amount must be greater than zero.");
            return b.toPlainString();
        });
        f.add(2, "Payment date", "LocalDate", "YYYY-MM-DD, not future", v -> Validatable.pastDate("Payment date", v).toString());
        f.add(3, "Payment method", "String", "CASH/BANK_TRANSFER/MOBILE_MONEY/CARD", v -> Validatable.oneOf("Payment method", v, "CASH", "BANK_TRANSFER", "MOBILE_MONEY", "CARD"));
        f.calc = show -> {
            TaxPayment pay = buildPayment(f);
            if (show) {
                TaxAssessment a = pay.getAssessment();
                p("|  Liability (total + penalties): " + m(liability(a)) + "   already paid: " + m(paidFor(a)));
                p("|  Outstanding before payment  : " + m(outstanding(a)) + "   after: " + m(outstanding(a).subtract(pay.getAmount()).max(ZERO)));
            }
            verifyPayment(pay);
        };
        f.commit = () -> {
            TaxPayment pay = buildPayment(f);
            verifyPayment(pay);
            if (nPay >= PAYMENTS.length) throw new ValidationException("Capacity reached for tax payments.");
            PAYMENTS[nPay++] = pay;
        };
        runForm(f);
    }

    // ============================================================ 13 PENALTY
    private static Penalty buildPenalty(Form f) throws ValidationException {
        return new Penalty(f.v(0), requireObligation(f.v(1)), f.v(2), f.b(3), f.b(4), f.b(5));
    }

    private static void verifyPenalty(Penalty pen) throws ValidationException {
        pen.validate();
        if (idTaken(K_PEN, pen.getPenaltyId())) throw new DuplicateRecordException("Penalty ID '" + pen.getPenaltyId() + "' already exists.");
        for (int i = 0; i < nPen; i++)
            if (PENALTIES[i].getObligation() == pen.getObligation() && PENALTIES[i].getPenaltyType().equals(pen.getPenaltyType()))
                throw new DuplicateRecordException("A " + pen.getPenaltyType() + " penalty already exists for obligation " + pen.getObligation().getObligationId() + ".");
        TaxObligation o = pen.getObligation();
        if ("LATE_FILING".equals(pen.getPenaltyType())) {
            TaxDeclaration d = activeDeclarationFor(o);
            if (d == null) throw new ValidationException("No declaration has been filed for obligation " + o.getObligationId() + " yet.");
            if (!d.isLate()) throw new ValidationException("Declaration " + d.getDeclarationId() + " was filed on time; no late-filing penalty applies.");
        } else if (!o.getDueDate().isBefore(LocalDate.now())) {
            throw new ValidationException("Obligation " + o.getObligationId() + " is not yet overdue (due " + o.getDueDate() + ").");
        }
    }

    private static void recordPenalty() {
        if (nPen >= PENALTIES.length) { full("penalties"); return; }
        Form f = new Form("CALCULATE / RECORD PENALTY (illustrative 5%)", STEPS4("IDENTIFICATION / PREREQUISITE", "PENALTY BASIS", "CALCULATION"));
        f.add(1, "Penalty ID", "String, unique", "3-30 chars", v -> newId("Penalty ID", v, K_PEN));
        f.addRef(1, "Obligation ID", "TaxObligation (by ID)", "existing obligation", "OBLIGATION", v -> { requireObligation(v); return v.trim(); });
        f.add(2, "Penalty type", "String", "LATE_FILING / LATE_PAYMENT", v -> Validatable.oneOf("Penalty type", v, "LATE_FILING", "LATE_PAYMENT"));
        f.add(2, "Base amount", "BigDecimal", ">= 0 (usually the declared tax)", v -> Validatable.money("Base amount", v, false).toPlainString());
        f.add(2, "Penalty rate (%)", "BigDecimal", "0-100 (illustrative: 5)", v -> Validatable.rate("Penalty rate", v).toPlainString());
        f.addAuto(3, "Penalty amount", "BigDecimal", "base x rate / 100, HALF_UP");
        f.calc = show -> {
            BigDecimal amt = Penalty.calculate(f.b(3), f.b(4));
            f.set(5, amt.toPlainString());
            Penalty pen = buildPenalty(f);
            if (show) p("|  " + m(pen.getBaseAmount()) + " x " + pen.getPenaltyRate() + " / 100 = " + m(amt) + " (rounded HALF_UP)");
            verifyPenalty(pen);
        };
        f.commit = () -> {
            f.set(5, Penalty.calculate(f.b(3), f.b(4)).toPlainString());
            Penalty pen = buildPenalty(f);
            verifyPenalty(pen);
            if (nPen >= PENALTIES.length) throw new ValidationException("Capacity reached for penalties.");
            PENALTIES[nPen++] = pen;
        };
        runForm(f);
    }

    // ============================================================ 14 REFUND
    private static TaxRefund buildRefund(Form f) throws ValidationException {
        return new TaxRefund(f.v(0), requireTaxpayer(f.v(1)), requireAssessment(f.v(2)), f.b(3), f.d(4), f.v(5));
    }

    private static void verifyRefundRequest(TaxRefund r) throws ValidationException {
        r.validate();
        if (idTaken(K_REF, r.getRefundId())) throw new DuplicateRecordException("Refund ID '" + r.getRefundId() + "' already exists.");
        for (int i = 0; i < nRef; i++)
            if (REFUNDS[i].getAssessment() == r.getAssessment() && "PENDING".equals(REFUNDS[i].getStatus()))
                throw new DuplicateRecordException("Assessment " + r.getAssessment().getAssessmentId() + " already has a pending refund (" + REFUNDS[i].getRefundId() + ").");
        BigDecimal over = overpayment(r.getAssessment());
        if (over.signum() <= 0) throw new OverpaymentException("No verified overpayment exists on assessment " + r.getAssessment().getAssessmentId() + " (balance " + m(balance(r.getAssessment())) + ").");
        if (r.getRequestedAmount().compareTo(over) > 0) throw new OverpaymentException("Requested " + m(r.getRequestedAmount()) + " exceeds the verified overpayment " + m(over) + ".");
    }

    private static void requestRefund() {
        if (nRef >= REFUNDS.length) { full("refund requests"); return; }
        Form f = new Form("REQUEST TAX REFUND", STEPS4("IDENTIFICATION / PREREQUISITE", "REFUND DETAILS", "OVERPAYMENT VERIFICATION"));
        f.add(1, "Refund ID", "String, unique", "3-30 chars", v -> newId("Refund ID", v, K_REF));
        f.addRef(1, "Taxpayer TIN", "RegisteredTaxpayer (by TIN)", "9 digits", "TAXPAYER", v -> { requireTaxpayer(v); return v.trim(); });
        f.addRef(2, "Assessment ID", "TaxAssessment (by ID)", "existing assessment of this taxpayer", "ASSESSMENT", v -> { requireAssessment(v); return v.trim(); });
        f.add(2, "Requested amount", "BigDecimal", "> 0, <= verified overpayment", v -> Validatable.money("Requested amount", v, false).toPlainString());
        f.add(2, "Request date", "LocalDate", "YYYY-MM-DD, not future", v -> Validatable.pastDate("Request date", v).toString());
        f.addAuto(3, "Status", "String", "PENDING on request");
        f.calc = show -> {
            f.set(5, "PENDING");
            TaxRefund r = buildRefund(f);
            if (show) p("|  Balance of assessment " + r.getAssessment().getAssessmentId() + ": " + m(balance(r.getAssessment())) + "  => verified overpayment: " + m(overpayment(r.getAssessment())));
            verifyRefundRequest(r);
        };
        f.commit = () -> {
            f.set(5, "PENDING");
            TaxRefund r = buildRefund(f);
            verifyRefundRequest(r);
            if (nRef >= REFUNDS.length) throw new ValidationException("Capacity reached for refund requests.");
            REFUNDS[nRef++] = r;
        };
        runForm(f);
    }

    private static void decideRefund() {
        Form f = new Form("APPROVE / REJECT REFUND", STEPS4("SELECT REFUND", "OFFICER AND DECISION", "AUTHORITY CHECKS"));
        f.add(1, "Refund ID", "TaxRefund (by ID)", "existing PENDING refund", v -> {
            TaxRefund r = requireRefund(v);
            if (!"PENDING".equals(r.getStatus())) throw new InvalidStatusTransitionException("Refund " + r.getRefundId() + " is already " + r.getStatus() + ".");
            return v.trim();
        });
        f.addRef(2, "Officer staff number", "RevenueOfficer (by staff no.)", "ACTIVE, limit >= amount", "OFFICER", v -> { requireOfficer(v); return v.trim(); });
        f.add(2, "Decision", "String", "APPROVE / REJECT", v -> Validatable.oneOf("Decision", v, "APPROVE", "REJECT"));
        f.addAuto(3, "Verified overpayment", "BigDecimal", "");
        f.addAuto(3, "Resulting status", "String", "");
        Calc check = show -> {
            TaxRefund r = requireRefund(f.v(0));
            RevenueOfficer o = requireOfficer(f.v(1));
            boolean approve = "APPROVE".equals(f.v(2));
            f.set(3, m(overpayment(r.getAssessment())));
            f.set(4, approve ? "APPROVED" : "REJECTED");
            if (show) p("|  Refund " + m(r.getRequestedAmount()) + " | officer " + o.getStaffNumber() + " limit " + m(o.getApprovalLimit()) + (o.isActive() ? " (active)" : " (INACTIVE)"));
            if (!o.isActive()) throw new UnauthorizedApprovalException("Officer " + o.getStaffNumber() + " is not active.");
            if (approve) {
                if (!o.canApprove(r.getRequestedAmount()))
                    throw new UnauthorizedApprovalException("Refund " + m(r.getRequestedAmount()) + " exceeds the officer's approval limit " + m(o.getApprovalLimit()) + ".");
                if (overpayment(r.getAssessment()).compareTo(r.getRequestedAmount()) < 0)
                    throw new OverpaymentException("The supporting overpayment (" + m(overpayment(r.getAssessment())) + ") no longer covers the requested amount.");
            }
        };
        f.calc = check;
        f.commit = () -> {
            check.run(false);
            requireRefund(f.v(0)).decide(requireOfficer(f.v(1)), "APPROVE".equals(f.v(2)), LocalDate.now());
        };
        runForm(f);
    }

    private static void refundMenu() {
        p("\n  [1] Request refund   [2] Approve / reject a pending refund   [0] Back");
        String c = ask("  Choose : ").trim();
        if (c.equals("1")) requestRefund();
        else if (c.equals("2")) decideRefund();
        else if (!c.equals("0")) p("  Unknown option.");
    }

    // ============================================================ 15 CLEARANCE
    private static String clearanceBlockers(RegisteredTaxpayer t) {
        StringBuilder sb = new StringBuilder();
        if (!t.isActive()) sb.append("taxpayer is not ACTIVE; ");
        LocalDate today = LocalDate.now();
        for (int i = 0; i < nObl; i++) {
            TaxObligation o = OBLIGATIONS[i];
            if (o.getTaxpayer() != t || !o.isActive()) continue;
            TaxDeclaration d = activeDeclarationFor(o);
            if (d == null) {
                if (o.getDueDate().isBefore(today)) sb.append("overdue obligation ").append(o.getObligationId()).append(" has no declaration; ");
                continue;
            }
            if ("SUBMITTED".equals(d.getStatus())) sb.append("declaration ").append(d.getDeclarationId()).append(" is unresolved (not assessed); ");
            TaxAssessment a = activeAssessmentFor(d);
            if (a == null) continue;
            if ("DRAFT".equals(a.getStatus())) sb.append("assessment ").append(a.getAssessmentId()).append(" is still DRAFT; ");
            else if (outstanding(a).signum() > 0) sb.append("assessment ").append(a.getAssessmentId()).append(" has unpaid balance ").append(m(outstanding(a))).append("; ");
        }
        return sb.toString();
    }

    private static TaxClearance buildClearance(Form f) throws ValidationException {
        return new TaxClearance(f.v(0), requireTaxpayer(f.v(1)), f.d(2), f.d(3), f.v(5), requireOfficer(f.v(4)));
    }

    private static void verifyClearance(TaxClearance c) throws ValidationException {
        c.validate();
        if (idTaken(K_CLR, c.getClearanceId())) throw new DuplicateRecordException("Clearance ID '" + c.getClearanceId() + "' already exists.");
        if ("APPROVED".equals(c.getStatus())) {
            String why = clearanceBlockers(c.getTaxpayer());
            if (!why.isEmpty()) throw new ValidationException("Clearance cannot be APPROVED: " + why + "choose REJECTED or settle these first.");
        }
    }

    private static void requestClearance() {
        if (nClr >= CLEARANCES.length) { full("tax clearances"); return; }
        Form f = new Form("REQUEST / ISSUE TAX CLEARANCE", STEPS4("IDENTIFICATION / PREREQUISITE", "REQUEST AND OFFICER", "ELIGIBILITY DECISION"));
        f.add(1, "Clearance ID", "String, unique", "3-30 chars", v -> newId("Clearance ID", v, K_CLR));
        f.addRef(1, "Taxpayer TIN", "RegisteredTaxpayer (by TIN)", "9 digits", "TAXPAYER", v -> { requireTaxpayer(v); return v.trim(); });
        f.add(2, "Request date", "LocalDate", "YYYY-MM-DD, not future", v -> Validatable.pastDate("Request date", v).toString());
        f.add(2, "Expiry date", "LocalDate", "YYYY-MM-DD, after request date", v -> Validatable.date("Expiry date", v).toString());
        f.addRef(2, "Approving officer", "RevenueOfficer (by staff no.)", "ACTIVE officer", "OFFICER", v -> {
            RevenueOfficer o = requireOfficer(v);
            if (!o.isActive()) throw new UnauthorizedApprovalException("Officer " + o.getStaffNumber() + " is not active.");
            return v.trim();
        });
        f.add(3, "Status", "String", "APPROVED / REJECTED / PENDING", v -> Validatable.oneOf("Status", v, "APPROVED", "REJECTED", "PENDING"));
        f.calc = show -> {
            TaxClearance c = buildClearance(f);
            if (show) {
                String why = clearanceBlockers(c.getTaxpayer());
                p("|  Eligibility of " + c.getTaxpayer().getDisplayName() + ": " + (why.isEmpty() ? "ELIGIBLE (no blockers)" : "NOT eligible -> " + why));
            }
            verifyClearance(c);
        };
        f.commit = () -> {
            TaxClearance c = buildClearance(f);
            verifyClearance(c);
            if (nClr >= CLEARANCES.length) throw new ValidationException("Capacity reached for tax clearances.");
            CLEARANCES[nClr++] = c;
        };
        runForm(f);
    }

    // ============================================================ 16 SEARCH
    private static boolean eq(String a, String b) { return a != null && a.equalsIgnoreCase(b); }

    private static void searchRecord() {
        String key = ask("  Enter ID / TIN / National ID / company no. / staff no. / tax code : ").trim();
        if (key.isEmpty()) { p("  !! Search text cannot be blank."); return; }
        int found = 0;
        for (int i = 0; i < nInd; i++)
            if (eq(INDIVIDUALS[i].getPartyId(), key) || eq(INDIVIDUALS[i].getTin(), key) || eq(INDIVIDUALS[i].getNationalId(), key)) { INDIVIDUALS[i].printDetails(); found++; }
        for (int i = 0; i < nCorp; i++)
            if (eq(CORPORATES[i].getPartyId(), key) || eq(CORPORATES[i].getTin(), key) || eq(CORPORATES[i].getCompanyRegistrationNo(), key)) { CORPORATES[i].printDetails(); found++; }
        for (int i = 0; i < nOff; i++)
            if (eq(OFFICERS[i].getPartyId(), key) || eq(OFFICERS[i].getStaffNumber(), key)) { OFFICERS[i].printDetails(); found++; }
        for (int i = 0; i < nTax; i++)
            if (eq(TAXTYPES[i].getTaxTypeId(), key) || eq(TAXTYPES[i].getTaxCode(), key)) { TAXTYPES[i].printDetails(); found++; }
        for (int i = 0; i < nObl; i++) if (eq(OBLIGATIONS[i].getObligationId(), key)) { OBLIGATIONS[i].printDetails(); found++; }
        for (int i = 0; i < nDecl; i++) if (eq(DECLARATIONS[i].getDeclarationId(), key)) { DECLARATIONS[i].printDetails(); found++; }
        for (int i = 0; i < nAss; i++) if (eq(ASSESSMENTS[i].getAssessmentId(), key)) { ASSESSMENTS[i].printDetails(); p("  Balance        : " + m(balance(ASSESSMENTS[i]))); found++; }
        for (int i = 0; i < nPay; i++) if (eq(PAYMENTS[i].getPaymentId(), key) || eq(PAYMENTS[i].getPaymentReference(), key)) { PAYMENTS[i].printDetails(); found++; }
        for (int i = 0; i < nPen; i++) if (eq(PENALTIES[i].getPenaltyId(), key)) { PENALTIES[i].printDetails(); found++; }
        for (int i = 0; i < nRef; i++) if (eq(REFUNDS[i].getRefundId(), key)) { REFUNDS[i].printDetails(); found++; }
        for (int i = 0; i < nClr; i++) if (eq(CLEARANCES[i].getClearanceId(), key)) { CLEARANCES[i].printDetails(); found++; }
        p(found == 0 ? "  No record found for '" + key + "'." : "  " + found + " record(s) found.");
    }

    // ============================================================ 17 UPDATE
    private static String[] vals(Form f) {
        String[] r = new String[f.n];
        for (int i = 0; i < f.n; i++) r[i] = f.v(i);
        return r;
    }

    private static void applyIndividual(IndividualTaxpayer t, String[] v) {
        t.setEmail(v[0]); t.setPhoneNumber(v[1]); t.setTaxpayerStatus(v[2]); t.setDistrict(v[3]); t.setSector(v[4]); t.setTaxOffice(v[5]);
        t.setOccupation(v[6]); t.setBusinessName(v[7]); t.setAnnualTurnover(new BigDecimal(v[8])); t.setResident("YES".equals(v[9]));
    }

    private static void updateIndividual() {
        String key = ask("  TIN or National ID of the individual taxpayer : ").trim();
        IndividualTaxpayer found = null;
        for (int i = 0; i < nInd; i++) if (eq(INDIVIDUALS[i].getTin(), key) || eq(INDIVIDUALS[i].getNationalId(), key)) found = INDIVIDUALS[i];
        if (found == null) { p("  !! No individual taxpayer matches '" + key + "'."); return; }
        final IndividualTaxpayer t = found;
        Form f = new Form("UPDATE INDIVIDUAL TAXPAYER " + t.getTin(), STEPS4("", "ELIGIBLE FIELDS (IDs, TIN and dates are locked)", ""));
        f.compact = true;
        f.add(2, "Email", "String", "valid email", Validatable::email);
        f.add(2, "Phone number", "String", "10-15 digits, optional +", Validatable::phone);
        f.add(2, "Taxpayer status", "String", "ACTIVE/INACTIVE/SUSPENDED", v -> Validatable.oneOf("Taxpayer status", v, "ACTIVE", "INACTIVE", "SUSPENDED"));
        f.add(2, "District", "String", "2-60", v -> Validatable.text("District", v, 2, 60));
        f.add(2, "Sector", "String", "2-60", v -> Validatable.text("Sector", v, 2, 60));
        f.add(2, "Tax office", "String", "2-60", v -> Validatable.text("Tax office", v, 2, 60));
        f.add(2, "Occupation", "String", "2-60", v -> Validatable.text("Occupation", v, 2, 60));
        f.add(2, "Business name", "String", "2-120", v -> Validatable.text("Business name", v, 2, 120));
        f.add(2, "Annual turnover", "BigDecimal", ">= 0, 2 dp", v -> Validatable.money("Annual turnover", v, false).toPlainString());
        f.add(2, "Resident", "boolean", "YES / NO", v -> Validatable.yesNo("Resident", v));
        String[] old = {t.getEmail(), t.getPhoneNumber(), t.getTaxpayerStatus(), t.getDistrict(), t.getSector(), t.getTaxOffice(),
                t.getOccupation(), t.getBusinessName(), m(t.getAnnualTurnover()), t.isResident() ? "YES" : "NO"};
        for (int i = 0; i < old.length; i++) f.set(i, old[i]);
        f.commit = () -> {
            applyIndividual(t, vals(f));
            try { t.validate(); } catch (ValidationException e) { applyIndividual(t, old); throw e; }
        };
        runForm(f);
    }

    private static void applyCorporate(CorporateTaxpayer t, String[] v) {
        t.setEmail(v[0]); t.setPhoneNumber(v[1]); t.setTaxpayerStatus(v[2]); t.setDistrict(v[3]); t.setSector(v[4]); t.setTaxOffice(v[5]);
        t.setAuthorizedRepresentative(v[6]); t.setBusinessSector(v[7]); t.setAnnualTurnover(new BigDecimal(v[8]));
    }

    private static void updateCorporate() {
        String key = ask("  TIN or company registration number : ").trim();
        CorporateTaxpayer found = null;
        for (int i = 0; i < nCorp; i++) if (eq(CORPORATES[i].getTin(), key) || eq(CORPORATES[i].getCompanyRegistrationNo(), key)) found = CORPORATES[i];
        if (found == null) { p("  !! No corporate taxpayer matches '" + key + "'."); return; }
        final CorporateTaxpayer t = found;
        Form f = new Form("UPDATE CORPORATE TAXPAYER " + t.getTin(), STEPS4("", "ELIGIBLE FIELDS (IDs, TIN and dates are locked)", ""));
        f.compact = true;
        f.add(2, "Email", "String", "valid email", Validatable::email);
        f.add(2, "Phone number", "String", "10-15 digits, optional +", Validatable::phone);
        f.add(2, "Taxpayer status", "String", "ACTIVE/INACTIVE/SUSPENDED", v -> Validatable.oneOf("Taxpayer status", v, "ACTIVE", "INACTIVE", "SUSPENDED"));
        f.add(2, "District", "String", "2-60", v -> Validatable.text("District", v, 2, 60));
        f.add(2, "Sector", "String", "2-60", v -> Validatable.text("Sector", v, 2, 60));
        f.add(2, "Tax office", "String", "2-60", v -> Validatable.text("Tax office", v, 2, 60));
        f.add(2, "Authorized representative", "String", "2-120", v -> Validatable.text("Authorized representative", v, 2, 120));
        f.add(2, "Business sector", "String", "2-60", v -> Validatable.text("Business sector", v, 2, 60));
        f.add(2, "Annual turnover", "BigDecimal", ">= 0, 2 dp", v -> Validatable.money("Annual turnover", v, false).toPlainString());
        String[] old = {t.getEmail(), t.getPhoneNumber(), t.getTaxpayerStatus(), t.getDistrict(), t.getSector(), t.getTaxOffice(),
                t.getAuthorizedRepresentative(), t.getBusinessSector(), m(t.getAnnualTurnover())};
        for (int i = 0; i < old.length; i++) f.set(i, old[i]);
        f.commit = () -> {
            applyCorporate(t, vals(f));
            try { t.validate(); } catch (ValidationException e) { applyCorporate(t, old); throw e; }
        };
        runForm(f);
    }

    private static void applyOfficer(RevenueOfficer o, String[] v) {
        o.setDepartment(v[0]); o.setRole(v[1]); o.setApprovalLimit(new BigDecimal(v[2])); o.setActive("YES".equals(v[3]));
    }

    private static void updateOfficer() {
        String key = ask("  Staff number of the officer : ").trim();
        RevenueOfficer found = findOfficer(key);
        if (found == null) { p("  !! No officer matches '" + key + "'."); return; }
        final RevenueOfficer o = found;
        Form f = new Form("UPDATE REVENUE OFFICER " + o.getStaffNumber(), STEPS4("", "ELIGIBLE FIELDS", ""));
        f.compact = true;
        f.add(2, "Department", "String", "2-60", v -> Validatable.text("Department", v, 2, 60));
        f.add(2, "Role", "String", "2-40", v -> Validatable.text("Role", v, 2, 40));
        f.add(2, "Approval limit", "BigDecimal", ">= 0, 2 dp", v -> Validatable.money("Approval limit", v, false).toPlainString());
        f.add(2, "Active", "boolean", "YES / NO", v -> Validatable.yesNo("Active", v));
        String[] old = {o.getDepartment(), o.getRole(), m(o.getApprovalLimit()), o.isActive() ? "YES" : "NO"};
        for (int i = 0; i < old.length; i++) f.set(i, old[i]);
        f.commit = () -> {
            applyOfficer(o, vals(f));
            try { o.validate(); } catch (ValidationException e) { applyOfficer(o, old); throw e; }
        };
        runForm(f);
    }

    private static void applyTaxType(TaxType t, String[] v) {
        t.setTaxName(v[0]); t.setRate(new BigDecimal(v[1])); t.setFilingFrequency(v[2]); t.setActive("YES".equals(v[3]));
    }

    private static void updateTaxType() {
        String key = ask("  Tax code : ").trim();
        TaxType found = findTaxType(key);
        if (found == null) { p("  !! No tax type matches '" + key + "'."); return; }
        final TaxType t = found;
        Form f = new Form("UPDATE TAX TYPE " + t.getTaxCode(), STEPS4("", "ELIGIBLE FIELDS (ID and code are locked)", ""));
        f.compact = true;
        f.add(2, "Tax name", "String", "2-80", v -> Validatable.text("Tax name", v, 2, 80));
        f.add(2, "Rate (%)", "BigDecimal", "0 - 100 inclusive, 2 dp", v -> Validatable.rate("Rate", v).toPlainString());
        f.add(2, "Filing frequency", "String", "MONTHLY/QUARTERLY/ANNUAL", v -> Validatable.oneOf("Filing frequency", v, "MONTHLY", "QUARTERLY", "ANNUAL"));
        f.add(2, "Active", "boolean", "YES / NO", v -> Validatable.yesNo("Active", v));
        boolean wasActive = t.isActive();
        String[] old = {t.getTaxName(), m(t.getRate()), t.getFilingFrequency(), wasActive ? "YES" : "NO"};
        for (int i = 0; i < old.length; i++) f.set(i, old[i]);
        f.commit = () -> {
            applyTaxType(t, vals(f));
            try { t.validate(); } catch (ValidationException e) { applyTaxType(t, old); throw e; }
        };
        runForm(f);
    }

    private static void updateDeclarationStatus() {
        String key = ask("  Declaration ID : ").trim();
        TaxDeclaration found = findDeclaration(key);
        if (found == null) { p("  !! No declaration matches '" + key + "'."); return; }
        final TaxDeclaration d = found;
        Form f = new Form("UPDATE DECLARATION STATUS " + d.getDeclarationId(), STEPS4("", "ELIGIBLE FIELD (current status: " + d.getStatus() + ")", "CHECK"));
        f.compact = true;
        f.add(2, "New status", "String", "SUBMITTED / REJECTED (ASSESSED is set by assessing)", v -> Validatable.oneOf("New status", v, "SUBMITTED", "REJECTED"));
        f.set(0, d.getStatus().equals("ASSESSED") ? "REJECTED" : d.getStatus());
        f.f[0].value = null;   // force the user to type the new status
        f.calc = show -> {
            String s = f.v(0);
            if (s.equals(d.getStatus())) throw new InvalidStatusTransitionException("Declaration is already " + s + "; choose a different status.");
            if (!d.canChangeTo(s)) throw new InvalidStatusTransitionException("Invalid transition " + d.getStatus() + " -> " + s + ".");
        };
        f.commit = () -> {
            f.calc.run(false);
            d.changeStatus(f.v(0));
        };
        runForm(f);
    }

    private static void updateAssessmentAdjustment() {
        String key = ask("  Assessment ID : ").trim();
        TaxAssessment found = findAssessment(key);
        if (found == null) { p("  !! No assessment matches '" + key + "'."); return; }
        final TaxAssessment a = found;
        Form f = new Form("ADJUST ASSESSMENT " + a.getAssessmentId(), STEPS4("AUTHORIZING OFFICER", "NEW ADJUSTMENT", "CHECKS"));
        f.addRef(1, "Officer staff number", "RevenueOfficer (by staff no.)", "ACTIVE, limit >= change", "OFFICER", v -> { requireOfficer(v); return v.trim(); });
        f.add(2, "Adjustment amount", "BigDecimal", "may be negative; total must stay >= 0", v -> Validatable.money("Adjustment amount", v, true).toPlainString());
        f.calc = show -> {
            RevenueOfficer o = requireOfficer(f.v(0));
            BigDecimal adj = f.b(1);
            BigDecimal change = adj.subtract(a.getAdjustmentAmount()).abs();
            BigDecimal newTotal = a.getAssessedTax().add(adj);
            if (show) p("|  Current total " + m(a.getTotal()) + " -> new total " + m(newTotal) + " (change " + m(change) + ", officer limit " + m(o.getApprovalLimit()) + ")");
            if ("CANCELLED".equals(a.getStatus())) throw new InvalidStatusTransitionException("A CANCELLED assessment cannot be adjusted.");
            if (!o.isActive()) throw new UnauthorizedApprovalException("Officer " + o.getStaffNumber() + " is not active.");
            if (change.compareTo(o.getApprovalLimit()) > 0) throw new UnauthorizedApprovalException("Adjustment change " + m(change) + " exceeds the officer's approval limit.");
            if (newTotal.signum() < 0) throw new InvalidTaxCalculationException("Assessment total would become negative (" + m(newTotal) + ").");
        };
        f.commit = () -> {
            f.calc.run(false);
            BigDecimal previous = a.getAdjustmentAmount();
            a.setAdjustmentAmount(f.b(1));
            try { a.validate(); } catch (ValidationException e) { a.setAdjustmentAmount(previous); throw e; }
        };
        runForm(f);
    }

    private static void updateMenu() {
        p("\n  Update: [1] Individual  [2] Corporate  [3] Officer  [4] Tax type  [5] Declaration status  [6] Assessment adjustment  [0] Back");
        String c = ask("  Choose : ").trim();
        switch (c) {
            case "1": updateIndividual(); break;
            case "2": updateCorporate(); break;
            case "3": updateOfficer(); break;
            case "4": updateTaxType(); break;
            case "5": updateDeclarationStatus(); break;
            case "6": updateAssessmentAdjustment(); break;
            case "0": break;
            default: p("  Unknown option.");
        }
    }

    // ============================================================ 9 VIEW ALL
    private static void printKind(int kind) {
        String[] names = {"", "INDIVIDUAL TAXPAYERS", "CORPORATE TAXPAYERS", "REVENUE OFFICERS", "TAX TYPES", "OBLIGATIONS", "DECLARATIONS", "ASSESSMENTS", "PAYMENTS", "PENALTIES", "REFUNDS", "CLEARANCES"};
        p("\n--- " + names[kind] + " ---");
        int c = 0;
        switch (kind) {
            case 1: for (int i = 0; i < nInd; i++) { p("  " + INDIVIDUALS[i].getSummary()); c++; } break;
            case 2: for (int i = 0; i < nCorp; i++) { p("  " + CORPORATES[i].getSummary()); c++; } break;
            case 3: for (int i = 0; i < nOff; i++) { p("  " + OFFICERS[i].getSummary()); c++; } break;
            case 4: for (int i = 0; i < nTax; i++) { p("  " + TAXTYPES[i].getSummary()); c++; } break;
            case 5: for (int i = 0; i < nObl; i++) { p("  " + OBLIGATIONS[i].getSummary()); c++; } break;
            case 6: for (int i = 0; i < nDecl; i++) { p("  " + DECLARATIONS[i].getSummary()); c++; } break;
            case 7: for (int i = 0; i < nAss; i++) { p("  " + ASSESSMENTS[i].getSummary() + " | balance " + m(balance(ASSESSMENTS[i]))); c++; } break;
            case 8: for (int i = 0; i < nPay; i++) { p("  " + PAYMENTS[i].getSummary()); c++; } break;
            case 9: for (int i = 0; i < nPen; i++) { p("  " + PENALTIES[i].getSummary()); c++; } break;
            case 10: for (int i = 0; i < nRef; i++) { p("  " + REFUNDS[i].getSummary()); c++; } break;
            default: for (int i = 0; i < nClr; i++) { p("  " + CLEARANCES[i].getSummary()); c++; }
        }
        if (c == 0) p("  (no records)");
    }

    private static void viewAllRecords() {
        p("\n  [1] Individuals [2] Corporates [3] Officers [4] Tax types [5] Obligations [6] Declarations");
        p("  [7] Assessments [8] Payments [9] Penalties [10] Refunds [11] Clearances [12] ALL [0] Back");
        String c = ask("  Choose : ").trim();
        try {
            int k = Integer.parseInt(c);
            if (k == 0) return;
            if (k == 12) { for (int i = 1; i <= 11; i++) printKind(i); }
            else if (k >= 1 && k <= 11) printKind(k);
            else p("  Unknown option.");
        } catch (NumberFormatException e) {
            p("  !! Please type a number.");
        }
    }

    // ============================================================ 10 / 11 HISTORIES
    private static RegisteredTaxpayer optionalTaxpayerFilter() {
        String tin = ask("  Taxpayer TIN (leave blank for all) : ").trim();
        if (tin.isEmpty()) return null;
        try {
            return requireTaxpayer(tin);
        } catch (ValidationException e) {
            p("  !! " + e.getMessage());
            return null;
        }
    }

    private static void declarationHistory() {
        RegisteredTaxpayer t = optionalTaxpayerFilter();
        int c = 0;
        p("\n--- DECLARATION HISTORY" + (t == null ? "" : " for TIN " + t.getTin()) + " ---");
        for (int i = 0; i < nDecl; i++) {
            TaxDeclaration d = DECLARATIONS[i];
            if (t != null && d.getObligation().getTaxpayer() != t) continue;
            p("  " + d.getSummary());
            TaxAssessment a = activeAssessmentFor(d);
            p("      assessment: " + (a == null ? "none" : a.getAssessmentId() + " " + a.getStatus() + " total " + m(a.getTotal())));
            c++;
        }
        if (c == 0) p("  (no declarations found)");
    }

    private static void assessmentHistory() {
        RegisteredTaxpayer t = optionalTaxpayerFilter();
        int c = 0;
        p("\n--- ASSESSMENT HISTORY" + (t == null ? "" : " for TIN " + t.getTin()) + " ---");
        for (int i = 0; i < nAss; i++) {
            TaxAssessment a = ASSESSMENTS[i];
            if (t != null && a.getDeclaration().getObligation().getTaxpayer() != t) continue;
            p("  " + a.getSummary());
            if ("CONFIRMED".equals(a.getStatus()))
                p("      liability " + m(liability(a)) + " | paid " + m(paidFor(a)) + " | refunded " + m(refundedFor(a)) + " | balance " + m(balance(a)));
            c++;
        }
        if (c == 0) p("  (no assessments found)");
    }

    // ============================================================ 18 STATEMENT
    private static void taxpayerStatement() {
        String tin = ask("  Taxpayer TIN : ").trim();
        RegisteredTaxpayer t;
        try {
            t = requireTaxpayer(tin);
        } catch (ValidationException e) {
            p("  !! " + e.getMessage());
            return;
        }
        p("\n================ TAXPAYER STATEMENT ================");
        p("  " + t.getDisplayName() + " | " + t.getRoleDescription() + " | status " + t.getTaxpayerStatus());
        BigDecimal totLiab = ZERO, totPaid = ZERO, totBal = ZERO;
        int c = 0;
        for (int i = 0; i < nObl; i++) {
            TaxObligation o = OBLIGATIONS[i];
            if (o.getTaxpayer() != t) continue;
            c++;
            p("\n  " + o.getSummary());
            TaxDeclaration d = activeDeclarationFor(o);
            p("    declaration : " + (d == null ? "none filed" : d.getSummary()));
            for (int k = 0; k < nPen; k++) if (PENALTIES[k].getObligation() == o) p("    penalty     : " + PENALTIES[k].getSummary());
            TaxAssessment a = d == null ? null : activeAssessmentFor(d);
            if (a != null) {
                p("    assessment  : " + a.getSummary());
                for (int k = 0; k < nPay; k++) if (PAYMENTS[k].getAssessment() == a) p("    payment     : " + PAYMENTS[k].getSummary());
                if ("CONFIRMED".equals(a.getStatus())) {
                    p("    balance     : liability " + m(liability(a)) + " - paid " + m(paidFor(a)) + " + refunded " + m(refundedFor(a)) + " = " + m(balance(a)));
                    totLiab = totLiab.add(liability(a)); totPaid = totPaid.add(paidFor(a)); totBal = totBal.add(balance(a));
                }
            }
        }
        if (c == 0) p("  (no obligations)");
        for (int k = 0; k < nRef; k++) if (REFUNDS[k].getTaxpayer() == t) p("  refund      : " + REFUNDS[k].getSummary());
        for (int k = 0; k < nClr; k++) if (CLEARANCES[k].getTaxpayer() == t) p("  clearance   : " + CLEARANCES[k].getSummary());
        p("\n  TOTAL liability " + m(totLiab) + " | paid " + m(totPaid) + " | net balance " + m(totBal));
        p("====================================================");
    }

    // ============================================================ 19 OUTSTANDING BALANCES
    private static void outstandingBalances() {
        p("\n--- OUTSTANDING BALANCES (CONFIRMED assessments) ---");
        BigDecimal total = ZERO;
        int c = 0;
        for (int i = 0; i < nAss; i++) {
            TaxAssessment a = ASSESSMENTS[i];
            if (!"CONFIRMED".equals(a.getStatus()) || outstanding(a).signum() <= 0) continue;
            p("  " + a.getAssessmentId() + " | TIN " + a.getDeclaration().getObligation().getTaxpayer().getTin() + " | liability " + m(liability(a))
                    + " | paid " + m(paidFor(a)) + " | OUTSTANDING " + m(outstanding(a)));
            total = total.add(outstanding(a));
            c++;
        }
        if (c == 0) p("  (nothing outstanding)");
        p("  TOTAL OUTSTANDING: " + m(total));
    }

    // ============================================================ 20 REPORTS
    private static void taxReports() {
        BigDecimal declared = ZERO, assessed = ZERO, paid = ZERO, pens = ZERO, refunded = ZERO, out = ZERO;
        int late = 0, rejected = 0, pendingRef = 0, validClr = 0;
        for (int i = 0; i < nDecl; i++) {
            if (DECLARATIONS[i].isActive()) declared = declared.add(DECLARATIONS[i].getDeclaredTax());
            if (DECLARATIONS[i].isLate()) late++;
            if ("REJECTED".equals(DECLARATIONS[i].getStatus())) rejected++;
        }
        for (int i = 0; i < nAss; i++) {
            if ("CONFIRMED".equals(ASSESSMENTS[i].getStatus())) { assessed = assessed.add(ASSESSMENTS[i].getTotal()); out = out.add(outstanding(ASSESSMENTS[i])); }
        }
        for (int i = 0; i < nPay; i++) paid = paid.add(PAYMENTS[i].getAmount());
        for (int i = 0; i < nPen; i++) pens = pens.add(PENALTIES[i].getPenaltyAmount());
        for (int i = 0; i < nRef; i++) {
            if ("APPROVED".equals(REFUNDS[i].getStatus())) refunded = refunded.add(REFUNDS[i].getRequestedAmount());
            if ("PENDING".equals(REFUNDS[i].getStatus())) pendingRef++;
        }
        for (int i = 0; i < nClr; i++) if (CLEARANCES[i].isValidNow()) validClr++;
        p("\n=============== TAX REPORT (fictional data) ===============");
        p("  Records : " + nInd + " individuals, " + nCorp + " corporates, " + nOff + " officers, " + nTax + " tax types");
        p("            " + nObl + " obligations, " + nDecl + " declarations (" + late + " late, " + rejected + " rejected), " + nAss + " assessments");
        p("            " + nPay + " payments, " + nPen + " penalties, " + nRef + " refunds (" + pendingRef + " pending), " + nClr + " clearances (" + validClr + " valid now)");
        p("  Declared tax (active declarations)  : " + m(declared));
        p("  Confirmed assessments total         : " + m(assessed));
        p("  Penalties raised                    : " + m(pens));
        p("  Payments received                   : " + m(paid));
        p("  Refunds approved                    : " + m(refunded));
        p("  Outstanding on confirmed assessments: " + m(out));
        p("  --- payments received per tax type ---");
        for (int t = 0; t < nTax; t++) {
            BigDecimal s = ZERO;
            for (int i = 0; i < nPay; i++)
                if (PAYMENTS[i].getAssessment().getDeclaration().getObligation().getTaxType() == TAXTYPES[t]) s = s.add(PAYMENTS[i].getAmount());
            p("    " + TAXTYPES[t].getTaxCode() + " (" + TAXTYPES[t].getRate() + "%) : " + m(s));
        }
        p("============================================================");
    }

    // ============================================================ 21 POLYMORPHISM
    private static void demonstratePolymorphism() {
        int total = nInd + nCorp + nOff;
        if (total == 0) { p("  Register at least one taxpayer or officer first (options 1-3)."); return; }
        TaxParty[] parties = new TaxParty[total];
        int k = 0;
        for (int i = 0; i < nInd; i++) parties[k++] = INDIVIDUALS[i];
        for (int i = 0; i < nCorp; i++) parties[k++] = CORPORATES[i];
        for (int i = 0; i < nOff; i++) parties[k++] = OFFICERS[i];
        p("\n--- TaxParty[] : one reference type, many runtime behaviours ---");
        for (int i = 0; i < parties.length; i++) {
            TaxParty tp = parties[i];
            p("  [" + tp.getClass().getSimpleName() + "]");
            p("    getDisplayName()    -> " + tp.getDisplayName());
            p("    getRoleDescription()-> " + tp.getRoleDescription());
            p("    getSummary()        -> " + tp.getSummary());
            p("    isActive()          -> " + tp.isActive());
            if (tp instanceof RegisteredTaxpayer) p("    (RegisteredTaxpayer) annual turnover -> " + m(((RegisteredTaxpayer) tp).getAnnualTurnover()));
            if (tp instanceof RevenueOfficer) p("    (RevenueOfficer) can approve 1000.00? -> " + ((RevenueOfficer) tp).canApprove(new BigDecimal("1000.00")));
        }
        int n = total + nTax + nObl + nDecl + nAss + nPay + nPen + nRef + nClr;
        Identifiable[] all = new Identifiable[n];
        k = 0;
        for (int i = 0; i < parties.length; i++) all[k++] = parties[i];
        for (int i = 0; i < nTax; i++) all[k++] = TAXTYPES[i];
        for (int i = 0; i < nObl; i++) all[k++] = OBLIGATIONS[i];
        for (int i = 0; i < nDecl; i++) all[k++] = DECLARATIONS[i];
        for (int i = 0; i < nAss; i++) all[k++] = ASSESSMENTS[i];
        for (int i = 0; i < nPay; i++) all[k++] = PAYMENTS[i];
        for (int i = 0; i < nPen; i++) all[k++] = PENALTIES[i];
        for (int i = 0; i < nRef; i++) all[k++] = REFUNDS[i];
        for (int i = 0; i < nClr; i++) all[k++] = CLEARANCES[i];
        p("\n--- Identifiable[] : parties and documents through one interface ---");
        for (int i = 0; i < all.length; i++) {
            String ok;
            try {
                ((Validatable) all[i]).validate();   // second interface, same object
                ok = "valid";
            } catch (ValidationException e) {
                ok = "INVALID: " + e.getMessage();
            }
            p("  " + all[i].getClass().getSimpleName() + " | id=" + all[i].getId() + " | " + all[i].getDisplayName() + " | active=" + all[i].isActive() + " | " + ok);
        }
    }

    // ============================================================ MENU
    private static void printMenu() {
        p("\n================ TAX ADMINISTRATION MANAGEMENT ================");
        p(" 1 Register Individual Taxpayer     12 Record Tax Payment");
        p(" 2 Register Corporate Taxpayer      13 Calculate / Record Penalty");
        p(" 3 Register Revenue Officer         14 Request / Approve Refund");
        p(" 4 Register Tax Type                15 Request / Issue Tax Clearance");
        p(" 5 Create Tax Obligation            16 Search Record by ID / TIN");
        p(" 6 File Tax Declaration             17 Update Eligible Record");
        p(" 7 Assess Declaration               18 View Taxpayer Statement");
        p(" 8 Confirm Assessment               19 View Outstanding Balances");
        p(" 9 View All Records                 20 View Tax Reports");
        p("10 View Declaration History         21 Demonstrate Polymorphism");
        p("11 View Assessment History           0 Exit");
    }

    private static boolean dispatch(int c) {
        switch (c) {
            case 1: registerIndividual(); break;
            case 2: registerCorporate(); break;
            case 3: registerOfficer(); break;
            case 4: registerTaxType(); break;
            case 5: createObligation(); break;
            case 6: fileDeclaration(); break;
            case 7: assessDeclaration(); break;
            case 8: confirmAssessment(); break;
            case 9: viewAllRecords(); break;
            case 10: declarationHistory(); break;
            case 11: assessmentHistory(); break;
            case 12: recordPayment(); break;
            case 13: recordPenalty(); break;
            case 14: refundMenu(); break;
            case 15: requestClearance(); break;
            case 16: searchRecord(); break;
            case 17: updateMenu(); break;
            case 18: taxpayerStatement(); break;
            case 19: outstandingBalances(); break;
            case 20: taxReports(); break;
            case 21: demonstratePolymorphism(); break;
            case 0: return false;
            default: p("  !! Unknown menu option " + c + ". Choose a number from the menu.");
        }
        return true;
    }

    public static void main(String[] args) {
        p("TAX ADMINISTRATION MANAGEMENT SYSTEM - teaching simulation. All rates/amounts are FICTIONAL, not tax law.");
        boolean running = true;
        while (running) {
            printMenu();
            String in = ask("Select option: ").trim();
            int choice;
            try {
                choice = Integer.parseInt(in);
            } catch (NumberFormatException e) {
                p("  !! '" + in + "' is not a valid menu number.");
                continue;
            }
            try {
                running = dispatch(choice);
            } catch (RuntimeException e) {
                p("  !! The action could not be completed (" + e.getClass().getSimpleName() + "). Nothing was changed; back to the menu.");
            }
        }
        p("Goodbye.");
    }
}
