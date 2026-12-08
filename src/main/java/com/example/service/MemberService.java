package com.example.service;
import com.example.entity.Health_Metric;
import com.example.entity.Member;
import com.example.repository.MemberRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import com.example.entity.Session;
import com.example.entity.Trainer;
import com.example.entity.Room;
import com.example.repository.Database;

public class MemberService {
    private final MemberRepository memberRepository;
    private final Scanner scanner;

    public MemberService(MemberRepository memberRepository, Scanner scanner) {
        this.memberRepository = memberRepository;
        this.scanner = scanner;
    }

    public Member updateFitnessGoals(Member member) {
        System.out.println("--- Update Fitness Goals ---");

        double target_weight;
        while (true) {
            try {
                System.out.print("Target Weight: ");
                target_weight = Double.parseDouble(scanner.nextLine().trim());
                if (target_weight > 0) break;
                System.out.println("Target weight must be greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid target weight. Please enter a number.");
            }
        }

        double target_body_fat;
        while (true) {
            try {
                System.out.print("Target Body Fat (%): ");
                target_body_fat = Double.parseDouble(scanner.nextLine().trim());
                if (target_body_fat >= 0 && target_body_fat <= 100) break;
                System.out.println("Target body fat must be between 0 and 100.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid target body fat. Please enter a number.");
            }
        }

        memberRepository.updateFitnessGoals(member, target_weight, target_body_fat);
        System.out.println("Fitness goals updated.");
        Member refreshedMember = memberRepository.findById(member.member_id);
        if (refreshedMember == null) {
            throw new IllegalStateException("Member was not found after updating fitness goals.");
        }
        return refreshedMember;
    }

    public Member inputHealthMetrics(Member member) {
        System.out.println("--- Input Health Metrics ---");
        double weight;
        while (true) {
            try {
                System.out.print("Weight: ");
                weight = Double.parseDouble(scanner.nextLine().trim());
                if (weight > 0) break;
                System.out.println("Weight must be greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid weight. Please enter a number.");
            }
        }

        double height;
        while (true) {
            try {
                System.out.print("Height: ");
                height = Double.parseDouble(scanner.nextLine().trim());
                if (height > 0) break;
                System.out.println("Height must be greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid height. Please enter a number.");
            }
        }

        double bodyFat;
        while (true) {
            try {
                System.out.print("Body Fat (%): ");
                bodyFat = Double.parseDouble(scanner.nextLine().trim());
                if (bodyFat >= 0 && bodyFat <= 100) break;
                System.out.println("Body fat must be between 0 and 100.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid body fat. Please enter a number.");
            }
        }

        int heartRate;
        while (true) {
            try {
                System.out.print("Heart Rate (bpm): ");
                heartRate = Integer.parseInt(scanner.nextLine().trim());
                if (heartRate > 0 && heartRate <= 250) break;
                System.out.println("Heart rate must be between 1 and 250 bpm.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid heart rate. Please enter a whole number.");
            }
        }

        memberRepository.inputHealthMetrics(member, weight, height, bodyFat, heartRate);
        System.out.println("Health metrics updated.");
        Member refreshedMember = memberRepository.findById(member.member_id);
        if (refreshedMember == null) {
            throw new IllegalStateException("Member was not found after updating health metrics.");
        }
        return refreshedMember;
    }

    public void schedulePrivateSession(Member member) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        System.out.println("--- Schedule Private Session ---");
        System.out.print("Start (yyyy-MM-dd HH:mm): ");
        String startStr = scanner.nextLine().trim();
        System.out.print("End   (yyyy-MM-dd HH:mm): ");
        String endStr = scanner.nextLine().trim();

        LocalDateTime start;
        LocalDateTime end;
        try {
            start = LocalDateTime.parse(startStr, fmt);
            end = LocalDateTime.parse(endStr, fmt);
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date/time format.");
            return;
        }

        if (!end.isAfter(start)) {
            System.out.println("End must be after start.");
            return;
        }

        List<Trainer> trainers = memberRepository.findAvailableTrainers(start, end);
        if (trainers.isEmpty()) {
            System.out.println("No trainers available for that time.");
            return;
        }
        System.out.println("--- Available Trainers ---");
        for (Trainer t : trainers) {
            System.out.printf("ID: %d | Name: %s%n", t.getTrainer_id(), t.getName());
        }

        List<Room> rooms = memberRepository.findAvailableRooms(start, end);
        if (rooms.isEmpty()) {
            System.out.println("No rooms available for that time.");
            return;
        }
        System.out.println("--- Available Rooms ---");
        for (Room r : rooms) {
            System.out.printf("ID: %d%n", r.getRoom_id());
        }

