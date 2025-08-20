package entity;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Objects;

/**
 *
 * @author Wen Zhan
 */


public class MedicalTreatment implements Serializable, Comparable<MedicalTreatment> {
    private static final long serialVersionUID = 1L;
    
    // Constants for validation
    public static final int MAX_TREATMENT_ID_LENGTH = 10;
    public static final int MAX_PATIENT_ID_LENGTH = 10;
    public static final int MAX_DIAGNOSIS_LENGTH = 100;
    public static final int MAX_TREATMENT_DETAILS_LENGTH = 200;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    // Private fields
    private String treatmentID;
    private String patientID;
    private String diagnosis;
    private String treatmentDetails;
    private String date; // Format: YYYY-MM-DD
    private String doctorID; // Added for better tracking
    private String status; // e.g., "Ongoing", "Completed", "Follow-up Required"
    private double cost; // Treatment cost
    private String notes; // Additional notes
    
    // Default constructor
    public MedicalTreatment() {
        this("", "", "", "", LocalDate.now().format(DATE_FORMATTER));
    }
    
    // Main constructor
    public MedicalTreatment(String treatmentID, String patientID, String diagnosis, 
                           String treatmentDetails, String date) {
        this(treatmentID, patientID, diagnosis, treatmentDetails, date, "", "Ongoing", 0.0, "");
    }
    
    // Full constructor
    public MedicalTreatment(String treatmentID, String patientID, String diagnosis, 
                           String treatmentDetails, String date, String doctorID, 
                           String status, double cost, String notes) {
        setTreatmentID(treatmentID);
        setPatientID(patientID);
        setDiagnosis(diagnosis);
        setTreatmentDetails(treatmentDetails);
        setDate(date);
        setDoctorID(doctorID);
        setStatus(status);
        setCost(cost);
        setNotes(notes);
    }
    
    // Copy constructor
    public MedicalTreatment(MedicalTreatment other) {
        this(other.treatmentID, other.patientID, other.diagnosis, other.treatmentDetails,
             other.date, other.doctorID, other.status, other.cost, other.notes);
    }
    
    // Getters with null safety
    public String getTreatmentID() {
        return treatmentID != null ? treatmentID : "";
    }
    
    public String getPatientID() {
        return patientID != null ? patientID : "";
    }
    
    public String getDiagnosis() {
        return diagnosis != null ? diagnosis : "";
    }
    
    public String getTreatmentDetails() {
        return treatmentDetails != null ? treatmentDetails : "";
    }
    
    public String getDate() {
        return date != null ? date : "";
    }
    
    public String getDoctorID() {
        return doctorID != null ? doctorID : "";
    }
    
    public String getStatus() {
        return status != null ? status : "Unknown";
    }
    
    public double getCost() {
        return cost;
    }
    
    public String getNotes() {
        return notes != null ? notes : "";
    }
    
    // Alternative getter names for consistency with improved DAO
    public String getTreatmentId() {
        return getTreatmentID();
    }
    
    public String getPatientId() {
        return getPatientID();
    }
    
    public String getTreatment() {
        return getTreatmentDetails();
    }
    
    // Setters with validation
    public void setTreatmentID(String treatmentID) {
        if (treatmentID == null) {
            throw new IllegalArgumentException("Treatment ID cannot be null");
        }
        if (treatmentID.trim().isEmpty()) {
            throw new IllegalArgumentException("Treatment ID cannot be empty");
        }
        if (treatmentID.length() > MAX_TREATMENT_ID_LENGTH) {
            throw new IllegalArgumentException("Treatment ID cannot exceed " + MAX_TREATMENT_ID_LENGTH + " characters");
        }
        this.treatmentID = treatmentID.trim().toUpperCase();
    }
    
