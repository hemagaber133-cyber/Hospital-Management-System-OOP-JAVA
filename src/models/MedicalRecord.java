package models;

import java.io.Serializable;
import java.time.LocalDate;

public class MedicalRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String recordId;
    private String patientId;
    private String doctorId;
    private String symptoms;
    private String diagnosis;
    private LocalDate visitDate;

    public MedicalRecord(String recordId, String patientId, String doctorId,
                         String symptoms, String diagnosis, LocalDate visitDate) {
        this.recordId = recordId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.symptoms = symptoms;
        this.diagnosis = diagnosis;
        this.visitDate = visitDate;
    }

    public String getRecordId() {
        return recordId;
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(String doctorId) {
        this.doctorId = doctorId;
    }

    public String getSymptoms() {
        return symptoms;
    }

    public void setSymptoms(String symptoms) {
        this.symptoms = symptoms;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public LocalDate getVisitDate() {
        return visitDate;
    }

    public void setVisitDate(LocalDate visitDate) {
        this.visitDate = visitDate;
    }

    @Override
    public String toString() {
        return recordId + " - " + patientId + " - " + diagnosis + " (" + visitDate + ")";
    }
}
