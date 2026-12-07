package com.example.service;
import java.util.List;
import com.example.entity.Room;
import com.example.repository.AdminRepository;
import com.example.entity.Equipment;
import com.example.entity.Maintenance_Record;
import com.example.entity.Maintenance_Task;

import java.util.Scanner;

import org.hibernate.SessionFactory;

import com.example.entity.Admin;

public class AdminService {

    private final AdminRepository adminRepository;
    private final Scanner scanner;
    private final SessionFactory sessionFactory;


    public AdminService(AdminRepository adminRepository, Scanner scanner){
        this.adminRepository = adminRepository;
        this.scanner = scanner;
        this.sessionFactory = adminRepository.getDB().getSessionFactory();
    }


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
        Scanner inputSc = scanner;
        System.out.println("--- Equipment Status ---");
        List<Equipment> equipmentList = adminRepository.getDB().retrieveAll(Equipment.class);
        //Output list to user
        System.out.println("EQUIPMENT NAME\tSTATUS");
        for(Equipment eq : equipmentList){
            System.out.println(eq.equipment_name+"\t"+eq.status);
        }
        System.out.println("Press ENTER to return");
        inputSc.nextLine();

    }
    public void logIssue(Admin admin) {
        Scanner inputSc = scanner;
        String equipString = null;
        Equipment eq = null;
        do{
            try{
                System.out.println("Enter the name/ID of the equipment with an issue: ");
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
        Boolean validInfo = false;
        String equip_status = null;

        do{
            try{
                System.out.println("Equipment status?[DAMAGED|BROKEN]: ");
                equip_status = inputSc.nextLine().trim().toUpperCase();
                if(!equip_status.equals("DAMAGED") && !equip_status.equals("BROKEN")){
                    throw new IllegalArgumentException();
                }
                eq.status = equip_status;
                Maintenance_Record mr = new Maintenance_Record(admin, eq);
                
                adminRepository.getDB().createNew(mr);
                adminRepository.getDB().update(eq);
                System.out.println("Record created successfully");

            }
            catch (Exception e){
                System.out.println("Could not create record");
            }
        } while(!validInfo);
        


    }

    //Assign repair task func
    public void assignRepairTask(){
        Scanner inputSc = scanner;
        System.out.println("--- Assign Repair Task ---");
        List<Maintenance_Record> records = adminRepository.getDB().retrieveAll(Maintenance_Record.class, 
            """
            FROM Maintenance_Record m WHERE NOT m.repair_status = 'COMPLETED'
            """);
        //Output list to user
        System.out.println("MAINTENANCE ID\tREPAIR STATUS");
        for(Maintenance_Record mr : records){
            System.out.println(mr.maintenance_id+"\t"+mr.repair_status);
        }
        //Prompt for id of MR
        Maintenance_Record mRecord = null;
        do{
            try{
                System.out.println("Enter ID of record to assign a repair task: ");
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

        System.out.println("Enter repair task to be assigned: ");
        String repairTask = inputSc.nextLine().trim();
        Maintenance_Task mt = new Maintenance_Task(repairTask);
        
        mRecord.addTask(mt);
        
        adminRepository.getDB().createNew(mt);
        adminRepository.getDB().update(mRecord);
        
        System.out.println("Repair Task assigned successfully");
        
    }

    public void trackRepairStatus() {
        //Repair Status values {UNASSIGNED, ASSIGNED, IN PROGRESS, COMPLETED}
        // Implementation for tracking repair status of equipment
        Scanner inputSc = scanner;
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

        Scanner inputSc = scanner;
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
