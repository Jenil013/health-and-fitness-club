package com.example;

import java.time.LocalDate;
import java.util.Scanner;

import com.example.entity.Admin;
import com.example.entity.Member;
import com.example.entity.Trainer;
import com.example.repository.Database;
import com.example.repository.MemberRepository;
import com.example.repository.TrainerRepository;
import com.example.repository.AdminRepository;
import com.example.service.AdminService;
import com.example.service.MemberService;
import com.example.service.TrainerService;

/**
 * Hello world!
 *
 */
public class App 
{
    public static void main(String[] args)
    {
        try {
            Database db = new Database();
            System.out.println("Database and Hibernate tables initialized");
        } catch (Throwable e) {
            e.printStackTrace();
        }
        boolean exit = true;
        System.out.println("Welcome to the Health and Fitness Club Management System!");
        System.out.println("Please select your user type:");
        System.out.println("1. Member");
        System.out.println("2. Trainer");
        System.out.println("3. Admin");
        while (exit) {
            System.out.print("Enter your choice (1-3): ");
            Scanner scanner = new Scanner(System.in);
            int choice = scanner.nextInt();
            scanner.close();
            switch (choice) {
                case 1:
                    MemberUser();
                    break;
                case 2:
                    TrainerUser();
                    break;
                case 3:
                    AdminUser();
                    break;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    public static void MemberUser() {
        System.out.println("Welcome, Member!");
        Member member = null;
        MemberRepository memberRepository = new MemberRepository();
        MemberService memberService = new MemberService(memberRepository);
        System.out.println("Log in, or create an account? (1. Log in, 2. Create account)");
        Scanner scanner = new Scanner(System.in);
        int choice = scanner.nextInt();
        switch (choice) {
            case 1:
                System.out.println("Log in selected.");
                System.out.print("Enter your email: ");
                String email = scanner.next();
                member = memberRepository.findByEmail(email);
                if (member == null) {
                    System.out.println("No account found with that email.");
                }
                break;
            case 2:
                System.out.println("Create account selected.");
                Scanner sc = new Scanner(System.in);
                System.out.print("Enter your name: ");
                String name = sc.nextLine();
                System.out.print("Enter your email: ");
                String newEmail = sc.nextLine();
                System.out.print("Enter your phone: ");
                String phone = sc.nextLine();
                System.out.print("Enter your gender: ");
                String gender = sc.nextLine();
                System.out.print("Enter your date of birth (yyyy-MM-dd): ");
                String dobStr = sc.nextLine();
                LocalDate dob;
                try {
                    dob = LocalDate.parse(dobStr);
                } catch (Exception e) {
                    System.out.println("Invalid date format. Please use yyyy-MM-dd.");
                    return;
                }
                member = new Member();
                member.name = name;
                member.email = newEmail;
                member.phone = phone;
                member.gender = gender;
                member.date_of_birth = dob;

                memberRepository.create(member);
                break;
            default:
                System.out.println("Invalid choice. Try again.");
        }
        System.out.println("Welcome, " + member.getName() + "!");
        System.out.println("Main Menu:");
        System.out.println("1. View Dashboard");
        System.out.println("2. Update Fitness Goals");
        System.out.println("3. View Health Metrics");
        System.out.println("4. Schedule a private session");
        System.out.println("5. Register for a group class");
        System.out.println(": ");
        Scanner scanner2 = new Scanner(System.in);
        int mainChoice = scanner2.nextInt();
        switch (mainChoice) {
            case 1:
                System.out.println("View Dashboard selected.");
                memberService.viewDashboard(member);
                break;
            case 2:
                System.out.println("Update Fitness Goals selected.");
                memberService.updateFitnessGoals(member);
                break;
            case 3:
                System.out.println("Input Health Metrics selected.");
                memberService.inputHealthMetrics(member);
                break;
            case 4:
                System.out.println("Schedule a private session selected.");
                memberService.schedulePrivateSession(member);
                break;
            case 5:
                System.out.println("Register for a group class selected.");
                memberService.scheduleGroupClass(member);
                break;
            default:
                System.out.println("Invalid choice. Try again.");
        }
    }
    public static void TrainerUser() {
        System.out.println("Welcome, Trainer!");
        Scanner scanner = new Scanner(System.in);
        System.out.println("Please login with your trainer ID: ");
        String trainerId = scanner.nextLine();
        TrainerRepository trainerRepository = new TrainerRepository();
        TrainerService trainerService = new TrainerService(trainerRepository);
        Trainer trainer = trainerService.findTrainerById(trainerId);
        System.out.println("Welcome, Trainer " + trainer.getName() + "!");
        System.out.println("Main Menu:");
        System.out.println("1. Set Availability");
        System.out.println("2. View Schedule");
        System.out.println("3. Lookup Member Information");
        System.out.print("Enter your choice (1-3): ");
        int choice = scanner.nextInt();
        switch (choice) {
            case 1:
                trainerService.setAvailability(trainer);
                break;
            case 2:
                trainerService.viewSchedule(trainer);
                break;
            case 3:
                trainerService.lookupMember();
                break;
            default:
                System.out.println("Invalid choice. Try again.");
        }

    }
    public static void AdminUser() {
        System.out.println("Welcome, Admin!");
        System.out.println("Please login with your admin ID: ");
        Scanner scanner = new Scanner(System.in);
        String adminId = scanner.nextLine();
        AdminRepository adminRepository = new AdminRepository();
        AdminService adminService = new AdminService();
        Admin admin = adminService.findAdminById(adminId);
        System.out.println("Welcome, Admin " + admin.getName() + "!");
        System.out.println("Main Menu:");
        System.out.println("1. Schedule a Class");
        System.out.println("2. Assign Room for a Class");
        System.out.println("3. Assign Trainer to a Class");
        System.out.println("4. Update Class Schedules");
        System.out.println("5. Log Equipment Issue");
        System.out.println("6. Track Equipment Repair Status");
        System.out.println("7. Assign Equipment to Classes/Rooms");
        System.out.println("8. Associate Equipment with a Room");
        System.out.print("Enter your choice (1-8): ");
        int choice = scanner.nextInt();
        switch (choice) {
            case 1:
                adminService.scheduleClass();
                break;
            case 2:
                adminService.assignRoom();
                break;
            case 3:
                adminService.assignTrainer();
                break;
            case 4:
                adminService.updateSchedules();
                break;
            case 5:
                adminService.logIssue();
                break;
            case 6:
                adminService.trackRepairStatus();
                break;
            case 7:
                adminService.assignEquipment();
                break;
            case 8:
                adminService.associateEquipmentWithRoom();
                break;
            default:
                System.out.println("Invalid choice. Try again.");
        }
    }

}
