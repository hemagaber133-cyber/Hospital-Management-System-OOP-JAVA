//Abdelrahim Gaber
package storage;

import java.io.Serializable;
import java.util.ArrayList;
import models.*;

public class HospitalData implements Serializable{
    private static final long serialVersionUID=1L;

    //
    public ArrayList<Person> users;
    public ArrayList<Department> departments;
    public ArrayList<Appointment> appointments;
    public ArrayList<MedicalRecord> medicalRecords;
    //
    public HospitalData() {
        this.users = new ArrayList<>();
        this.departments = new ArrayList<>();
        this.appointments = new ArrayList<>();
        this.medicalRecords = new ArrayList<>();
    }
}