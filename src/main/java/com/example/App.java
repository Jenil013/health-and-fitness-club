package com.example;

// import java.sql.Connection;
// import java.sql.DriverManager;
// import java.sql.SQLException;

import com.example.repository.Database;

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
    }

}
