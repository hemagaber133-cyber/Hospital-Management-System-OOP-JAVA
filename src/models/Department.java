// Ammar Yasser
package models;

import java.io.Serializable;
import java.util.ArrayList;

public class Department implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private String deptId;
    private String deptName;
    private String description;
    private ArrayList<String> doctorIds;

    public Department(String deptId, String deptName, String description) {
        this.deptId = deptId;
        this.deptName = deptName;
        this.description = description;
        this.doctorIds = new ArrayList<>();
    }

    public void assignDoctor(String docId) {
        if (!doctorIds.contains(docId)) { 
            doctorIds.add(docId);
        }
    }

    public void removeDoctor(String docId) {
        doctorIds.remove(docId);
    }

    public String getDeptId() { return deptId; }
    public void setDeptId(String deptId) { this.deptId = deptId; }

    public String getDeptName() { return deptName; }
    public void setDeptName(String deptName) { this.deptName = deptName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public ArrayList<String> getDoctorIds() { return doctorIds; }
    public void setDoctorIds(ArrayList<String> doctorIds) { this.doctorIds = doctorIds; }

    @Override
    public String toString() {
        return deptId + " - " + deptName;
    }
}
