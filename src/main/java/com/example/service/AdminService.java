package com.example.service;
import java.util.List;
import com.example.entity.Room;
import com.example.repository.AdminRepository;
import com.example.entity.Equipment;
import com.example.entity.Maintenance_Record;

import java.util.Scanner;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import com.example.entity.Admin;

public class AdminService {

    private AdminRepository adminRepository;

    public AdminService(AdminRepository adminRepository){
        this.adminRepository = adminRepository;
    }

    private final SessionFactory sessionFactory = adminRepository.getDB().getSessionFactory();

    public void close() {
        sessionFactory.close();
    }
    public Admin findAdminById(String adminId) {
        try (org.hibernate.Session session = sessionFactory.openSession()) {
            return session.get(Admin.class, adminId);
        }
    }
    
    // Class Management Methods
    public void scheduleClass() {
        // Implementation for scheduling a class
    }
    public void assignRoom() {
        // Implementation for assigning a room for a class
    }
    public void assignTrainer() {
        // Implementation for assigning a trainer to a class
    }
    public void updateSchedules() {
        // Implementation for updating class schedules
    }

    // Equipment Maintenance Methods

    public void viewEquipmentStatus(){
        System.out.println("--- Equi");
    }
    public void logIssue() {
        // Implementation for logging equipment issues
        Scanner inputSc = new Scanner(System.in);
        String equipString = null;
        Equipment eq = null;
        //Prompt for equipment ID or name. Retrieve equipment. Loop until equipment found
        System.out.println("Enter ID of equipment with issue: ");
        do{
            try{
                System.out.println("Enter the name/ID of the equipment: ");
                equipString = inputSc.nextLine().trim();
                long equip_id = Long.parseLong(equipString);
                eq = adminRepository.getDB().retrieve(Equipment.class, equip_id);
            }
            catch(NumberFormatException e){//Try associating with a name instead of ID
                eq = adminRepository.getDB().retrieve(Equipment.class, "equipment_name = '"+equipString+"'");
            }
            catch (Exception e){
                
            }
            if(eq == null){
                System.out.println("Invalid Equipment");
            }
        } while(eq == null);
        
        //Enter record details
        //Create new Maintenance Record
        //Change Equipment Status NORMAL --> DAMAGED; DAMAGED --> DAMAGED
        //Save Equipment and Maintenance Record


    }

    //Assign repair task func

    public void trackRepairStatus() {
        //Repair Status values {UNASSIGNED, ASSIGNED, IN PROGRESS, COMPLETED}
        // Implementation for tracking repair status of equipment
        Scanner inputSc = new Scanner(System.in);
        System.out.println("--- Equipment Repair Status ---");
        List<Maintenance_Record> records = adminRepository.getDB().retrieveAll(Maintenance_Record.class, 
            """
            FROM Maintenance_Record m WHERE m.repair_status = 'ASSIGNED' OR 
            m.repair_status = 'IN PROGRESS'
            """);
        //Output list to user
        System.out.println("MAINTENANCE ID\tREPAIR STATUS");
        for(Maintenance_Record mr : records){
            System.out.println(mr.maintenance_id+"\t"+mr.repair_status);
        }
        //Prompt for id of repair status to change
        Maintenance_Record mRecord = null;
        do{
            try{
                System.out.println("Enter ID of Repair to Update [0 to cancel]: ");
                long recID = inputSc.nextLong();
                if(recID == 0) break;
                for(Maintenance_Record mr : records){
                    if(mr.maintenance_id == recID){
                        mRecord = mr;
                        break;
                    }
                }
                if(mRecord == null){
                   throw new NullPointerException();
                }
            } catch (Exception e){
                System.out.println("Invalid ID");
            }
            
        } while(mRecord == null);
        //Update MR
        Boolean validStatus = false;
        String newStatus;
        do{
            System.out.println("Enter new repair status [ASSIGNED|IN PROGRESS|COMPLETED]: ");
            newStatus = inputSc.nextLine().trim().toUpperCase();
            if(newStatus == "ASSIGNED" || newStatus == "IN PROGRESS" || newStatus == "COMPLETED"){
                validStatus = true;
            }
        }while(!validStatus);

        mRecord.repair_status = newStatus;
        try{
            adminRepository.getDB().update(mRecord);
            System.out.println("Record updated successfully");
        }
        catch (Throwable e){
            e.printStackTrace();
        }
        
    }


    public void associateEquipmentWithRoom() {
        //Implementation for associating equipment with a specific room
        //Prompt for equipment to associate 
        //Loop until found or cancel
        //Display Rooms and IDs
        //Choose room --> confirm --> success/fail

        Scanner inputSc = new Scanner(System.in);
        Equipment eq = null;
        Room room = null;
        System.out.println("--- Associate Equipment with Room ---");
        
        
        String equipString = "";

        do{
            try{
                System.out.println("Enter the name/ID of the equipment: ");
                equipString = inputSc.nextLine().trim();
                long equip_id = Long.parseLong(equipString);
                eq = adminRepository.getDB().retrieve(Equipment.class, equip_id);
            }
            catch(NumberFormatException e){//Try associating with a name instead of ID
                eq = adminRepository.getDB().retrieve(Equipment.class, "equipment_name = '"+equipString+"'");
            }
            if(eq == null){
                System.out.println("Invalid Equiment");
            }
        } while(eq == null);
        
        
        do{
            System.out.println("Enter ID of room to associate equipment with: ");
            try{
                long room_id = inputSc.nextLong();
                inputSc.nextLine();
                room = adminRepository.getDB().retrieve(Room.class, room_id);
            }
            catch(Exception e){

            }
            if(room == null){
                System.out.println("Invalid room ID");
            }

        } while(room == null);
        try{
            Room prevRoom = eq.getRoom();
            prevRoom.removeEquipment(eq);
            room.associateEquipment(eq);
            adminRepository.getDB().update(prevRoom);
            adminRepository.getDB().update(room);
            adminRepository.getDB().update(eq);
            System.out.println("Equipment associated with room successfully");
        } catch (Exception e){
            System.out.println("Equipment could not be asociated with the room");
        }

    }

}
