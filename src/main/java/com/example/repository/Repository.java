package com.example.repository;

import org.hibernate.SessionFactory;

public abstract class Repository {
    protected Database db;
    protected final SessionFactory sessionFactory;

    public Repository(Database db){
        this.db = db;
        sessionFactory = db.getSessionFactory();
    }

    public Database getDB(){
        return this.db;
    }
}
