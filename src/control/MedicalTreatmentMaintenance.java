package control;

import adt.ListInterface;
import adt.ArrayList;
import boundary.MedicalTreatmentUI;
import dao.MedicalTreatmentDAO;
import entity.MedicalTreatment;
import utility.MessageUI;
import java.io.FileOutputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 *
 * @author Wen Zhan
 */


public class MedicalTreatmentMaintenance {
    private MedicalTreatmentDAO treatmentDAO = new MedicalTreatmentDAO();
    private MedicalTreatmentUI treatmentUI = new MedicalTreatmentUI();
    private ListInterface<MedicalTreatment> treatmentList;
    
    public MedicalTreatmentMaintenance() {
        MessageUI.displayLoadingMessage();
        treatmentList = treatmentDAO.retrieveFromFile();
        
        if (treatmentList == null) {
            treatmentList = new ArrayList<>();
            initializeDefaultData();
        }
    }
    
    private void initializeDefaultData() {
        treatmentList.add(new MedicalTreatment("T001", "P001", "Common Cold", "Rest and medication", "2024-07-01"));
        treatmentList.add(new MedicalTreatment("T002", "P002", "Hypertension", "Blood pressure medication", "2024-07-15"));
        treatmentList.add(new MedicalTreatment("T003", "P001", "Follow-up", "Check blood pressure", "2024-07-25"));
        
        treatmentDAO.saveToFile(treatmentList);
        MessageUI.displayInfoMessage("Default treatment records initialized.");
    }
    
    public void runTreatmentModule() {
        MessageUI.displayWelcomeMessage();
        
        int choice;
        do {
            choice = treatmentUI.getMenuChoice();
            processMenuChoice(choice);
        } while (choice != 0);
    }
    
    private void processMenuChoice(int choice) {
        try {
            switch (choice) {
                case 1:
                    addNewTreatment();
                    break;
                case 2:
                    displayAllTreatments();
                    break;
                case 3:
                    searchTreatmentByPatientId();
                    break;
                case 4:
                    searchTreatmentById();
                    break;
                case 5:
                    updateTreatment();
                    break;
                case 6:
                    deleteTreatment();
                    break;
                case 7:
                    displayPatientHistory();
                    break;
                case 8:
                    generateTreatmentReport();
                    break;
                case 9:
                    exportTreatmentsToCSV();
                    break;
                case 10:
                    importTreatmentsFromCSV();
                    break;
                case 11:
                    displayFileInfo();
                    break;
                case 0:
                    saveAndExit();
                    break;
                default:
                    MessageUI.displayInvalidChoiceMessage();
            }
        } catch (Exception e) {
            MessageUI.displayErrorMessage("An error occurred: " + e.getMessage());
        }
    }
    
    private void addNewTreatment() {
        try {
            MedicalTreatment treatment = treatmentUI.inputTreatmentDetails();
            
            if (treatment != null && validateTreatment(treatment)) {
                // Check for duplicate treatment ID
                if (findTreatmentById(treatment.getTreatmentID()) != null) {
                    MessageUI.displayErrorMessage("Treatment ID already exists!");
                    return;
                }
                
                boolean success = treatmentList.add(treatment);
                if (success && treatmentDAO.saveToFile(treatmentList)) {
                    MessageUI.displaySuccessMessage("Treatment record added successfully!");
                } else {
                    MessageUI.displayErrorMessage("Failed to save treatment data!");
                    MessageUI.displayAddFailedMessage();
                }
            } else {
                MessageUI.displayErrorMessage("Invalid treatment data provided!");
            }
        } catch (Exception e) {
            MessageUI.displayErrorMessage("Error adding treatment: " + e.getMessage());
        }
    }
    
    private boolean validateTreatment(MedicalTreatment treatment) {
        if (treatment.getTreatmentID() == null || treatment.getTreatmentID().trim().isEmpty()) return false;
        if (treatment.getPatientID() == null || treatment.getPatientID().trim().isEmpty()) return false;
        if (treatment.getDiagnosis() == null || treatment.getDiagnosis().trim().isEmpty()) return false;
        return true;
    }
    
    private void searchTreatmentByPatientId() {
        String patientId = treatmentUI.inputPatientIdForSearch();
        
        if (patientId != null && !patientId.trim().isEmpty()) {
            ListInterface<MedicalTreatment> patientTreatments = new ArrayList<>();
            
            for (int i = 1; i <= treatmentList.getNumberOfEntries(); i++) {
                MedicalTreatment treatment = treatmentList.getEntry(i);
                if (treatment.getPatientID().equalsIgnoreCase(patientId.trim())) {
                    patientTreatments.add(treatment);
                }
            }
            
            if (patientTreatments.getNumberOfEntries() == 0) {
                MessageUI.displayNoRecordsMessage();
            } else {
                treatmentUI.displaySearchResults(patientTreatments, "Patient ID: " + patientId);
            }
        }
    }
    
