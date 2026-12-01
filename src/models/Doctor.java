// Ammar Yasser
package models;

public class Doctor extends Person {
    
    private static final long serialVersionUID = 1L;
    
    // Attributes 
    private String specialization;
    private String departmentId;

    // Constructor 
    public Doctor(String id, String name, String phone, String email, String username, String password, String specialization, String departmentId) {
        super(id, name, phone, email, username, password, "DOCTOR"); 
        this.specialization = specialization;
        this.departmentId = departmentId;
    }

    @Override
    public String[] getPermissions() {
        return new String[] { "MANAGE_APPOINTMENTS", "VIEW_MEDICAL_RECORDS", "PROFILE" };
    }

    // Getters & Setters
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public String getDepartmentId() { return departmentId; }
    public void setDepartmentId(String departmentId) { this.departmentId = departmentId; }
}
