package helpdesk.model;

/** The offices and academic units a requester can belong to. Stored as "CODE - Full name". */
public final class Departments {
    public static final String PLACEHOLDER = "-- Select department --";

    public static final String[] ALL = {
        // Academic departments and program units
        "BED - Basic Education Department", "ELEM - Elementary Department", "JHS - Junior High School",
        "SHS - Senior High School", "CBA - College of Business and Accountancy", "CCS - College of Computer Studies",
        "CCJ - College of Criminal Justice", "CCA - College of Customs Administration", "COE - College of Engineering",
        "CHM - College of Hospitality Management", "CHTM - College of Hospitality and Tourism Management",
        "CME - College of Maritime Education", "CN - College of Nursing", "CTE - College of Teacher Education",
        "GRAD - Graduate Programs", "NSTP - National Service Training Program", "PE - Physical Education Department",
        // Administrative, finance and support offices
        "ACCT - Accounting Office", "ALUMNI - Alumni Affairs Office",
        "CARES - Community Awareness, Relations, and Extension Services", "CASHIER - Cashier's Office",
        "CLINIC - Medical and Dental Clinic", "CSU - Civil Security Unit", "EDP - Electronic Data Processing",
        "GAD - Gender and Development Office", "GUIDANCE - Guidance Center", "HR - Human Resources Department",
        "LEGAL - Legal Office", "LIB - Library", "MAINT - Maintenance and Building Superintendent",
        "PROP - Property Custodian", "QA - Quality Assurance Office", "REG - Registrar's Office",
        "RES - Research Office", "SAO - Student Affairs Office", "SCHOLAR - Scholarship Office",
        "STO - Shipboard Training Office"
    };

    private Departments() { }

    public static boolean isValid(String department) {
        for (String d : ALL) if (d.equals(department)) return true;
        return false;
    }

    /** The items for a combo box: the placeholder first, then every department. */
    public static String[] comboItems() {
        String[] items = new String[ALL.length + 1];
        items[0] = PLACEHOLDER;
        System.arraycopy(ALL, 0, items, 1, ALL.length);
        return items;
    }
}
