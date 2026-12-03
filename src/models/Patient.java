package models;

public class Patient extends Person {

    private static final long serialVersionUID = 1L;
    
    private int age;
    private String gender;
    private String bloodType;

    public Patient(String id, String name, String phone, String email,
                   String username, String password,
                   int age, String gender, String bloodType) {
        super(id, name, phone, email, username, password, "PATIENT");
        this.age = age;
        this.gender = gender;
        this.bloodType = bloodType;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getBloodType() {
        return bloodType;
    }

    public void setBloodType(String bloodType) {
        this.bloodType = bloodType;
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
   
