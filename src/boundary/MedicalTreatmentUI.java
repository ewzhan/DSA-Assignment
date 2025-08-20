package boundary;

import adt.ListInterface;
import entity.MedicalTreatment;
import utility.MessageUI;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.InputMismatchException;
import java.util.Scanner;

/**
 *
 * @author Wen Zhan
 */


public class MedicalTreatmentUI {
    private Scanner scanner = new Scanner(System.in);
    private static final String MENU_SEPARATOR = "=".repeat(50);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    // Enhanced menu with all new options
    public int getMenuChoice() {
        int choice = -1;
        boolean valid = false;
        
        while (!valid) {
            try {
                displayMenu();
                System.out.print("Enter your choice (0-11): ");
                choice = scanner.nextInt();
                scanner.nextLine(); // consume leftover newline
                
                if (choice >= 0 && choice <= 11) {
                    valid = true;
                } else {
                    MessageUI.displayErrorMessage("Invalid choice. Please enter a number between 0 and 11.");
                }
            } catch (InputMismatchException e) {
                MessageUI.displayErrorMessage("Invalid input. Please enter a valid number.");
                scanner.nextLine(); // Clear invalid input
            }
        }
        return choice;
    }
    
    private void displayMenu() {
        System.out.println("\n" + MENU_SEPARATOR);
        System.out.println("      MEDICAL TREATMENT MANAGEMENT");
        System.out.println(MENU_SEPARATOR);
        System.out.println("1.  Add New Treatment Record");
        System.out.println("2.  Display All Treatments");
        System.out.println("3.  Search by Patient ID");
        System.out.println("4.  Search by Treatment ID");
        System.out.println("5.  Update Treatment Record");
        System.out.println("6.  Delete Treatment Record");
        System.out.println("7.  Display Treatment History");
        System.out.println("8.  Generate Treatment Report");
        System.out.println("9.  Export Data to CSV");
        System.out.println("10. Import Data from CSV");
        System.out.println("11. Display File Information");
        System.out.println("0.  Return to Main Menu");
        System.out.println(MENU_SEPARATOR);
    }
    
    // Enhanced input method with validation
    public MedicalTreatment inputTreatmentDetails() {
        System.out.println("\n--- Add New Treatment Record ---");
        
        try {
            // Treatment ID with validation
            String treatmentID = inputTreatmentID();
            if (treatmentID == null) return null;
            
            // Patient ID with validation
            String patientID = inputPatientID();
            if (patientID == null) return null;
            
            // Diagnosis
            String diagnosis = inputDiagnosis();
            if (diagnosis == null) return null;
            
            // Treatment details
            String treatmentDetails = inputTreatmentDetailsField();
            if (treatmentDetails == null) return null;
            
            // Date with validation
            String date = inputDate();
            
            // Optional fields
            String doctorID = inputDoctorID();
            String status = inputStatus();
            double cost = inputCost();
            String notes = inputNotes();
            
            return new MedicalTreatment(treatmentID, patientID, diagnosis, treatmentDetails, 
                                       date, doctorID, status, cost, notes);
                                       
        } catch (Exception e) {
            MessageUI.displayErrorMessage("Error creating treatment record: " + e.getMessage());
            return null;
        }
    }
    
    // Individual input methods with validation
    private String inputTreatmentID() {
        while (true) {
            System.out.print("Enter Treatment ID (max 10 chars, e.g., T001): ");
            String input = scanner.nextLine().trim();
            
            if (input.isEmpty()) {
                MessageUI.displayErrorMessage("Treatment ID cannot be empty.");
                continue;
            }
            
            if (input.length() > MedicalTreatment.MAX_TREATMENT_ID_LENGTH) {
                MessageUI.displayErrorMessage("Treatment ID cannot exceed " + 
                    MedicalTreatment.MAX_TREATMENT_ID_LENGTH + " characters.");
                continue;
            }
            
            return input.toUpperCase();
        }
    }
    