        System.out.print("Pick Trainer ID (0 = cancel): ");
        long trainerId = Long.parseLong(scanner.nextLine().trim());
        if (trainerId == 0) return;
        boolean validTrainer = trainers.stream()
                .anyMatch(t -> t.getTrainer_id().equals(trainerId));
        if (!validTrainer) {
            System.out.println("Invalid trainer (must pick from the list).");
            return;
        }

        System.out.print("Pick Room ID (0 = cancel): ");
        long roomId = Long.parseLong(scanner.nextLine().trim());
        if (roomId == 0) return;
        boolean validRoom = rooms.stream()
                .anyMatch(r -> r.getRoom_id().equals(roomId));
        if (!validRoom) {
            System.out.println("Invalid room (must pick from the list).");
            return;
        }

        try {
            Long sessionId = memberRepository.bookPrivateSession(
                    member.member_id, trainerId, roomId, start, end);
            System.out.println("Private session booked. Session ID = " + sessionId);
        } catch (IllegalArgumentException e) {
            System.out.println("Booking failed: " + e.getMessage());
        }
    }

    public void scheduleGroupClass(Member member) {

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        // Implementation for scheduling a group class
        // find upcoming group sessions
        List<Session> groups = memberRepository.findUpcomingGroupSessions();

        // list available group sessions
        List<Session> available = new ArrayList<>();
        System.out.println("--- Available Group Classes ---");
        for (Session s : groups) {

            // count enrollment for session
            long enrolled = memberRepository.countEnrollmentForSession(s.getSession_id());
            
            if (enrolled >= s.getCapacity()) continue; // full = not available
            available.add(s);
            System.out.printf(
                "ID: %d | Trainer: %s | Room: %d | %s to %s | Seats: %d/%d%n",
                s.getSession_id(),
                s.getTrainer().getName(),          
                s.getRoom().getRoom_id(),       
                s.getStart_at().format(fmt), 
                s.getEnd_at().format(fmt),
                enrolled,
                s.getCapacity()
            );
        }
        if (available.isEmpty()) {
            System.out.println("No available group classes right now.");
            return;
        }
        try{
            System.out.print("Enter session ID to join (0 = cancel): ");
            long sessionId = Long.parseLong(scanner.nextLine().trim());
            if (sessionId == 0) return;
            Session chosen = available.stream()
                .filter(s -> s.getSession_id().equals(sessionId))
                .findFirst()
                .orElse(null);
            if (chosen == null) {
                System.out.println("Invalid choice or class not available.");
                return;
            }
            boolean alreadyIn = memberRepository.isMemberEnrolled(member.member_id, sessionId);
            if (alreadyIn) {
                System.out.println("You are already registered for this class.");
                return;
            }
            memberRepository.enrollMemberInSession(member.member_id, sessionId);
            System.out.println("Registered for group class " + sessionId);
        } catch (NumberFormatException e) {
            System.out.println("Invalid number entered. Registration was not successful.");
        }
    }

    public void updatePersonalInfo(Member member) {
        // Implementation for updating personal information (address, contact info, etc.)
        Database db = memberRepository.getDB();
        Scanner input = scanner;
        System.out.println("--- Update Personal Information ---");
        System.out.println("1: Name\n2: Date of birth\n3: Gender(M/F)\n4: Email\n5: Phone\n0: Cancel");
        System.out.print("Enter option number of field to update: ");
        int opt = -1;
        while(opt == -1){
            try{
                opt = input.nextInt();
                input.nextLine(); //Get rid of leftover \n on buffer
                if(opt < 0 || opt > 5) throw new IllegalArgumentException();
            }
            catch(Exception e){
                System.err.println("Invalid option");
                opt = -1;
            }
        }
        switch (opt) {
            case 1:
                System.out.print("Enter new name: ");
                String newName = input.nextLine().trim();
                while(newName.equals("")){
                    System.err.println("New name cannot be empty.");
                    System.out.print("Enter new name: ");
                    newName = input.nextLine().trim();
                }
                member.setName(newName);
                try{
                    db.update(member);
                    System.out.println("New name saved successfully");
                }
                catch(Throwable e){
                    System.err.println("Error saving new name.");
                    e.printStackTrace();
                }
                break;
            case 2:
                LocalDate new_dob = null;
                while(new_dob == null){
                    System.out.print("Enter date of birth (yyyy-mm-dd): ");
                    String new_dob_string = input.nextLine().trim();
                    if(new_dob_string.equals("")){
                        System.out.println("DOB cannot be empty.");
                        continue;
                    }
                    try{
                        new_dob = LocalDate.parse(new_dob_string);
                    }
                    catch(Exception e){
                        System.out.println("Invalid date format");
                    }
                }
                member.setDate_of_birth(new_dob);
                try{
                    db.update(member);
                    System.out.println("Date of birth saved successfully");
                }
                catch(Throwable e){
                    System.err.println("Error saving new name.");
                    e.printStackTrace();
                }
                
                break;
            case 3:
                System.out.print("Enter gender update (M/F): ");
                String newGender = input.nextLine().trim();
                System.out.println("newGender == M: "+newGender.toUpperCase().equals("M"));
                while(!newGender.toUpperCase().equals("M") && !newGender.toUpperCase().equals("F")){
                    System.err.println("Gender must be 'M' or 'F'");
                    System.out.print("Enter gender update (M/F): ");
                    newGender = input.nextLine().trim();
                }
                member.gender = newGender;
                try{
                    db.update(member);
                    System.out.println("New gender saved successfully");
                }
                catch(Throwable e){
                    System.err.println("Error saving new gender.");
                    e.printStackTrace();
                }
                break;
            case 4:
                System.out.print("Enter new Email: ");
                String newEmail = input.nextLine().trim();
                while(newEmail.equals("")){
                    System.err.println("New Email cannot be empty.");
                    System.out.print("Enter new Email: ");
                    newEmail = input.nextLine().trim();
                }
                member.email = newEmail;
                try{
                    db.update(member);
                    System.out.println("New Email saved successfully");
                }
                catch(Throwable e){
                    System.err.println("Error saving new Email.");
                    e.printStackTrace();
                }
                break;
            case 5:
                System.out.print("Enter new Phone: ");
                String newPhone = input.nextLine().trim();
                while(newPhone.equals("")){
                    System.err.println("New Phone cannot be empty.");
                    System.out.print("Enter new Phone: ");
                    newPhone = input.nextLine().trim();
                }
                member.setPhone(newPhone);
                try{
                    db.update(member);
                    System.out.println("New Phone saved successfully");
                }
                catch(Throwable e){
                    System.err.println("Error saving new Phone.");
                    e.printStackTrace();
                }
                break;
        
            case 0:
                break;
        }

    }

    public void viewDashboard(Member member) {
        List<Health_Metric> metrics = memberRepository.findHealthMetricsByMemberId(member.member_id);

        System.out.println("--- Member Dashboard ---");
        System.out.printf("Name: %s%n", member.name);
        System.out.printf("Email: %s%n", member.email);
        System.out.printf("Phone: %s%n", member.phone);
        System.out.printf("Gender: %s%n", member.gender);
        System.out.printf("Date of Birth: %s%n", member.date_of_birth.toString());
        if (member.fitnessGoal == null) {
            System.out.println("No fitness goals set.");
        } else {
            System.out.printf("Target Weight: %.2f%n", member.fitnessGoal.getTarget_weight());
            System.out.printf("Target Body Fat: %.2f%n", member.fitnessGoal.getTarget_body_fat());
        }
        if (metrics.isEmpty()) {
            System.out.println("No health metrics on file.");
        } else {
            com.example.entity.Health_Metric latestMetric = metrics.get(0);
            System.out.printf("Current Weight: %.2f%n", latestMetric.getWeight());
            System.out.printf("Current Body Fat: %.2f%n", latestMetric.getBody_fat());
        }

    }

    public Member createMember() {
        System.out.println("Create account selected.");
        System.out.print("Enter your name: ");
        String name = scanner.nextLine();
        System.out.print("Enter your email: ");
        String newEmail = scanner.nextLine();
        System.out.print("Enter your phone: ");
        String phone = scanner.nextLine();
        System.out.print("Enter your gender: ");
        String gender = scanner.nextLine();
        System.out.print("Enter your date of birth (yyyy-MM-dd): ");
        String dobString = scanner.nextLine();
        LocalDate dob;

        try {
            dob = LocalDate.parse(dobString);
        } catch (Exception e) {
            System.out.println("Invalid date format. Please use yyyy-MM-dd.");
            return null;
        }
        Member member = new Member();
        member.name = name;
        member.email = newEmail;
        member.phone = phone;
        member.gender = gender;
        member.date_of_birth = dob;
        memberRepository.create(member);
        return inputHealthMetrics(member);
    }
}