    private void searchTreatmentById() {
        String treatmentId = treatmentUI.inputTreatmentIdForSearch();
        
        if (treatmentId != null && !treatmentId.trim().isEmpty()) {
            MedicalTreatment treatment = findTreatmentById(treatmentId.trim());
            if (treatment != null) {
                treatmentUI.displaySingleTreatment(treatment);
            } else {
                MessageUI.displayNoRecordsMessage();
            }
        }
    }
    
    private MedicalTreatment findTreatmentById(String treatmentId) {
        for (int i = 1; i <= treatmentList.getNumberOfEntries(); i++) {
            MedicalTreatment treatment = treatmentList.getEntry(i);
            if (treatment.getTreatmentID().equalsIgnoreCase(treatmentId)) {
                return treatment;
            }
        }
        return null;
    }
    
    private void updateTreatment() {
        String treatmentId = treatmentUI.inputTreatmentIdForUpdate();
        
        if (treatmentId != null && !treatmentId.trim().isEmpty()) {
            MedicalTreatment existingTreatment = findTreatmentById(treatmentId.trim());
            
            if (existingTreatment != null) {
                MedicalTreatment updatedTreatment = treatmentUI.inputUpdatedTreatmentDetails(existingTreatment);
                
                if (updatedTreatment != null && validateTreatment(updatedTreatment)) {
                    // Find and replace the treatment
                    for (int i = 1; i <= treatmentList.getNumberOfEntries(); i++) {
                        if (treatmentList.getEntry(i).getTreatmentID().equalsIgnoreCase(treatmentId.trim())) {
                            treatmentList.replace(i, updatedTreatment);
                            
                            if (treatmentDAO.saveToFile(treatmentList)) {
                                MessageUI.displayUpdateSuccessMessage();
                            } else {
                                MessageUI.displayErrorMessage("Failed to save updated treatment data!");
                            }
                            return;
                        }
                    }
                }
            } else {
                MessageUI.displayNoRecordsMessage();
            }
        }
    }
    
    private void deleteTreatment() {
        String treatmentId = treatmentUI.inputTreatmentIdForDeletion();
        
        if (treatmentId != null && !treatmentId.trim().isEmpty()) {
            for (int i = 1; i <= treatmentList.getNumberOfEntries(); i++) {
                MedicalTreatment treatment = treatmentList.getEntry(i);
                if (treatment.getTreatmentID().equalsIgnoreCase(treatmentId.trim())) {
                    if (treatmentUI.confirmDeletion(treatment)) {
                        treatmentList.remove(i);
                        
                        if (treatmentDAO.saveToFile(treatmentList)) {
                            MessageUI.displayDeleteSuccessMessage();
                        } else {
                            MessageUI.displayErrorMessage("Failed to save after deletion!");
                        }
                    } else {
                        MessageUI.displayInfoMessage("Deletion cancelled.");
                    }
                    return;
                }
            }
            MessageUI.displayNoRecordsMessage();
        }
    }
    
    private void displayPatientHistory() {
        String patientId = treatmentUI.inputPatientIdForHistory();
        
        if (patientId != null && !patientId.trim().isEmpty()) {
            ListInterface<MedicalTreatment> patientTreatments = new ArrayList<>();
            
            for (int i = 1; i <= treatmentList.getNumberOfEntries(); i++) {
                MedicalTreatment treatment = treatmentList.getEntry(i);
                if (treatment.getPatientID().equalsIgnoreCase(patientId.trim())) {
                    patientTreatments.add(treatment);
                }
            }
            
            if (patientTreatments.getNumberOfEntries() == 0) {
                MessageUI.displayNoRecordsMessage();
            } else {
                treatmentUI.displayTreatmentHistory(patientTreatments, patientId);
            }
        }
    }
    
    private void generateTreatmentReport() {
        if (treatmentList.getNumberOfEntries() == 0) {
            MessageUI.displayNoRecordsMessage();
            return;
        }
        
        int totalTreatments = treatmentList.getNumberOfEntries();
        int uniquePatients = countUniquePatients();
        
        StringBuilder report = new StringBuilder();
        report.append("=== MEDICAL TREATMENT REPORT ===\n\n");
        report.append("Total Treatments: ").append(totalTreatments).append("\n");
        report.append("Unique Patients: ").append(uniquePatients).append("\n");
        report.append("Average Treatments per Patient: ");
        report.append(String.format("%.2f", (double) totalTreatments / uniquePatients)).append("\n\n");
        report.append("=== DIAGNOSIS SUMMARY ===\n\n");
        report.append(generateDiagnosisSummary());
        
        treatmentUI.displayReport(report.toString());
    }
    
