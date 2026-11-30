//Abdelrahim Gaber
package storage;

import java.io.*;
import models.Admin;

public class FileManager{
    
    private static final String FILE_PATH ="hospital_data.dat";

    // Save
    public static void saveData(HospitalData data){
        
        try(ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_PATH))){
            oos.writeObject(data);
        } 
        
        //Error Case
        catch(IOException e){
            System.err.println("Error saving data to file: " + e.getMessage());
        }
    }

    // Loud
    public static HospitalData loadData(){
        File file = new File(FILE_PATH);
        
        
        if (!file.exists()){
            
            HospitalData initialData = new HospitalData();
            
            // Default Admin to get access for frist time 
            initialData.users.add(new Admin("ADM-1","System Admin","01000000000","admin@hospital.com","admin","1234"));
            
            saveData(initialData);
            return initialData;
        }

        try(ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_PATH))){
            return(HospitalData) ois.readObject();
        } 
        
       
        catch(IOException | ClassNotFoundException e){
           
            System.err.println("Error loading data from file: " + e.getMessage());
            return new HospitalData();
        
        }
    }
}