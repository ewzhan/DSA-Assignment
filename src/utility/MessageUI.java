/**
 *
 * @author Wen Zhan
 */

package utility;

public class MessageUI {
    private static final String SEPARATOR = "=".repeat(50);
    
    // === General Messages ===
    public static void displayInvalidChoiceMessage() {
        System.out.println("⚠️ Invalid choice. Please try again.");
    }
    
    public static void displayExitMessage() {
        System.out.println("\n" + SEPARATOR);
        System.out.println("👋 Thank you for using the Medical Treatment Management System!");
        System.out.println("   Have a great day! Goodbye!");
        System.out.println(SEPARATOR);
    }
    
    public static void displayWelcomeMessage() {
        System.out.println("\n" + SEPARATOR);
        System.out.println("🏥 WELCOME TO MEDICAL TREATMENT MANAGEMENT SYSTEM");
        System.out.println("   Your comprehensive healthcare data solution");
        System.out.println(SEPARATOR);
    }
    
    public static void displaySuccessMessage(String message) {
        System.out.println("✅ " + message);
    }
    
    public static void displayInfoMessage(String message) {
        System.out.println("ℹ️ " + message);
    }
    
    public static void displayBackToMenuMessage() {
        System.out.println("🔙 Returning to menu...");
    }
    
    // === Loading & Saving Messages ===
    public static void displayLoadingMessage() {
        System.out.println("📂 Loading treatment records...");
    }
    
    public static void displaySavingMessage() {
        System.out.println("💾 Saving treatment records...");
    }
    
    public static void displayLoadSuccessMessage() {
        System.out.println("✅ Treatment records loaded successfully!");
    }
    
    public static void displaySaveSuccessMessage() {
        System.out.println("✅ Treatment records saved successfully!");
    }
    
    public static void displayLoadFailedMessage() {
        System.out.println("❌ Failed to load treatment records.");
    }
    
    public static void displaySaveFailedMessage() {
        System.out.println("❌ Failed to save treatment records.");
    }
    
    // === Add / Update / Delete Success & Failure ===
    public static void displayAddSuccessMessage() {
        System.out.println("✅ Treatment record added successfully!");
    }
    
    public static void displayAddFailedMessage() {
        System.out.println("❌ Failed to add treatment record.");
    }
    
    public static void displayUpdateSuccessMessage() {
        System.out.println("✅ Treatment record updated successfully!");
    }
    
    public static void displayUpdateFailedMessage() {
        System.out.println("❌ Failed to update treatment record.");
    }
    
    public static void displayDeleteSuccessMessage() {
        System.out.println("🗑️ Treatment record deleted successfully!");
    }
    
    public static void displayDeleteFailedMessage() {
        System.out.println("❌ Failed to delete treatment record.");
    }
    
    // === Search Messages ===
    public static void displaySearchSuccessMessage() {
        System.out.println("🔍 Search completed successfully!");
    }
    
    public static void displaySearchFailedMessage() {
        System.out.println("❌ Search failed or no results found.");
    }
    
    // === Import/Export Messages ===
    public static void displayImportSuccessMessage() {
        System.out.println("📥 Data imported successfully!");
    }
    
    public static void displayImportFailedMessage() {
        System.out.println("❌ Failed to import data.");
    }
    
    public static void displayExportSuccessMessage() {
        System.out.println("📤 Data exported successfully!");
    }
    
    public static void displayExportFailedMessage() {
        System.out.println("❌ Failed to export data.");
    }
    
    // === Validation Messages ===
    public static void displayValidationErrorMessage(String field) {
        System.out.println("⚠️ Invalid " + field + ". Please check your input and try again.");
    }
    
    public static void displayDuplicateRecordMessage() {
        System.out.println("⚠️ A record with this ID already exists. Please use a different ID.");
    }
    
    // === Empty Record Warning ===
    public static void displayNoRecordsMessage() {
        System.out.println("⚠️ No treatment records found.");
    }
    
    // === Progress Messages ===
    public static void displayProcessingMessage() {
        System.out.println("⏳ Processing your request...");
    }
    
    public static void displayGeneratingReportMessage() {
        System.out.println("📊 Generating treatment report...");
    }
    
    // === Confirmation Messages ===
    public static void displayConfirmationMessage(String action) {
        System.out.println("❓ Are you sure you want to " + action + "? (Y/N)");
    }
    
    public static void displayOperationCancelledMessage() {
        System.out.println("🚫 Operation cancelled by user.");
    }
    
    // === Error Messages ===
    public static void displayErrorMessage(String message) {
        System.out.println("❌ [ERROR] " + message);
    }
    
    public static void displayWarningMessage(String message) {
        System.out.println("⚠️ [WARNING] " + message);
    }
    
    // === File Operation Messages ===
    public static void displayFileNotFoundMessage(String filename) {
        System.out.println("❌ File not found: " + filename);
    }
    
    public static void displayFileCreatedMessage(String filename) {
        System.out.println("📄 File created: " + filename);
    }
    
    public static void displayFileAccessErrorMessage(String filename) {
        System.out.println("❌ Unable to access file: " + filename);
    }
    
    // === Statistics Messages ===
    public static void displayStatisticsHeader() {
        System.out.println("\n📈 TREATMENT STATISTICS");
        System.out.println("-".repeat(30));
    }
    
    public static void displayReportGeneratedMessage() {
        System.out.println("✅ Report generated successfully!");
    }
    
    // === Utility Methods ===
    public static void displaySeparatorLine() {
        System.out.println(SEPARATOR);
    }
    
    public static void displayEmptyLine() {
        System.out.println();
    }
    
    public static void displaySystemInfo() {
        System.out.println("ℹ️ Medical Treatment Management System v1.0");
        System.out.println("   Developed for healthcare data management");
    }
    
    // === Input Prompt Messages ===
    public static void displayPressEnterMessage() {
        System.out.print("Press Enter to continue...");
    }
    
    public static void displayReturnToMenuPrompt() {
        System.out.println("Press Enter to return to the main menu...");
    }
}