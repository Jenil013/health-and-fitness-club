package com.example.repository;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import com.example.entity.Admin;
public class AdminRepository {

    private final SessionFactory sessionFactory = new Configuration().configure().buildSessionFactory();

    public Admin findAdminById(String adminId) {
        try (org.hibernate.Session session = sessionFactory.openSession()) {
            return session.get(Admin.class, adminId);
        }
    }
}