    private String inputPatientID() {
        while (true) {
            System.out.print("Enter Patient ID (max 10 chars, e.g., P001): ");
            String input = scanner.nextLine().trim();
            
            if (input.isEmpty()) {
                MessageUI.displayErrorMessage("Patient ID cannot be empty.");
                continue;
            }
            
            if (input.length() > MedicalTreatment.MAX_PATIENT_ID_LENGTH) {
                MessageUI.displayErrorMessage("Patient ID cannot exceed " + 
                    MedicalTreatment.MAX_PATIENT_ID_LENGTH + " characters.");
                continue;
            }
            
            return input.toUpperCase();
        }
    }
    
    private String inputDiagnosis() {
        System.out.print("Enter Diagnosis (max 100 chars): ");
        String input = scanner.nextLine().trim();
        
        if (input.length() > MedicalTreatment.MAX_DIAGNOSIS_LENGTH) {
            MessageUI.displayErrorMessage("Diagnosis too long. Truncating to " + 
                MedicalTreatment.MAX_DIAGNOSIS_LENGTH + " characters.");
            input = input.substring(0, MedicalTreatment.MAX_DIAGNOSIS_LENGTH);
        }
        
        return input;
    }
    
    private String inputTreatmentDetailsField() {
        System.out.print("Enter Treatment Details (max 200 chars): ");
        String input = scanner.nextLine().trim();
        
        if (input.length() > MedicalTreatment.MAX_TREATMENT_DETAILS_LENGTH) {
            MessageUI.displayErrorMessage("Treatment details too long. Truncating to " + 
                MedicalTreatment.MAX_TREATMENT_DETAILS_LENGTH + " characters.");
            input = input.substring(0, MedicalTreatment.MAX_TREATMENT_DETAILS_LENGTH);
        }
        
        return input;
    }
    
    private String inputDate() {
        while (true) {
            System.out.print("Enter Date (YYYY-MM-DD) or press Enter for today: ");
            String input = scanner.nextLine().trim();
            
            if (input.isEmpty()) {
                return LocalDate.now().format(DATE_FORMATTER);
            }
            
            if (MedicalTreatment.isValidDate(input)) {
                return input;
            } else {
                MessageUI.displayErrorMessage("Invalid date format. Please use YYYY-MM-DD format.");
                System.out.println("Example: " + LocalDate.now().format(DATE_FORMATTER));
            }
        }
    }
    
    private String inputDoctorID() {
        System.out.print("Enter Doctor ID (optional, press Enter to skip): ");
        return scanner.nextLine().trim();
    }
    
    private String inputStatus() {
        System.out.println("Select Status:");
        System.out.println("1. Ongoing (default)");
        System.out.println("2. Completed");
        System.out.println("3. Follow-up Required");
        System.out.println("4. Cancelled");
        System.out.print("Enter choice (1-4) or press Enter for default: ");
        
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            return "Ongoing";
        }
        
