package control;

import utility.MessageUI;
import java.util.Scanner;

/**
 *
 * @author Wen Zhan
 */


public class ClinicSystem {
    private static final String SYSTEM_TITLE = "TAR UMT CLINIC MANAGEMENT SYSTEM";
    private static final String VERSION = "v1.0";
    private Scanner scanner = new Scanner(System.in);
    
    public static void main(String[] args) {
        ClinicSystem system = new ClinicSystem();
        system.runSystem();
    }
    
    public void runSystem() {
        displayWelcomeMessage();
        
        int choice;
        do {
            choice = displayMainMenu();
            processMenuChoice(choice);
        } while (choice != 0);
        
        displayGoodbyeMessage();
    }
    
    private void displayWelcomeMessage() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("  " + SYSTEM_TITLE);
        System.out.println("  " + VERSION);
        System.out.println("=".repeat(50));
        System.out.println("Welcome to the Clinic Management System!");
        System.out.println("This system helps manage clinic operations efficiently.");
        System.out.println("=".repeat(50));
    }
    
    private int displayMainMenu() {
        int choice = -1;
        boolean validInput = false;
        
        while (!validInput) {
            try {
                System.out.println("\n=== CLINIC SYSTEM MAIN MENU ===");
                System.out.println("1. Patient Management Module");
                System.out.println("2. Doctor Management Module");
                System.out.println("3. Consultation Management Module");
                System.out.println("4. Medical Treatment Management Module");
                System.out.println("5. Pharmacy Management Module");
                System.out.println("0. Exit System");
                System.out.println("=".repeat(50));
                System.out.print("Enter your choice (0-5): ");
                
                String input = scanner.nextLine().trim();
                choice = Integer.parseInt(input);
                
                if (choice >= 0 && choice <= 5) {
                    validInput = true;
                } else {
                    MessageUI.displayErrorMessage("Please enter a number between 0 and 5.");
                }
            } catch (NumberFormatException e) {
                MessageUI.displayErrorMessage("Invalid input! Please enter a valid number.");
            }
        }
        return choice;
    }
    
    private void processMenuChoice(int choice) {
        try {
            switch (choice) {
                case 1:
                    launchPatientModule();
                    break;
                case 2:
                    launchDoctorModule();
                    break;
                case 3:
                    launchConsultationModule();
                    break;
                case 4:
                    launchMedicalTreatmentModule();
                    break;
                case 5:
                    launchPharmacyModule();
                    break;
                case 0:
                    // Exit - do nothing, will be handled in runSystem()
                    break;
                default:
                    MessageUI.displayInvalidChoiceMessage();
            }
        } catch (Exception e) {
            MessageUI.displayErrorMessage("An error occurred while launching the module: " + e.getMessage());
            System.out.println("Please try again or contact system administrator.");
        }
    }
    
    private void launchPatientModule() {
        try {
            System.out.println("\n--- Launching Patient Management Module ---");
            // TODO: Implement when PatientMaintenance class is available
            throw new RuntimeException("Uncompilable code - cannot find symbol: PatientMaintenance");
        } catch (Exception e) {
            MessageUI.displayErrorMessage("Patient Management Module is not available.");
            System.out.println("This module may not be implemented by your team member yet.");
            pauseSystem();
        }
    }
    
    private void launchDoctorModule() {
        try {
            System.out.println("\n--- Launching Doctor Management Module ---");
            // TODO: Implement when DoctorMaintenance class is available
            throw new RuntimeException("Uncompilable code - cannot find symbol: DoctorMaintenance");
        } catch (Exception e) {
            MessageUI.displayErrorMessage("Doctor Management Module is not available.");
            System.out.println("This module may not be implemented by your team member yet.");
            pauseSystem();
        }
    }
    
    private void launchConsultationModule() {
        try {
            System.out.println("\n--- Launching Consultation Management Module ---");
            // TODO: Implement when ConsultationMaintenance class is available
            throw new RuntimeException("Uncompilable code - cannot find symbol: ConsultationMaintenance");
        } catch (Exception e) {
            MessageUI.displayErrorMessage("Consultation Management Module is not available.");
            System.out.println("This module may not be implemented by your team member yet.");
            pauseSystem();
        }
    }
    
    private void launchMedicalTreatmentModule() {
        try {
            System.out.println("\n--- Launching Medical Treatment Management Module ---");
            MedicalTreatmentMaintenance treatmentMaintenance = new MedicalTreatmentMaintenance();
            treatmentMaintenance.runTreatmentModule();
        } catch (Exception e) {
            MessageUI.displayErrorMessage("Error launching Medical Treatment Module: " + e.getMessage());
            e.printStackTrace();
            pauseSystem();
        }
    }
    
    private void launchPharmacyModule() {
        try {
            System.out.println("\n--- Launching Pharmacy Management Module ---");
            // TODO: Implement when PharmacyMaintenance class is available
            throw new RuntimeException("Uncompilable code - cannot find symbol: PharmacyMaintenance");
        } catch (Exception e) {
            MessageUI.displayErrorMessage("Pharmacy Management Module is not available.");
            System.out.println("This module may not be implemented by your team member yet.");
            pauseSystem();
        }
    }
    
    private void displayGoodbyeMessage() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("  Thank you for using TAR UMT Clinic System!");
        System.out.println("  Have a great day!");
        System.out.println("=".repeat(50));
    }
    
    private void pauseSystem() {
        System.out.print("Press Enter to continue...");
        scanner.nextLine();
    }
    
    private void displaySystemInfo() {
        System.out.println("\n=== SYSTEM INFORMATION ===");
        System.out.println("System: " + SYSTEM_TITLE);
        System.out.println("Version: " + VERSION);
        System.out.println("Developer: [Your Team Name]");
        System.out.println("Course: Data Structures and Algorithms");
        System.out.println("Institution: TAR UMT");
        System.out.println("=".repeat(50));
    }
    
    private void shutdown() {
        System.out.println("Shutting down system safely...");
        System.out.println("System shutdown complete.");
    }
}