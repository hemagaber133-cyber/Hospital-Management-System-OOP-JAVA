// Abdelrahim Gaber 
package models;

import java.io.Serializable;

public abstract class Person implements Serializable{
    
   private static final long serialVersionUID=1L;
    //Attributes
    private final String id; 
    private String name;
    private String phone;
    private String email;
    private String username;
    private String password;
    private String role; 
    //Constructor
    public Person(String id,String name,String phone,String email,String username,String password,String role){
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.username = username;
        this.password = password;
        this.role = role;
    }
    //Permissions
    public abstract String[] getPermissions();
    //Getters
    public String getId(){   return id;}
    public String getName(){    return name;}
    public String getPhone(){      return phone;}
    public String getEmail(){         return email;}
    public String getUsername(){         return username;}
    public String getPassword(){            return password;}
    public String getRole(){                   return role;}
    //Setters
    public void setName(String name){   this.name = name;}
    public void setPhone(String phone){    this.phone = phone;}
    public void setEmail(String email){      this.email = email;}
    public void setUsername(String username){   this.username = username;}
    public void setPassword(String password){      this.password = password;}
    public void setRole(String role){                this.role = role;}
    
    @Override
    public String toString(){
        return id + " - " + name + " (" + role + ")";
    }
}