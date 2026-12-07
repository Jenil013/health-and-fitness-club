package com.example.service;

import java.util.List;
import java.util.Scanner;

import com.example.entity.Member;
import com.example.entity.Session;
import com.example.entity.Trainer;
import com.example.entity.Fitness_Goal;
import com.example.entity.Health_Metric;
import com.example.repository.TrainerRepository;


public class TrainerService {

    private final TrainerRepository trainerRepository;
    private final Scanner scanner;

    public TrainerService(TrainerRepository trainerRepository, Scanner scanner) {
        this.trainerRepository = trainerRepository;
        this.scanner = scanner;
    }

    public Trainer findTrainerById(String trainerId) {
        return trainerRepository.findTrainerById(trainerId);
    }

    public void setAvailability(Trainer trainer) {
        // Implementation for setting trainer availability
        System.out.println("--- Set Trainer Availability ---");
        System.out.println("Enter start time (YYYY-MM-DD HH:MM): ");
        String startTime = scanner.nextLine();
        System.out.println("Enter end time (YYYY-MM-DD HH:MM): ");
        String endTime = scanner.nextLine();

        trainerRepository.saveTrainerAvailability(trainer.getTrainer_id(), startTime, endTime);
        System.out.println("Availability set successfully.");
    }

    public void viewSchedule(Trainer trainer) {
        System.out.println("--- Viewing Trainer Schedule ---");
        List<Session> sessions = trainerRepository.getSessionsForTrainer(trainer.getTrainer_id());

        if (sessions.isEmpty()) {
            System.out.println("No upcoming sessions.");
            return;
        }
        
        for (Session session : sessions) {
            System.out.println("Session ID: " + session.getSession_id());
            System.out.println("Start Time: " + session.getStart_at());
            System.out.println("End Time: " + session.getEnd_at());
            System.out.println("Room: " + session.getRoom().getRoom_id());
            System.out.println("---------------------------");
        }
    }

    public void lookupMember() {
        // Implementation for looking up member information (search by name, ID, etc.)
        System.out.println("--- Member Lookup ---");
        System.out.println("Enter member ID (0 = cancel): ");

        long memberId = Long.parseLong(scanner.nextLine().trim());
        if (memberId == 0) {
            return;
        }

        Member member = trainerRepository.findMemberById(memberId);
        if (member == null) {
            System.out.println("Member not found.");
            return;
        }

        System.out.println("--- Member Information ---");
        System.out.println("Name: " + member.getName());
        System.out.println("Email: " + member.getEmail());
        System.out.println("Phone: " + member.getPhone());
        System.out.println("Gender: " + member.getGender());
        System.out.println("Date of Birth: " + member.getDate_of_birth());

        while (true) {
            System.out.println();
            System.out.println("1. See Member's Fitness Goal");
            System.out.println("2. See Member's Health Metric");
            System.out.println("0. Back");
            System.out.print("Choice: ");
            int choice = scanner.nextInt();

            if (choice == 0) {
                return;
            } 
            
            // See Member's Fitness Goal
            else if (choice == 1) {
                Fitness_Goal fitnessGoal = trainerRepository.findFitnessGoalByMemberId(memberId);
                if (fitnessGoal == null) {
                    System.out.println("No fitness goal found for this member.");
                }
                else {
                    System.out.println("--- Fitness Goal ---");
                    System.out.println("Target weight:   " + fitnessGoal.getTarget_weight());
                    System.out.println("Target body fat: " + fitnessGoal.getTarget_body_fat());
                }
            }
            // See Member's Health Metric
            else if (choice == 2) {
                 List<Health_Metric> metrics = trainerRepository.findHealthMetricsByMemberId(memberId);
                if (metrics.isEmpty()) {
                    System.out.println("No health metrics on file.");
                } 
                else {
                    Health_Metric active = metrics.get(0);
                    System.out.println("Health Metric:");
                    System.out.println("Active: [Most Recent]");
                    System.out.printf(
                            "  ID: %d | Weight: %.1f | Height: %.1f | Body fat: %s | Heart rate: %s%n",
                            active.getHealth_metric_id(),
                            active.getWeight(),
                            active.getHeight(),
                            active.getBody_fat(),
                            active.getHeart_rate());
                    System.out.println("History:");
                    if (metrics.size() == 1) {
                        System.out.println("  (none)");
                    } 
                     else {
                        for (int i = 1; i < metrics.size(); i++) {
                            Health_Metric hm = metrics.get(i);
                            System.out.printf(
                                    "  ID: %d | Weight: %.1f | Height: %.1f | Body fat: %s | Heart rate: %s%n",
                                    hm.getHealth_metric_id(),
                                    hm.getWeight(),
                                    hm.getHeight(),
                                    hm.getBody_fat(),
                                    hm.getHeart_rate());
                        }
                    }
                }

            }
            else {
                System.out.println("Invalid choice. Please try again.");
            }
        }
    }

}
