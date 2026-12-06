package com.example.service;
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


public class MemberService {
    private final MemberRepository memberRepository;
    private final Scanner scanner;

    public MemberService(MemberRepository memberRepository, Scanner scanner) {
        this.memberRepository = memberRepository;
        this.scanner = scanner;
    }

    public void updateFitnessGoals(Member member) {
        System.out.println("--- Update Fitness Goals ---");
        System.out.print("Target Weight: ");
        double target_weight = scanner.nextDouble();
        System.out.print("Target Body Fat: ");
        double target_body_fat = scanner.nextDouble();

        memberRepository.updateFitnessGoals(member, target_weight, target_body_fat);
    }

    public void inputHealthMetrics(Member member) {
        System.out.println("--- Input Health Metrics ---");
        System.out.print("Weight: ");
        double weight = scanner.nextDouble();
        System.out.print("Height: ");
        double height = scanner.nextDouble();
        memberRepository.inputHealthMetrics(member, weight, height);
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
        long trainerId = scanner.nextLong();
        if (trainerId == 0) return;
        boolean validTrainer = trainers.stream()
                .anyMatch(t -> t.getTrainer_id().equals(trainerId));
        if (!validTrainer) {
            System.out.println("Invalid trainer (must pick from the list).");
            return;
        }

        System.out.print("Pick Room ID (0 = cancel): ");
        long roomId = scanner.nextLong();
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
        System.out.print("Enter session ID to join (0 = cancel): ");
        long sessionId = scanner.nextLong();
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
    }

    public void updatePersonalInfo() {
        // Implementation for updating personal information (address, contact info, etc.)
    }

    public void viewDashboard(Member member) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'viewDashboard'");
    }
    public Member createMember() {
        System.out.println("Create account selected.");
        scanner.nextLine();
        System.out.print("Enter your name: ");
        String name = scanner.nextLine();
        System.out.print("Enter your email: ");
        String newEmail = scanner.nextLine();
        System.out.print("Enter your phone: ");
        String phone = scanner.nextLine();
        System.out.print("Enter your gender: ");
        String gender = scanner.nextLine();
        System.out.print("Enter your date of birth (yyyy-MM-dd): ");
        String dobStr = scanner.nextLine();
        LocalDate dob;
        try {
            dob = LocalDate.parse(dobStr);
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
        return member;
    }
}
