package com.example;

import java.time.LocalDate;

// import java.sql.Connection;
// import java.sql.DriverManager;
// import java.sql.SQLException;

import com.example.repository.Database;
import com.example.repository.MemberRepository;
import com.example.service.MemberService;
import com.example.entity.*;


public class App 
{
    public static void main(String[] args)
    {
        Database db;
        try{
            db = new Database();
            if(db != null){
                System.out.println("Connected to database successfully");
            }
        }
        catch(Throwable e){
            e.printStackTrace(); 
            return;
        }
        //Repository and Services set up
        MemberRepository mRepository = new MemberRepository(db);
        MemberService mService = new MemberService(mRepository);
    }
}