    public void setPatientID(String patientID) {
        if (patientID == null) {
            throw new IllegalArgumentException("Patient ID cannot be null");
        }
        if (patientID.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient ID cannot be empty");
        }
        if (patientID.length() > MAX_PATIENT_ID_LENGTH) {
            throw new IllegalArgumentException("Patient ID cannot exceed " + MAX_PATIENT_ID_LENGTH + " characters");
        }
        this.patientID = patientID.trim().toUpperCase();
    }
    
    public void setDiagnosis(String diagnosis) {
        if (diagnosis == null) {
            diagnosis = "";
        }
        if (diagnosis.length() > MAX_DIAGNOSIS_LENGTH) {
            throw new IllegalArgumentException("Diagnosis cannot exceed " + MAX_DIAGNOSIS_LENGTH + " characters");
        }
        this.diagnosis = diagnosis.trim();
    }
    
    public void setTreatmentDetails(String treatmentDetails) {
        if (treatmentDetails == null) {
            treatmentDetails = "";
        }
        if (treatmentDetails.length() > MAX_TREATMENT_DETAILS_LENGTH) {
            throw new IllegalArgumentException("Treatment details cannot exceed " + MAX_TREATMENT_DETAILS_LENGTH + " characters");
        }
        this.treatmentDetails = treatmentDetails.trim();
    }
    
    public void setDate(String date) {
        if (date == null || date.trim().isEmpty()) {
            this.date = LocalDate.now().format(DATE_FORMATTER);
        } else {
            // Validate date format
            if (!isValidDate(date.trim())) {
                throw new IllegalArgumentException("Invalid date format. Use YYYY-MM-DD format");
            }
            this.date = date.trim();
        }
    }
    
    public void setDoctorID(String doctorID) {
        this.doctorID = (doctorID != null) ? doctorID.trim().toUpperCase() : "";
    }
    
