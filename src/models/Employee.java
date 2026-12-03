
package models;

public class Employee extends Person {

    private static final long serialVersionUID = 1L;
    private String shift;

    public Employee(String id, String name, String phone, String email,
                    String username, String password, String shift) {
        super(id, name, phone, email, username, password, "EMPLOYEE");
        this.shift = shift;
    }

    public String getShift() {
        return shift;
    }

    public void setShift(String shift) {
        this.shift = shift;
    }

    @Override
    public String[] getPermissions() {
        return new String[] {
            "MANAGE_USERS",
            "MANAGE_DEPARTMENTS",
            "MANAGE_APPOINTMENTS",
            "VIEW_REPORTS",
            "VIEW_MEDICAL_RECORDS",
            "PROFILE"
        };
    }
}
   
