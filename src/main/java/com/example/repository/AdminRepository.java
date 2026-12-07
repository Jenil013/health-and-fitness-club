package com.example.repository;

import com.example.entity.Admin;
public class AdminRepository extends Repository{

    public AdminRepository(Database db){
        super(db);
    }


    public Admin findAdminById(String adminId) {
        try (org.hibernate.Session session = sessionFactory.openSession()) {
            return session.get(Admin.class, adminId);
        }
    }
}