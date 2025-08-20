package dao;

import adt.*;
import entity.MedicalTreatment;
import utility.MessageUI;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 *
 * @author Wen Zhan
 */


public class MedicalTreatmentDAO {
    private static final String fileName = "treatments.dat";
    private static final String backupFileName = "treatments_backup.dat";
    private static final String csvFileName = "treatments_export.csv";
    private static final Logger logger = Logger.getLogger(MedicalTreatmentDAO.class.getName());
    
    // Save the current treatment list to a file with backup
    public boolean saveToFile(ListInterface<MedicalTreatment> treatmentList) {
        if (treatmentList == null) {
            MessageUI.displayErrorMessage("Cannot save null treatment list.");
            return false;
        }
        
        // Create backup before saving new data
        createBackup();
        
        try (ObjectOutputStream ooStream = new ObjectOutputStream(new FileOutputStream(fileName))) {
            ooStream.writeObject(treatmentList);
            logger.info("Treatment data saved successfully. Records: " + treatmentList.getNumberOfEntries());
            return true;
            
        } catch (IOException ex) {
            logger.log(Level.SEVERE, "Error saving treatment data", ex);
            MessageUI.displayErrorMessage("Failed to save treatment data: " + ex.getMessage());
            
            // Try to restore from backup
            restoreFromBackup();
            return false;
        }
    }
    
    // Retrieve the treatment list from a file with improved error handling
    @SuppressWarnings("unchecked")
    public ListInterface<MedicalTreatment> retrieveFromFile() {
        ListInterface<MedicalTreatment> treatmentList = new ArrayList<>();
        
        try (ObjectInputStream oiStream = new ObjectInputStream(new FileInputStream(fileName))) {
            Object obj = oiStream.readObject();
            
            if (obj instanceof ListInterface<?>) {
                treatmentList = (ListInterface<MedicalTreatment>) obj;
                logger.info("Treatment data loaded successfully. Records: " + treatmentList.getNumberOfEntries());
                
                // Validate loaded data
                if (!validateLoadedData(treatmentList)) {
                    MessageUI.displayErrorMessage("Loaded data contains invalid records. Please check the data file.");
                }
                
            } else {
                logger.warning("Invalid data format in file: " + fileName);
                MessageUI.displayErrorMessage("Invalid data format in file. Starting with empty list.");
            }
            
        } catch (FileNotFoundException ex) {
            logger.info("Treatment file not found. Starting with empty list.");
            MessageUI.displayInfoMessage("No existing treatment file found. Starting fresh.");
            
        } catch (IOException ex) {
            logger.log(Level.SEVERE, "IO Error reading treatment data", ex);
            MessageUI.displayErrorMessage("Error reading treatment data: " + ex.getMessage());
            
            // Try to restore from backup
            treatmentList = restoreFromBackup();
            
        } catch (ClassNotFoundException ex) {
            logger.log(Level.SEVERE, "Class not found when reading treatment data", ex);
            MessageUI.displayErrorMessage("Data format incompatible. Starting with empty list.");
        }
        
        return treatmentList;
    }
    
    // Create backup of current data file
    private void createBackup() {
        File currentFile = new File(fileName);
        if (currentFile.exists()) {
            try {
                copyFile(currentFile, new File(backupFileName));
                logger.info("Backup created successfully.");
            } catch (IOException ex) {
                logger.log(Level.WARNING, "Failed to create backup", ex);
            }
        }
    }
    
    // Restore data from backup file
    @SuppressWarnings("unchecked")
    private ListInterface<MedicalTreatment> restoreFromBackup() {
        ListInterface<MedicalTreatment> treatmentList = new ArrayList<>();
        File backupFile = new File(backupFileName);
        
        if (backupFile.exists()) {
            try (ObjectInputStream oiStream = new ObjectInputStream(new FileInputStream(backupFile))) {
                Object obj = oiStream.readObject();
                if (obj instanceof ListInterface<?>) {
                    treatmentList = (ListInterface<MedicalTreatment>) obj;
                    MessageUI.displayInfoMessage("Data restored from backup successfully.");
                    logger.info("Data restored from backup. Records: " + treatmentList.getNumberOfEntries());
                }
            } catch (IOException | ClassNotFoundException ex) {
                logger.log(Level.SEVERE, "Failed to restore from backup", ex);
                MessageUI.displayErrorMessage("Failed to restore from backup. Starting with empty list.");
            }
        }
        
        return treatmentList;
    }
    
