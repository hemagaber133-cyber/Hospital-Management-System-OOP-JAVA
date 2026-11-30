//Alaa Osama
package models;

public class Admin extends Person {
    
    public Admin(String id, String name, String phone, String email, String username, String password) {

    super(id, name, phone, email, username, password, "ADMIN");
    
    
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
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
}
