package com.example;

import java.time.LocalDate;

// import java.sql.Connection;
// import java.sql.DriverManager;
// import java.sql.SQLException;

import com.example.repository.Database;
import com.example.repository.MemberRepository;
import com.example.service.MemberService;
import com.example.entity.*;

/**
 * Hello world!
 *
 */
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

<<<<<<< HEAD
    // void connectToDatabase() {
    //     String url = "postgresql://postgres:COMP3005-FinalProject@db.lenhbdsuegmwuxmuzrtu.supabase.co:5432/postgres";
    //     String username = "postgres";
    //     String password = "COMP3005-FinalProject";

    //     try {
    //         Class.forName("org.postgresql.Driver");

    //         Connection connection = DriverManager.getConnection(url, username, password);
    //          if (connection != null){
    //             System.out.println("Connected to the database");
    //         }
    //         else {
    //             System.out.println("Failed to connect to db");
    //         }
    //     } catch (ClassNotFoundException e) {
    //         e.printStackTrace();
    //     } catch (SQLException e) {
    //         e.printStackTrace();
    //     }
    // }
// }
=======
}
>>>>>>> origin/main
