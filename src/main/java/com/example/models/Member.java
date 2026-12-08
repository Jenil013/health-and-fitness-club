package com.example.models;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.CascadeType;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.persistence.Column;

@Entity
@Table(name = "member")
public class Member {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long member_id;

    @Column(name = "name", nullable = false)
    public String name;

    @Column(name = "email", unique = true)
    public String email;

    @Column(name = "phone")
    public String phone;

    @Column(name = "gender")
    public String gender;

    @Column(name = "date_of_birth")
    public LocalDate date_of_birth;

    @OneToOne(mappedBy = "member", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    public Fitness_Goal fitnessGoal;

    @OneToMany(mappedBy = "member", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @OrderBy("health_metric_id ASC")
    public List<Health_Metric> healthMetrics = new ArrayList<>();

    // participates table
    @ManyToMany
    @JoinTable(
        name = "participates",
        joinColumns = @JoinColumn(name = "member_id"),
        inverseJoinColumns = @JoinColumn(name = "session_id")
    )
    public Set<Session> sessions = new HashSet<>();


    public Member(){//Needed for Hibernate mapping

    }

    public Member(String name, String email, String phone, String gender, LocalDate dob){
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.gender = gender;
        this.date_of_birth = dob;
    }

    //Some parts of the code already depend on the setters so I just left them even
    // though we discussed removing them
    public void setMember_id(Long member_id) {
        this.member_id = member_id;
    }


    public void setName(String name) {
        this.name = name;
    }


    public void setEmail(String email) {
        this.email = email;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }


    public void setGender(String gender) {
        this.gender = gender;
    }

    public void setDate_of_birth(LocalDate date_of_birth) {
        this.date_of_birth = date_of_birth;
    }
    // Getters
    public Long getMember_id() { return member_id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getGender() { return gender; }
    public LocalDate getDate_of_birth() { return date_of_birth; }
   
}