    private int countUniquePatients() {
        ListInterface<String> uniquePatients = new ArrayList<>();
        
        for (int i = 1; i <= treatmentList.getNumberOfEntries(); i++) {
            String patientId = treatmentList.getEntry(i).getPatientID();
            boolean found = false;
            
            for (int j = 1; j <= uniquePatients.getNumberOfEntries(); j++) {
                if (uniquePatients.getEntry(j).equalsIgnoreCase(patientId)) {
                    found = true;
                    break;
                }
            }
            
            if (!found) {
                uniquePatients.add(patientId);
            }
        }
        
        return uniquePatients.getNumberOfEntries();
    }
    
    private String generateDiagnosisSummary() {
        ListInterface<String> diagnoses = new ArrayList<>();
        ListInterface<Integer> counts = new ArrayList<>();
        
        for (int i = 1; i <= treatmentList.getNumberOfEntries(); i++) {
            String diagnosis = treatmentList.getEntry(i).getDiagnosis();
            boolean found = false;
            
            for (int j = 1; j <= diagnoses.getNumberOfEntries(); j++) {
                if (diagnoses.getEntry(j).equalsIgnoreCase(diagnosis)) {
                    counts.replace(j, counts.getEntry(j) + 1);
                    found = true;
                    break;
                }
            }
            
            if (!found) {
                diagnoses.add(diagnosis);
                counts.add(1);
            }
        }
        
        StringBuilder summary = new StringBuilder();
        for (int i = 1; i <= diagnoses.getNumberOfEntries(); i++) {
            summary.append(diagnoses.getEntry(i)).append(": ").append(counts.getEntry(i)).append(" cases\n");
        }
        
        return summary.toString();
    }
    
    private void displayAllTreatments() {
        if (treatmentList.getNumberOfEntries() == 0) {
            MessageUI.displayNoRecordsMessage();
        } else {
            treatmentUI.listAllTreatments("All Medical Treatments");
        }
    }
    
    private void saveAndExit() {
        try {
            if (treatmentDAO.saveToFile(treatmentList)) {
                MessageUI.displaySuccessMessage("Treatment data saved successfully.");
            } else {
                MessageUI.displayErrorMessage("Warning: Failed to save some data!");
            }
        } catch (Exception e) {
            MessageUI.displayErrorMessage("Error saving data: " + e.getMessage());
        }
    }
    
    private void exportTreatmentsToCSV() {
        try {
            if (treatmentDAO.exportToCSV(treatmentList)) {
                MessageUI.displayExportSuccessMessage();
            } else {
                MessageUI.displayErrorMessage("Export failed!");
            }
        } catch (Exception e) {
            MessageUI.displayErrorMessage("Error during export: " + e.getMessage());
        }
    }
    
    private void importTreatmentsFromCSV() {
        try {
            String filePath = treatmentUI.inputCSVFilePath();
            ListInterface<MedicalTreatment> importedList = treatmentDAO.importFromCSV(filePath);
            
            if (importedList != null && importedList.getNumberOfEntries() > 0) {
                if (treatmentUI.confirmReplaceData()) {
                    treatmentList = importedList;
                    treatmentDAO.saveToFile(treatmentList);
                    treatmentUI.displayImportSuccess(importedList.getNumberOfEntries());
                }
            } else {
                MessageUI.displayErrorMessage("No valid data found in the CSV file.");
            }
        } catch (Exception e) {
            MessageUI.displayErrorMessage("Error during import: " + e.getMessage());
        }
    }
    
    private void displayFileInfo() {
        try {
            String fileInfo = treatmentDAO.getFileInfo();
            treatmentUI.displayFileInformation(fileInfo);
        } catch (Exception e) {
            MessageUI.displayErrorMessage("Error retrieving file information: " + e.getMessage());
        }
    }
    
    // Additional utility methods
    public ListInterface<MedicalTreatment> searchTreatments(String criteria, String value) {
        ListInterface<MedicalTreatment> results = new ArrayList<>();
        
        for (int i = 1; i <= treatmentList.getNumberOfEntries(); i++) {
            MedicalTreatment treatment = treatmentList.getEntry(i);
            boolean matches = false;
            
            switch (criteria.toUpperCase()) {
                case "PATIENT_ID":
                    matches = treatment.getPatientID().equalsIgnoreCase(value);
                    break;
                case "TREATMENT_ID":
                    matches = treatment.getTreatmentID().equalsIgnoreCase(value);
                    break;
                case "DIAGNOSIS":
                    matches = treatment.getDiagnosis().toLowerCase().contains(value.toLowerCase());
                    break;
                case "STATUS":
                    matches = treatment.getStatus().equalsIgnoreCase(value);
                    break;
                case "DOCTOR_ID":
                    matches = treatment.getDoctorID().equalsIgnoreCase(value);
                    break;
            }
            
            if (matches) {
                results.add(treatment);
            }
        }
        
        return results;
    }
    
