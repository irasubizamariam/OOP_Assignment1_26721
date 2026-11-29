# AUCA_ID - Tax Administration Management System (TAMS)

Java/OOP practical assignment. Teaching simulation only: all rates, deadlines and amounts are fictional.

## Build and run
```
mkdir out
javac -d out $(find src -name '*.java')
java -cp out com.auca.main.Main
```

## Package tree
- com.auca.interfaces: Identifiable, Validatable
- com.auca.abstracts: TaxParty, RegisteredTaxpayer
- com.auca.individualtaxpayer / corporatetaxpayer / revenueofficer / taxtype / taxobligation /
  taxdeclaration / taxassessment / taxpayment / penalty / taxrefund / taxclearance: one concrete class each
- com.auca.exceptions: 9 custom exceptions
- com.auca.main: Main (menu, four-step form engine, array storage)

Storage is fixed-size typed arrays with counters (no collections). One shared Scanner using nextLine() only.
