package dao;

import adt.ListInterface;
import adt.ArrayList; // Assuming you're using a custom ArrayList, not java.util.ArrayList
import entity.MedicalTreatment;

/**
 *
 * @author Wen Zhan
 */


public class MedicalTreatmentInitializer {
    
    public static ListInterface<MedicalTreatment> initializeSampleTreatments() {
        ListInterface<MedicalTreatment> treatmentList = new ArrayList<>();

        treatmentList.add(new MedicalTreatment(
            "T001", "P001", "Flu", "Prescribed medication", 
            "2025-07-01", "D001", "Completed", 55.0, "Recovered in 3 days"
        ));

        treatmentList.add(new MedicalTreatment(
            "T002", "P002", "Sprained Ankle", "Applied ice and compression bandage", 
            "2025-07-10", "D002", "Ongoing", 120.0, "Follow-up in one week"
        ));

        treatmentList.add(new MedicalTreatment(
            "T003", "P001", "Migraine", "Provided pain relief medication", 
            "2025-07-20", "D003", "Follow-up Required", 75.5, "Monitor for recurrence"
        ));

        treatmentList.add(new MedicalTreatment(
            "T004", "P003", "Routine Checkup", "Vitals checked, all normal", 
            "2025-07-28", "D001", "Completed", 30.0, "Healthy"
        ));

        return treatmentList;
    }
}