    // Validate loaded data integrity
    private boolean validateLoadedData(ListInterface<MedicalTreatment> treatmentList) {
        boolean isValid = true;
        int invalidCount = 0;
        
        for (int i = 1; i <= treatmentList.getNumberOfEntries(); i++) {
            MedicalTreatment treatment = treatmentList.getEntry(i);
            if (treatment == null || 
                treatment.getTreatmentId() == null || treatment.getTreatmentId().trim().isEmpty() ||
                treatment.getPatientId() == null || treatment.getPatientId().trim().isEmpty()) {
                
                invalidCount++;
                isValid = false;
            }
        }
        
        if (invalidCount > 0) {
            logger.warning("Found " + invalidCount + " invalid treatment records.");
        }
        
        return isValid;
    }
    
    // Export treatment data to CSV format
    public boolean exportToCSV(ListInterface<MedicalTreatment> treatmentList) {
        if (treatmentList == null || treatmentList.isEmpty()) {
            MessageUI.displayErrorMessage("No data to export.");
            return false;
        }
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(csvFileName))) {
            // Write CSV header
            writer.println("Treatment ID,Patient ID,Diagnosis,Treatment,Date");
            
            // Write data rows
            for (int i = 1; i <= treatmentList.getNumberOfEntries(); i++) {
                MedicalTreatment treatment = treatmentList.getEntry(i);
                writer.printf("%s,%s,\"%s\",\"%s\",%s%n",
                    treatment.getTreatmentId(),
                    treatment.getPatientId(),
                    escapeCsvField(treatment.getDiagnosis()),
                    escapeCsvField(treatment.getTreatment()),
                    treatment.getDate()
                );
            }
            
            MessageUI.displayInfoMessage("Data exported to " + csvFileName + " successfully.");
            logger.info("Treatment data exported to CSV. Records: " + treatmentList.getNumberOfEntries());
            return true;
            
        } catch (IOException ex) {
            logger.log(Level.SEVERE, "Error exporting to CSV", ex);
            MessageUI.displayErrorMessage("Failed to export data: " + ex.getMessage());
            return false;
        }
    }
    
    // Import treatment data from CSV format
    public ListInterface<MedicalTreatment> importFromCSV(String csvFilePath) {
        ListInterface<MedicalTreatment> treatmentList = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(csvFilePath))) {
            String line;
            boolean isFirstLine = true;
            int lineNumber = 0;
            int importedCount = 0;
            
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                
                // Skip header line
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }
                
                try {
                    MedicalTreatment treatment = parseCsvLine(line);
                    if (treatment != null) {
                        treatmentList.add(treatment);
                        importedCount++;
                    }
                } catch (Exception ex) {
                    logger.warning("Error parsing line " + lineNumber + ": " + ex.getMessage());
                }
            }
            
            MessageUI.displayInfoMessage("Imported " + importedCount + " treatment records from CSV.");
            logger.info("CSV import completed. Records imported: " + importedCount);
            
        } catch (FileNotFoundException ex) {
            MessageUI.displayErrorMessage("CSV file not found: " + csvFilePath);
            logger.log(Level.SEVERE, "CSV file not found", ex);
        } catch (IOException ex) {
            MessageUI.displayErrorMessage("Error reading CSV file: " + ex.getMessage());
            logger.log(Level.SEVERE, "Error reading CSV file", ex);
        }
        
        return treatmentList;
    }
    
    // Parse a single CSV line into MedicalTreatment object
    private MedicalTreatment parseCsvLine(String line) {
        if (line == null || line.trim().isEmpty()) {
            return null;
        }
        
        // Simple CSV parsing - handle quoted fields properly
        String[] fields = splitCSVLine(line);
        
        if (fields.length < 5) {
            throw new IllegalArgumentException("Invalid CSV format - minimum 5 fields required");
        }
        
        try {
            String treatmentId = cleanField(fields[0]);
            String patientId = cleanField(fields[1]);
            String diagnosis = cleanField(fields[2]);
            String treatment = cleanField(fields[3]);
            String date = cleanField(fields[4]);
            
            // Optional fields with defaults
            String doctorId = fields.length > 5 ? cleanField(fields[5]) : "";
            String status = fields.length > 6 ? cleanField(fields[6]) : "Ongoing";
            double cost = 0.0;
            if (fields.length > 7) {
                try {
                    cost = Double.parseDouble(cleanField(fields[7]));
                } catch (NumberFormatException e) {
                    cost = 0.0;
                }
            }
            String notes = fields.length > 8 ? cleanField(fields[8]) : "";
            
            if (treatmentId.isEmpty() || patientId.isEmpty()) {
                throw new IllegalArgumentException("Treatment ID and Patient ID cannot be empty");
            }
            
            return new MedicalTreatment(treatmentId, patientId, diagnosis, treatment, 
                                       date, doctorId, status, cost, notes);
        } catch (Exception e) {
            logger.warning("Error parsing CSV line: " + e.getMessage());
            throw new IllegalArgumentException("Error parsing treatment data: " + e.getMessage());
        }
    }
    
    // Split CSV line handling quoted fields
    private String[] splitCSVLine(String line) {
        java.util.List<String> fields = new java.util.ArrayList<>();
        boolean inQuotes = false;
        StringBuilder currentField = new StringBuilder();
        
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    // Handle escaped quote
                    currentField.append('"');
                    i++; // Skip next quote
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                fields.add(currentField.toString());
                currentField = new StringBuilder();
            } else {
                currentField.append(c);
            }
        }
        
        fields.add(currentField.toString());
        return fields.toArray(new String[0]);
    }
    
    // Clean CSV field by removing quotes and trimming
    private String cleanField(String field) {
        if (field == null) return "";
        field = field.trim();
        if (field.startsWith("\"") && field.endsWith("\"") && field.length() > 1) {
            field = field.substring(1, field.length() - 1);
        }
        return field.replace("\"\"", "\""); // Handle escaped quotes
    }
    
    // Escape special characters in CSV fields
    private String escapeCsvField(String field) {
        if (field == null) {
            return "";
        }
        // Remove existing quotes and escape internal quotes
        return field.replace("\"", "\"\"");
    }
    
    // Copy file utility method
    private void copyFile(File source, File destination) throws IOException {
        try (FileInputStream fis = new FileInputStream(source);
             FileOutputStream fos = new FileOutputStream(destination)) {
            
            byte[] buffer = new byte[1024];
            int length;
            while ((length = fis.read(buffer)) > 0) {
                fos.write(buffer, 0, length);
            }
        }
    }
    
    // Check if data file exists
    public boolean dataFileExists() {
        return new File(fileName).exists();
    }
    
    // Get file information
    public String getFileInfo() {
        File file = new File(fileName);
        if (file.exists()) {
            long lastModified = file.lastModified();
            long fileSize = file.length();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String lastModifiedStr = LocalDateTime.ofInstant(
                java.time.Instant.ofEpochMilli(lastModified), 
                java.time.ZoneId.systemDefault()
            ).format(formatter);
            
            return String.format("File: %s\nSize: %d bytes\nLast Modified: %s", 
                fileName, fileSize, lastModifiedStr);
        } else {
            return "Data file does not exist.";
        }
    }
    
    // Clean up old backup files (optional maintenance method)
    public void cleanupOldBackups() {
        File backupFile = new File(backupFileName);
        if (backupFile.exists()) {
            long dayInMillis = 24 * 60 * 60 * 1000;
            long sevenDaysAgo = System.currentTimeMillis() - (7 * dayInMillis);
            
            if (backupFile.lastModified() < sevenDaysAgo) {
                if (backupFile.delete()) {
                    logger.info("Old backup file cleaned up.");
                }
            }
        }
    }
    
    // Get data file path (for integration with other modules)
    public String getDataFilePath() {
        return new File(fileName).getAbsolutePath();
    }
    
    // Additional utility methods for enhanced functionality
    
    // Create data directory if it doesn't exist
    private void ensureDataDirectoryExists() {
        File dataDir = new File("data");
        if (!dataDir.exists()) {
            if (dataDir.mkdirs()) {
                logger.info("Created data directory");
            } else {
                logger.warning("Failed to create data directory");
            }
        }
    }
    
    // Get file size in human-readable format
    private String getReadableFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        String pre = "KMGTPE".charAt(exp - 1) + "";
        return String.format("%.1f %sB", bytes / Math.pow(1024, exp), pre);
    }
    
    // Validate file permissions
    public boolean validateFileAccess() {
        File file = new File(fileName);
        File parentDir = file.getParentFile();
        
        // Check if we can read/write to parent directory
        if (parentDir != null && !parentDir.canWrite()) {
            MessageUI.displayErrorMessage("No write permission to data directory: " + parentDir.getAbsolutePath());
            return false;
        }
        
        // Check if file exists and is readable/writable
        if (file.exists()) {
            if (!file.canRead()) {
                MessageUI.displayErrorMessage("Cannot read data file: " + file.getAbsolutePath());
                return false;
            }
            if (!file.canWrite()) {
                MessageUI.displayErrorMessage("Cannot write to data file: " + file.getAbsolutePath());
                return false;
            }
        }
        
        return true;
    }
    
    // Get detailed file statistics
    public String getDetailedFileInfo() {
        File file = new File(fileName);
        File backupFile = new File(backupFileName);
        
        StringBuilder info = new StringBuilder();
        info.append("=== FILE INFORMATION ===\n");
        
        // Main data file
        info.append("Main Data File:\n");
        if (file.exists()) {
            info.append("  Path: ").append(file.getAbsolutePath()).append("\n");
            info.append("  Size: ").append(getReadableFileSize(file.length())).append("\n");
            info.append("  Last Modified: ").append(
                java.time.LocalDateTime.ofInstant(
                    java.time.Instant.ofEpochMilli(file.lastModified()),
                    java.time.ZoneId.systemDefault()
                ).format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
            ).append("\n");
            info.append("  Readable: ").append(file.canRead() ? "Yes" : "No").append("\n");
            info.append("  Writable: ").append(file.canWrite() ? "Yes" : "No").append("\n");
        } else {
            info.append("  Status: File does not exist\n");
        }
        
        // Backup file
        info.append("\nBackup File:\n");
        if (backupFile.exists()) {
            info.append("  Path: ").append(backupFile.getAbsolutePath()).append("\n");
            info.append("  Size: ").append(getReadableFileSize(backupFile.length())).append("\n");
            info.append("  Last Modified: ").append(
                java.time.LocalDateTime.ofInstant(
                    java.time.Instant.ofEpochMilli(backupFile.lastModified()),
                    java.time.ZoneId.systemDefault()
                ).format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
            ).append("\n");
        } else {
            info.append("  Status: No backup file exists\n");
        }
        
        // CSV export file
        File csvFile = new File(csvFileName);
        info.append("\nCSV Export File:\n");
        if (csvFile.exists()) {
            info.append("  Path: ").append(csvFile.getAbsolutePath()).append("\n");
            info.append("  Size: ").append(getReadableFileSize(csvFile.length())).append("\n");
            info.append("  Last Modified: ").append(
                java.time.LocalDateTime.ofInstant(
                    java.time.Instant.ofEpochMilli(csvFile.lastModified()),
                    java.time.ZoneId.systemDefault()
                ).format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
            ).append("\n");
        } else {
            info.append("  Status: No CSV export file exists\n");
        }
        
        return info.toString();
    }
    
    // Verify data consistency
    public boolean verifyDataConsistency(ListInterface<MedicalTreatment> treatmentList) {
        if (treatmentList == null || treatmentList.isEmpty()) {
            return true; // Empty list is consistent
        }
        
        // Check for duplicate treatment IDs
        for (int i = 1; i <= treatmentList.getNumberOfEntries(); i++) {
            MedicalTreatment treatment1 = treatmentList.getEntry(i);
            for (int j = i + 1; j <= treatmentList.getNumberOfEntries(); j++) {
                MedicalTreatment treatment2 = treatmentList.getEntry(j);
                if (treatment1.getTreatmentId().equals(treatment2.getTreatmentId())) {
                    logger.warning("Duplicate treatment ID found: " + treatment1.getTreatmentId());
                    return false;
                }
            }
        }
        
        return true;
    }
    
    // Compact data file (remove unused space)
    public boolean compactDataFile() {
        try {
            // Read current data
            ListInterface<MedicalTreatment> currentData = retrieveFromFile();
            
            // Create temporary file
            String tempFileName = fileName + ".tmp";
            
            // Save to temporary file
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(tempFileName))) {
                oos.writeObject(currentData);
            }
            
            // Replace original file with temporary file
            File originalFile = new File(fileName);
            File tempFile = new File(tempFileName);
            
            if (originalFile.exists()) {
                originalFile.delete();
            }
            
            if (tempFile.renameTo(originalFile)) {
                logger.info("Data file compacted successfully");
                return true;
            } else {
                logger.warning("Failed to rename temporary file during compaction");
                return false;
            }
            
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error during data file compaction", e);
            return false;
        }
    }
    
    // Get file format version (for future compatibility)
    public String getFileFormatVersion() {
        return "1.0"; // Can be used for future format migrations
    }
    
    // Emergency data recovery
    public ListInterface<MedicalTreatment> performEmergencyRecovery() {
        logger.warning("Performing emergency data recovery");
        
        // Try backup file first
        ListInterface<MedicalTreatment> recoveredData = restoreFromBackup();
        
        if (!recoveredData.isEmpty()) {
            logger.info("Data recovered from backup file");
            return recoveredData;
        }
        
        // If no backup, try to read partial data
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fileName))) {
            Object obj = ois.readObject();
            if (obj instanceof ListInterface<?>) {
                @SuppressWarnings("unchecked")
                ListInterface<MedicalTreatment> partialData = (ListInterface<MedicalTreatment>) obj;
                logger.info("Partial data recovered from main file");
                return partialData;
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Emergency recovery failed", e);
        }
        
        // Return empty list as last resort
        logger.warning("Emergency recovery completed with empty dataset");
        return new ArrayList<>();
    }
}