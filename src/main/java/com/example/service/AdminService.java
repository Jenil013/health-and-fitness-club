package com.example.service;
import java.util.List;
import com.example.entity.Room;
import com.example.entity.Equipment;
import com.example.entity.Maintenance_Record;
import com.example.entity.Maintenance_Task;

import java.util.Scanner;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Comparator;

import com.example.entity.Admin;
import com.example.entity.Trainer;
import com.example.entity.Session;
import com.example.repository.AdminRepository;
import com.example.repository.MemberRepository;

public class AdminService {

    private AdminRepository adminRepository;
    private final MemberRepository memberRepository; // reused for availability lookups
    private Scanner scanner;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");


    public AdminService(AdminRepository adminRepository, MemberRepository memberRepository, Scanner scanner) {
        this.adminRepository = adminRepository;
        this.memberRepository = memberRepository;
        this.scanner = scanner;
    }
   
    public Admin findAdminById(String adminId) {
        try {
            return adminRepository.findAdminById(Long.parseLong(adminId.trim()));
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    // Class Management Methods
    public void scheduleClass(Admin admin) {
        System.out.println("--- Schedule a Group Class ---");
        try {
            System.out.print("Start (YYYY-MM-DD HH:MM): ");
            LocalDateTime start = LocalDateTime.parse(scanner.nextLine().trim(), FMT);
            System.out.print("End   (YYYY-MM-DD HH:MM): ");
            LocalDateTime end = LocalDateTime.parse(scanner.nextLine().trim(), FMT);
            if (!end.isAfter(start)) {
                System.out.println("End time must be after start time.");
                return;
            }
            if (!start.isAfter(LocalDateTime.now())) {
                System.out.println("Start time must be in the future.");
                return;
            }
            // Room
            List<Room> rooms = memberRepository.findAvailableRooms(start, end);
            if (rooms.isEmpty()) {
                System.out.println("No rooms available for that time.");
                return;
            }
            System.out.println("Available rooms:");
            for (Room r : rooms) {
                System.out.println("  Room " + r.getRoom_id());
            }
            System.out.print("Choose room ID: ");
            Long roomId = Long.parseLong(scanner.nextLine().trim());
            if (rooms.stream().noneMatch(r -> r.getRoom_id().equals(roomId))) {
                System.out.println("Invalid room selection.");
                return;
            }
            // Trainer
            List<Trainer> trainers = memberRepository.findAvailableTrainers(start, end);
            if (trainers.isEmpty()) {
                System.out.println("No trainers available for that time.");
                return;
            }
            System.out.println("Available trainers:");
            for (Trainer t : trainers) {
                System.out.println("  " + t.getTrainer_id() + " - " + t.getName());
            }
            System.out.print("Choose trainer ID: ");
            Long trainerId = Long.parseLong(scanner.nextLine().trim());
            if (trainers.stream().noneMatch(t -> t.getTrainer_id().equals(trainerId))) {
                System.out.println("Invalid trainer selection.");
                return;
            }
            // Capacity
            System.out.print("Capacity: ");
            int capacity = Integer.parseInt(scanner.nextLine().trim());
            if (capacity <= 0) {
                System.out.println("Capacity must be positive.");
                return;
            }
            Long sessionId = adminRepository.createGroupSession(
                    admin.getAdmin_id(), roomId, trainerId, capacity, start, end);
            System.out.println("Group class scheduled. Session ID: " + sessionId);
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format. Use YYYY-MM-DD HH:MM.");
        } catch (NumberFormatException e) {
            System.out.println("Invalid number entered.");
        } catch (RuntimeException e) {
            System.out.println("Could not schedule class: " + e.getMessage());
        }
    }


    public void updateSchedules() {
        System.out.println("--- Update a Group Class ---");
        List<Session> classes = memberRepository.findUpcomingGroupSessions().stream().sorted(Comparator.comparing(Session::getStart_at)).toList();
        if (classes.isEmpty()) {
            System.out.println("No upcoming group classes.");
            return;
        }
        System.out.println("Upcoming group classes:");
        for (Session s : classes) {
            System.out.println("  " + describe(s));
        }
        try {
            System.out.print("Enter session ID to update (0 = cancel): ");
            Long sessionId = Long.parseLong(scanner.nextLine().trim());
            if (sessionId == 0) {
                return;
            }
            if (classes.stream().noneMatch(s -> s.getSession_id().equals(sessionId))) {
                System.out.println("Invalid session selection.");
                return;
            }
            while (true) {
                Session current = adminRepository.findGroupSessionById(sessionId);
                if (current == null) {
                    System.out.println("Session no longer exists.");
                    return;
                }
                System.out.println();
                System.out.println("Current: " + describe(current));
                System.out.println("What would you like to change?");
                System.out.println("  1. Start and end time");
                System.out.println("  2. Capacity");
                System.out.println("  3. Room");
                System.out.println("  4. Trainer");
                System.out.println("  0. Done");
                System.out.print("Choice: ");
                String input = scanner.nextLine().trim();
                try {
                    switch (input) {
                        case "0":
                            return;
                        case "1":
                            changeTimes(current);
                            break;
                        case "2":
                            changeCapacity(current);
                            break;
                        case "3":
                            changeRoom(current);
                            break;
                        case "4":
                            changeTrainer(current);
                            break;
                        default:
                            System.out.println("Invalid choice. Try again.");
                    }
                } catch (DateTimeParseException e) {
                    System.out.println("Invalid date format. Use YYYY-MM-DD HH:MM.");
                } catch (NumberFormatException e) {
                    System.out.println("Invalid number entered.");
                } catch (RuntimeException e) {
                    System.out.println("Could not update class: " + e.getMessage());
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid number entered.");
        }
    }

    // ---- helpers for updateSchedules ----
    private String describe(Session s) {
        long enrolled = memberRepository.countEnrollmentForSession(s.getSession_id());
        return String.format("ID %d | %s -> %s | Room %d | Trainer %d - %s | Capacity %d (enrolled %d)",
                s.getSession_id(), s.getStart_at().format(FMT), s.getEnd_at().format(FMT),
                s.getRoom().getRoom_id(), s.getTrainer().getTrainer_id(), s.getTrainer().getName(),
                s.getCapacity(), enrolled);
    }
    
    private void changeTimes(Session current) {
        Long id = current.getSession_id();
        System.out.print("New start (YYYY-MM-DD HH:MM): ");
        LocalDateTime start = LocalDateTime.parse(scanner.nextLine().trim(), FMT);
        System.out.print("New end   (YYYY-MM-DD HH:MM): ");
        LocalDateTime end = LocalDateTime.parse(scanner.nextLine().trim(), FMT);
        if (!end.isAfter(start)) {
            System.out.println("End time must be after start time.");
            return;
        }
        if (!start.isAfter(LocalDateTime.now())) {
            System.out.println("Start time must be in the future.");
            return;
        }
        Long roomId = current.getRoom().getRoom_id();
        Long trainerId = current.getTrainer().getTrainer_id();
        // Keep current room/trainer if still free for the new window, otherwise pick replacements.
        List<Room> rooms = adminRepository.findAvailableRoomsExcluding(start, end, id);
        if (rooms.stream().noneMatch(r -> r.getRoom_id().equals(current.getRoom().getRoom_id()))) {
            System.out.println("Current room is not free for that time.");
            roomId = pickRoom(rooms);
            if (roomId == null) {
                return;
            }
        }
        List<Trainer> trainers = adminRepository.findAvailableTrainersExcluding(start, end, id);
        if (trainers.stream().noneMatch(t -> t.getTrainer_id().equals(current.getTrainer().getTrainer_id()))) {
            System.out.println("Current trainer is not available for that time.");
            trainerId = pickTrainer(trainers);
            if (trainerId == null) {
                return;
            }
        }
        adminRepository.updateGroupSession(id, start, end, current.getCapacity(), roomId, trainerId);
        System.out.println("Class time updated.");
    }
    
    private void changeCapacity(Session current) {
        System.out.print("New capacity: ");
        int capacity = Integer.parseInt(scanner.nextLine().trim());
        long enrolled = memberRepository.countEnrollmentForSession(current.getSession_id());
        if (capacity <= 0) {
            System.out.println("Capacity must be positive.");
            return;
        }
        if (capacity < enrolled) {
            System.out.println("Capacity cannot be less than current enrollment (" + enrolled + ").");
            return;
        }
        adminRepository.updateGroupSession(current.getSession_id(), current.getStart_at(), current.getEnd_at(),
                capacity, current.getRoom().getRoom_id(), current.getTrainer().getTrainer_id());
        System.out.println("Capacity updated.");
    }
    
    private void changeRoom(Session current) {
        List<Room> rooms = adminRepository.findAvailableRoomsExcluding(
                current.getStart_at(), current.getEnd_at(), current.getSession_id());
        Long roomId = pickRoom(rooms);
        if (roomId == null) {
            return;
        }
        adminRepository.updateGroupSession(current.getSession_id(), current.getStart_at(), current.getEnd_at(),
                current.getCapacity(), roomId, current.getTrainer().getTrainer_id());
        System.out.println("Room updated.");
    }
    
    private void changeTrainer(Session current) {
        List<Trainer> trainers = adminRepository.findAvailableTrainersExcluding(
                current.getStart_at(), current.getEnd_at(), current.getSession_id());
        Long trainerId = pickTrainer(trainers);
        if (trainerId == null) {
            return;
        }
        adminRepository.updateGroupSession(current.getSession_id(), current.getStart_at(), current.getEnd_at(),
                current.getCapacity(), current.getRoom().getRoom_id(), trainerId);
        System.out.println("Trainer updated.");
    }
    
    // Returns chosen id, or null if none available / invalid.
    private Long pickRoom(List<Room> rooms) {
        if (rooms.isEmpty()) {
            System.out.println("No rooms available for that time.");
            return null;
        }
        System.out.println("Available rooms:");
        for (Room r : rooms) {
            System.out.println("  Room " + r.getRoom_id());
        }
        System.out.print("Choose room ID: ");
        Long roomId = Long.parseLong(scanner.nextLine().trim());
        if (rooms.stream().noneMatch(r -> r.getRoom_id().equals(roomId))) {
            System.out.println("Invalid room selection.");
            return null;
        }
        return roomId;
    }
    
    private Long pickTrainer(List<Trainer> trainers) {
        if (trainers.isEmpty()) {
            System.out.println("No trainers available for that time.");
            return null;
        }
        System.out.println("Available trainers:");
        for (Trainer t : trainers) {
            System.out.println("  " + t.getTrainer_id() + " - " + t.getName());
        }
        System.out.print("Choose trainer ID: ");
        Long trainerId = Long.parseLong(scanner.nextLine().trim());
        if (trainers.stream().noneMatch(t -> t.getTrainer_id().equals(trainerId))) {
            System.out.println("Invalid trainer selection.");
            return null;
        }
        return trainerId;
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
                validInfo = true;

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
                System.out.println("Enter ID of record to assign a repair task [0 to cancel]: ");
                long recID = Long.parseLong(inputSc.nextLine().trim());
                if(recID == 0) return;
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
        if (repairTask.isEmpty()) {
            System.out.println("Repair task cannot be empty.");
            return;
        }
        Maintenance_Task mt = new Maintenance_Task(repairTask);
        
        mRecord.addTask(mt);
        mRecord.repair_status = "ASSIGNED";
        // Persist via the record merge so the linked Maintenance_Record is not treated as transient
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
                long recID = Long.parseLong(inputSc.nextLine().trim());
                if(recID == 0) return;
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
            if(newStatus.equals("ASSIGNED") || newStatus.equals("IN PROGRESS") || newStatus.equals("COMPLETED")){
                validStatus = true;
            } else {
                System.out.println("Invalid status.");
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