    public void setStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            this.status = "Ongoing";
        } else {
            // Validate status
            String[] validStatuses = {"Ongoing", "Completed", "Follow-up Required", "Cancelled"};
            boolean isValid = false;
            for (String validStatus : validStatuses) {
                if (validStatus.equalsIgnoreCase(status.trim())) {
                    this.status = validStatus;
                    isValid = true;
                    break;
                }
            }
            if (!isValid) {
                this.status = "Ongoing"; // Default if invalid
            }
        }
    }
    
    public void setCost(double cost) {
        if (cost < 0) {
            throw new IllegalArgumentException("Cost cannot be negative");
        }
        this.cost = cost;
    }
    
    public void setNotes(String notes) {
        this.notes = (notes != null) ? notes.trim() : "";
    }
    
    // Validation methods
    public static boolean isValidDate(String date) {
        try {
            LocalDate.parse(date, DATE_FORMATTER);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
    
    public boolean isValidTreatment() {
        return !getTreatmentID().isEmpty() && 
               !getPatientID().isEmpty() && 
               !getDiagnosis().isEmpty() &&
               isValidDate(getDate());
    }
    
    // Utility methods
    public LocalDate getDateAsLocalDate() {
        try {
            return LocalDate.parse(getDate(), DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            return LocalDate.now();
        }
    }
    
    public String getFormattedDate() {
        try {
            LocalDate localDate = LocalDate.parse(getDate(), DATE_FORMATTER);
            return localDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        } catch (DateTimeParseException e) {
            return getDate();
        }
    }
    
    public String getFormattedCost() {
        return String.format("RM %.2f", cost);
    }
    
    public boolean isOlderThan(int days) {
        try {
            LocalDate treatmentDate = LocalDate.parse(getDate(), DATE_FORMATTER);
            return treatmentDate.isBefore(LocalDate.now().minusDays(days));
        } catch (DateTimeParseException e) {
            return false;
        }
    }
    
    // Business logic methods
    public boolean requiresFollowUp() {
        return "Follow-up Required".equals(status) || 
               ("Ongoing".equals(status) && isOlderThan(30));
    }
    
    public String getPriority() {
        if (requiresFollowUp()) return "High";
        if ("Ongoing".equals(status)) return "Medium";
        return "Low";
    }
    
    // Comparison methods
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MedicalTreatment)) return false;
        MedicalTreatment that = (MedicalTreatment) o;
        return Objects.equals(treatmentID, that.treatmentID);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(treatmentID);
    }
    
    @Override
    public int compareTo(MedicalTreatment other) {
        // Primary sort by date (newest first), secondary by treatment ID
        int dateComparison = other.getDate().compareTo(this.getDate());
        if (dateComparison != 0) {
            return dateComparison;
        }
        return this.treatmentID.compareTo(other.treatmentID);
    }
    
    // Display methods
    @Override
    public String toString() {
        return String.format("%-10s %-10s %-20s %-30s %-12s %-10s %-12s",
                getTreatmentID(), getPatientID(), 
                truncateString(getDiagnosis(), 18),
                truncateString(getTreatmentDetails(), 28),
                getDate(), getStatus(), getFormattedCost());
    }
    
    public String toDetailedString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Treatment ID: ").append(getTreatmentID()).append("\n");
        sb.append("Patient ID: ").append(getPatientID()).append("\n");
        sb.append("Doctor ID: ").append(getDoctorID()).append("\n");
        sb.append("Date: ").append(getFormattedDate()).append("\n");
        sb.append("Status: ").append(getStatus()).append("\n");
        sb.append("Diagnosis: ").append(getDiagnosis()).append("\n");
        sb.append("Treatment: ").append(getTreatmentDetails()).append("\n");
        sb.append("Cost: ").append(getFormattedCost()).append("\n");
        if (!getNotes().isEmpty()) {
            sb.append("Notes: ").append(getNotes()).append("\n");
        }
        sb.append("Priority: ").append(getPriority()).append("\n");
        return sb.toString();
    }
    
    public String toCSVString() {
        return String.format("%s,%s,\"%s\",\"%s\",%s,%s,%s,%.2f,\"%s\"",
                getTreatmentID(), getPatientID(), 
                getDiagnosis().replace("\"", "\"\""),
                getTreatmentDetails().replace("\"", "\"\""),
                getDate(), getDoctorID(), getStatus(), getCost(),
                getNotes().replace("\"", "\"\""));
    }
    
    // Helper method for truncating strings
    private String truncateString(String str, int maxLength) {
        if (str == null || str.length() <= maxLength) {
            return str != null ? str : "";
        }
        return str.substring(0, maxLength - 3) + "...";
    }
    
    // Static utility methods
    public static String getTableHeader() {
        return String.format("%-10s %-10s %-20s %-30s %-12s %-10s %-12s",
                "TreatID", "PatientID", "Diagnosis", "Treatment", "Date", "Status", "Cost");
    }
    
    public static String getTableSeparator() {
        return "=".repeat(104);
    }
    
    public static String getCSVHeader() {
        return "Treatment ID,Patient ID,Diagnosis,Treatment Details,Date,Doctor ID,Status,Cost,Notes";
    }
    
    // Factory methods
    public static MedicalTreatment createEmergencyTreatment(String patientID, String diagnosis) {
        String treatmentID = "EMG" + System.currentTimeMillis() % 10000;
        return new MedicalTreatment(treatmentID, patientID, diagnosis, "Emergency treatment", 
                                   LocalDate.now().format(DATE_FORMATTER), "", "Ongoing", 0.0, "Emergency case");
    }
    
    public static MedicalTreatment createFollowUpTreatment(String originalTreatmentID, String patientID) {
        String treatmentID = "FU" + originalTreatmentID.substring(Math.max(0, originalTreatmentID.length() - 6));
        return new MedicalTreatment(treatmentID, patientID, "Follow-up", "Follow-up consultation", 
                                   LocalDate.now().format(DATE_FORMATTER), "", "Follow-up Required", 0.0, 
                                   "Follow-up for treatment: " + originalTreatmentID);
    }
}