        switch (input) {
            case "1": return "Ongoing";
            case "2": return "Completed";
            case "3": return "Follow-up Required";
            case "4": return "Cancelled";
            default: 
                MessageUI.displayErrorMessage("Invalid choice. Using default status: Ongoing");
                return "Ongoing";
        }
    }
    
    private double inputCost() {
        while (true) {
            try {
                System.out.print("Enter Treatment Cost (RM, press Enter for 0.00): ");
                String input = scanner.nextLine().trim();
                
                if (input.isEmpty()) {
                    return 0.0;
                }
                
                double cost = Double.parseDouble(input);
                if (cost < 0) {
                    MessageUI.displayErrorMessage("Cost cannot be negative.");
                    continue;
                }
                
                return cost;
            } catch (NumberFormatException e) {
                MessageUI.displayErrorMessage("Invalid cost format. Please enter a valid number.");
            }
        }
    }
    
    private String inputNotes() {
        System.out.print("Enter Additional Notes (optional): ");
        return scanner.nextLine().trim();
    }
    
    // Methods for search functionality
    public String inputPatientIdForSearch() {
        System.out.print("Enter Patient ID to search: ");
        return scanner.nextLine().trim();
    }
    
    public String inputTreatmentIdForSearch() {
        System.out.print("Enter Treatment ID to search: ");
        return scanner.nextLine().trim();
    }
    
    public String inputPatientIdForHistory() {
        System.out.print("Enter Patient ID to view treatment history: ");
        return scanner.nextLine().trim();
    }
    
    // Methods for update functionality
    public String inputTreatmentIdForUpdate() {
        System.out.print("Enter Treatment ID to update: ");
        return scanner.nextLine().trim();
    }
    
    public MedicalTreatment inputUpdatedTreatmentDetails(MedicalTreatment existingTreatment) {
        System.out.println("\n--- Update Treatment Record ---");
        System.out.println("Current details:");
        System.out.println(existingTreatment.toDetailedString());
        System.out.println("\nEnter new details (press Enter to keep current value):");
        
        try {
            // Keep the same treatment ID and patient ID
            String treatmentID = existingTreatment.getTreatmentID();
            String patientID = existingTreatment.getPatientID();
            
            // Update other fields
            String diagnosis = inputOptionalField("Diagnosis", existingTreatment.getDiagnosis());
            String treatmentDetails = inputOptionalField("Treatment Details", existingTreatment.getTreatmentDetails());
            String date = inputOptionalDate("Date", existingTreatment.getDate());
            String doctorID = inputOptionalField("Doctor ID", existingTreatment.getDoctorID());
            String status = inputOptionalStatus("Status", existingTreatment.getStatus());
            double cost = inputOptionalCost("Cost", existingTreatment.getCost());
            String notes = inputOptionalField("Notes", existingTreatment.getNotes());
            
            return new MedicalTreatment(treatmentID, patientID, diagnosis, treatmentDetails, 
                                       date, doctorID, status, cost, notes);
                                       
        } catch (Exception e) {
            MessageUI.displayErrorMessage("Error updating treatment record: " + e.getMessage());
            return null;
        }
    }
    
    private String inputOptionalField(String fieldName, String currentValue) {
        System.out.printf("Enter %s [%s]: ", fieldName, currentValue);
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? currentValue : input;
    }
    
    private String inputOptionalDate(String fieldName, String currentValue) {
        while (true) {
            System.out.printf("Enter %s (YYYY-MM-DD) [%s]: ", fieldName, currentValue);
            String input = scanner.nextLine().trim();
            
            if (input.isEmpty()) {
                return currentValue;
            }
            
            if (MedicalTreatment.isValidDate(input)) {
                return input;
            } else {
                MessageUI.displayErrorMessage("Invalid date format. Please use YYYY-MM-DD format.");
            }
        }
    }
    
    private String inputOptionalStatus(String fieldName, String currentValue) {
        System.out.printf("Enter %s [%s] (1-Ongoing, 2-Completed, 3-Follow-up, 4-Cancelled): ", 
                         fieldName, currentValue);
        String input = scanner.nextLine().trim();
        
        if (input.isEmpty()) {
            return currentValue;
        }
        
        switch (input) {
            case "1": return "Ongoing";
            case "2": return "Completed";
            case "3": return "Follow-up Required";
            case "4": return "Cancelled";
            default: return currentValue;
        }
    }
    
    private double inputOptionalCost(String fieldName, double currentValue) {
        while (true) {
            try {
                System.out.printf("Enter %s [%.2f]: ", fieldName, currentValue);
                String input = scanner.nextLine().trim();
                
                if (input.isEmpty()) {
                    return currentValue;
                }
                
                double cost = Double.parseDouble(input);
                if (cost < 0) {
                    MessageUI.displayErrorMessage("Cost cannot be negative.");
                    continue;
                }
                
                return cost;
            } catch (NumberFormatException e) {
                MessageUI.displayErrorMessage("Invalid cost format. Please enter a valid number.");
            }
        }
    }
    
    // Methods for delete functionality
    public String inputTreatmentIdForDeletion() {
        System.out.print("Enter Treatment ID to delete: ");
        return scanner.nextLine().trim();
    }
    
    public boolean confirmDeletion(MedicalTreatment treatment) {
        System.out.println("\n--- Confirm Deletion ---");
        System.out.println("You are about to delete:");
        System.out.println(treatment.toDetailedString());
        
        while (true) {
            System.out.print("Are you sure you want to delete this record? (Y/N): ");
            String response = scanner.nextLine().trim().toUpperCase();
            
            if ("Y".equals(response) || "YES".equals(response)) {
                return true;
            } else if ("N".equals(response) || "NO".equals(response)) {
                return false;
            } else {
                MessageUI.displayErrorMessage("Please enter Y for Yes or N for No.");
            }
        }
    }
    
    // Methods for CSV functionality
    public String inputCSVFilePath() {
        System.out.print("Enter CSV file path to import: ");
        return scanner.nextLine().trim();
    }
    
    public boolean confirmReplaceData() {
        while (true) {
            System.out.print("Replace existing data with imported data? (Y/N): ");
            String response = scanner.nextLine().trim().toUpperCase();
            
            if ("Y".equals(response) || "YES".equals(response)) {
                return true;
            } else if ("N".equals(response) || "NO".equals(response)) {
                return false;
            } else {
                MessageUI.displayErrorMessage("Please enter Y for Yes or N for No.");
            }
        }
    }
    
    // Display methods
    public void listAllTreatments(String treatmentList) {
        System.out.println("\n" + MedicalTreatment.getTableSeparator());
        System.out.println("                    TREATMENT RECORDS");
        System.out.println(MedicalTreatment.getTableSeparator());
        System.out.println(treatmentList);
        pauseForUser();
    }
    
    public void displaySingleTreatment(MedicalTreatment treatment) {
        System.out.println("\n--- Treatment Details ---");
        System.out.println(treatment.toDetailedString());
        pauseForUser();
    }
    
    public void displayTreatmentHistory(ListInterface<MedicalTreatment> treatments, String patientId) {
        System.out.println("\n" + MedicalTreatment.getTableSeparator());
        System.out.println("              TREATMENT HISTORY FOR PATIENT: " + patientId);
        System.out.println(MedicalTreatment.getTableSeparator());
        System.out.println(MedicalTreatment.getTableHeader());
        System.out.println(MedicalTreatment.getTableSeparator());
        
        for (int i = 1; i <= treatments.getNumberOfEntries(); i++) {
            System.out.println(treatments.getEntry(i).toString());
        }
        
        System.out.println(MedicalTreatment.getTableSeparator());
        System.out.println("Total treatments found: " + treatments.getNumberOfEntries());
        pauseForUser();
    }
    
    public void displayTreatmentReport(ListInterface<MedicalTreatment> treatments) {
        System.out.println("\n" + MENU_SEPARATOR);
        System.out.println("                TREATMENT REPORT");
        System.out.println(MENU_SEPARATOR);
        
        if (treatments.isEmpty()) {
            System.out.println("No treatment records found.");
            pauseForUser();
            return;
        }
        
        // Statistics calculations
        int totalTreatments = treatments.getNumberOfEntries();
        int ongoingTreatments = 0;
        int completedTreatments = 0;
        int followUpTreatments = 0;
        int cancelledTreatments = 0;
        double totalCost = 0.0;
        
        for (int i = 1; i <= totalTreatments; i++) {
            MedicalTreatment treatment = treatments.getEntry(i);
            String status = treatment.getStatus();
            
            switch (status) {
                case "Ongoing":
                    ongoingTreatments++;
                    break;
                case "Completed":
                    completedTreatments++;
                    break;
                case "Follow-up Required":
                    followUpTreatments++;
                    break;
                case "Cancelled":
                    cancelledTreatments++;
                    break;
            }
            
            totalCost += treatment.getCost();
        }
        
        // Display statistics
        System.out.println("TREATMENT STATISTICS:");
        System.out.println("-".repeat(30));
        System.out.printf("Total Treatments:        %d\n", totalTreatments);
        System.out.printf("Ongoing Treatments:      %d\n", ongoingTreatments);
        System.out.printf("Completed Treatments:    %d\n", completedTreatments);
        System.out.printf("Follow-up Required:      %d\n", followUpTreatments);
        System.out.printf("Cancelled Treatments:    %d\n", cancelledTreatments);
        System.out.println("-".repeat(30));
        System.out.printf("Total Cost:             RM %.2f\n", totalCost);
        System.out.printf("Average Cost:           RM %.2f\n", totalCost / totalTreatments);
        System.out.println(MENU_SEPARATOR);
        
        pauseForUser();
    }
    
    public void displayFileInformation(String filePath, int recordCount) {
        System.out.println("\n" + MENU_SEPARATOR);
        System.out.println("                FILE INFORMATION");
        System.out.println(MENU_SEPARATOR);
        System.out.println("File Path: " + filePath);
        System.out.println("Total Records: " + recordCount);
        System.out.println("Last Updated: " + LocalDate.now().format(DATE_FORMATTER));
        System.out.println(MENU_SEPARATOR);
        pauseForUser();
    }
    
    // Overloaded method to display file information from a string
    public void displayFileInformation(String fileInfo) {
        System.out.println("\n" + MENU_SEPARATOR);
        System.out.println("                FILE INFORMATION");
        System.out.println(MENU_SEPARATOR);
        System.out.println(fileInfo);
        System.out.println(MENU_SEPARATOR);
        pauseForUser();
    }
    
    public void displaySearchResults(ListInterface<MedicalTreatment> results, String searchTerm) {
        System.out.println("\n" + MedicalTreatment.getTableSeparator());
        System.out.println("              SEARCH RESULTS FOR: " + searchTerm);
        System.out.println(MedicalTreatment.getTableSeparator());
        
        if (results.isEmpty()) {
            System.out.println("No treatment records found matching the search criteria.");
        } else {
            System.out.println(MedicalTreatment.getTableHeader());
            System.out.println(MedicalTreatment.getTableSeparator());
            
            for (int i = 1; i <= results.getNumberOfEntries(); i++) {
                System.out.println(results.getEntry(i).toString());
            }
            
            System.out.println(MedicalTreatment.getTableSeparator());
            System.out.println("Total matches found: " + results.getNumberOfEntries());
        }
        
        pauseForUser();
    }
    
    public void displayExportSuccess(String filePath) {
        System.out.println("\n" + MENU_SEPARATOR);
        System.out.println("               EXPORT SUCCESSFUL");
        System.out.println(MENU_SEPARATOR);
        System.out.println("Data has been successfully exported to:");
        System.out.println(filePath);
        System.out.println(MENU_SEPARATOR);
        pauseForUser();
    }
    
    public void displayImportSuccess(int recordsImported) {
        System.out.println("\n" + MENU_SEPARATOR);
        System.out.println("               IMPORT SUCCESSFUL");
        System.out.println(MENU_SEPARATOR);
        System.out.println("Successfully imported " + recordsImported + " treatment records.");
        System.out.println(MENU_SEPARATOR);
        pauseForUser();
    }
    
    // Utility methods
    private void pauseForUser() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }
    
    public void displayNoRecordsFound() {
        System.out.println("\nNo treatment records found.");
        pauseForUser();
    }
    
    public void displayOperationCancelled() {
        System.out.println("\nOperation cancelled.");
        pauseForUser();
    }
    
    // Method for report generation options
    public int getReportTypeChoice() {
        System.out.println("\n--- Generate Treatment Report ---");
        System.out.println("1. Summary Report");
        System.out.println("2. Detailed Report");
        System.out.println("3. Status-based Report");
        System.out.println("4. Cost Analysis Report");
        System.out.println("0. Cancel");
        
        while (true) {
            try {
                System.out.print("Enter your choice (0-4): ");
                int choice = scanner.nextInt();
                scanner.nextLine(); // consume leftover newline
                
                if (choice >= 0 && choice <= 4) {
                    return choice;
                } else {
                    MessageUI.displayErrorMessage("Invalid choice. Please enter a number between 0 and 4.");
                }
            } catch (InputMismatchException e) {
                MessageUI.displayErrorMessage("Invalid input. Please enter a valid number.");
                scanner.nextLine(); // Clear invalid input
            }
        }
    }
    
    // Method to display a report string
    public void displayReport(String report) {
        System.out.println("\n" + MENU_SEPARATOR);
        System.out.println("                TREATMENT REPORT");
        System.out.println(MENU_SEPARATOR);
        System.out.println(report);
        System.out.println(MENU_SEPARATOR);
        pauseForUser();
    }
}