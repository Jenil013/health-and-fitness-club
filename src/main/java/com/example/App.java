package com.example;

import java.time.LocalDate;
import java.util.Scanner;

import com.example.entity.Member;

import com.example.repository.Database;
import com.example.repository.MemberRepository;
import com.example.service.MemberService;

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

    }
    public static void AdminUser() {

    }

}