    public ListInterface<MedicalTreatment> getTreatmentsRequiringFollowUp() {
        ListInterface<MedicalTreatment> followUpTreatments = new ArrayList<>();
        
        for (int i = 1; i <= treatmentList.getNumberOfEntries(); i++) {
            MedicalTreatment treatment = treatmentList.getEntry(i);
            if (treatment.requiresFollowUp()) {
                followUpTreatments.add(treatment);
            }
        }
        
        return followUpTreatments;
    }
    
    public String getTreatmentStatistics() {
        if (treatmentList.getNumberOfEntries() == 0) {
            return "No treatment data available.";
        }
        
        int total = treatmentList.getNumberOfEntries();
        int ongoing = 0, completed = 0, followUp = 0, cancelled = 0;
        double totalCost = 0.0;
        
        for (int i = 1; i <= treatmentList.getNumberOfEntries(); i++) {
            MedicalTreatment treatment = treatmentList.getEntry(i);
            totalCost += treatment.getCost();
            String status = treatment.getStatus();
            
            switch (status) {
                case "Ongoing":
                    ongoing++;
                    break;
                case "Completed":
                    completed++;
                    break;
                case "Follow-up Required":
                    followUp++;
                    break;
                case "Cancelled":
                    cancelled++;
                    break;
            }
        }
        
        StringBuilder stats = new StringBuilder();
        stats.append("=== TREATMENT STATISTICS ===\n");
        stats.append("Total Treatments: ").append(total).append("\n");
        stats.append("Ongoing: ").append(ongoing).append("\n");
        stats.append("Completed: ").append(completed).append("\n");
        stats.append("Follow-up Required: ").append(followUp).append("\n");
        stats.append("Cancelled: ").append(cancelled).append("\n");
        stats.append("Total Cost: RM ").append(String.format("%.2f", totalCost)).append("\n");
        stats.append("Average Cost per Treatment: RM ").append(String.format("%.2f", totalCost / total)).append("\n");
        
        return stats.toString();
    }
    
    public void backupData() {
        try {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String backupFileName = "treatments_backup_" + timestamp + ".dat";
            
            ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(backupFileName));
            oos.writeObject(treatmentList);
            oos.close();
            
            MessageUI.displaySuccessMessage("Data backed up to: " + backupFileName);
        } catch (Exception e) {
            MessageUI.displayErrorMessage("Backup failed: " + e.getMessage());
        }
    }
    
    public String performDataIntegrityCheck() {
        int totalRecords = treatmentList.getNumberOfEntries();
        int validRecords = 0;
        int invalidRecords = 0;
        StringBuilder issues = new StringBuilder();
        
        for (int i = 1; i <= treatmentList.getNumberOfEntries(); i++) {
            MedicalTreatment treatment = treatmentList.getEntry(i);
            if (treatment.isValidTreatment()) {
                validRecords++;
            } else {
                invalidRecords++;
                issues.append("Record ").append(i).append(": Invalid treatment - ").append(treatment.getTreatmentID()).append("\n");
            }
        }
        
        StringBuilder report = new StringBuilder();
        report.append("=== DATA INTEGRITY REPORT ===\n");
        report.append("Total Records: ").append(totalRecords).append("\n");
        report.append("Valid Records: ").append(validRecords).append("\n");
        report.append("Invalid Records: ").append(invalidRecords).append("\n\n");
        
        if (invalidRecords > 0) {
            report.append("Issues Found:\n").append(issues);
        } else {
            report.append("All records are valid!\n");
        }
        
        return report.toString();
    }
    
    // Getter methods
    public ListInterface<MedicalTreatment> getAllTreatments() {
        return treatmentList;
    }
    
    public ListInterface<MedicalTreatment> getTreatmentsByPatientId(String patientId) {
        ListInterface<MedicalTreatment> patientTreatments = new ArrayList<>();
        
        for (int i = 1; i <= treatmentList.getNumberOfEntries(); i++) {
            MedicalTreatment treatment = treatmentList.getEntry(i);
            if (treatment.getPatientID().equalsIgnoreCase(patientId)) {
                patientTreatments.add(treatment);
            }
        }
        
        return patientTreatments;
    }
    
    public static void main(String[] args) {
        MedicalTreatmentMaintenance maintenance = new MedicalTreatmentMaintenance();
        maintenance.runTreatmentModule();
    }
}