package models;

import java.io.Serializable;
import java.time.LocalDate;

public class MedicalRecord implements Serializable {
    private String recordId;
    private String patientId;
    private String doctorId;
    private String symptoms;
    private String diagnosis;
    private LocalDate visitDate;

    public MedicalRecord() {
    }

    public MedicalRecord(String recordId, String patientId, String doctorId,
                         String symptoms, String diagnosis, LocalDate visitDate) {
        this.recordId = recordId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.symptoms = symptoms;
        this.diagnosis = diagnosis;
        this.visitDate = visitDate;
    }
    
    public void setRecordId(String recordId) {
        this.recordId = recordId;
    }
    
    public String getRecordId() {
        return recordId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public String getPatientId() {
        return patientId;
    }

    public void setDoctorId(String doctorId) {
        this.doctorId = doctorId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public void setSymptoms(String symptoms) {
        this.symptoms = symptoms;
    }

    public String getSymptoms() {
        return symptoms;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setVisitDate(LocalDate visitDate) {
        this.visitDate = visitDate;
    
    }
    
    public LocalDate getVisitDate() {
        return visitDate;
    }

}
