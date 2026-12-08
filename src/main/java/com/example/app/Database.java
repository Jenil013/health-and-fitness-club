package com.example.app;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import org.hibernate.Transaction;

public class Database {
    private SessionFactory sessionFactory;

    // Ensure the maintenance trigger is created
    private void ensureMaintenanceTrigger() {
        try (Session session = sessionFactory.openSession()) {
            session.doWork(conn -> {
                try (var st = conn.createStatement()) {
                    st.execute("""
                        CREATE OR REPLACE FUNCTION set_equipment_ok_when_maintenance_completed()
                        RETURNS TRIGGER AS $$
                        BEGIN
                          IF NEW.repair_status = 'COMPLETED'
                             AND (OLD.repair_status IS DISTINCT FROM 'COMPLETED') THEN
                            UPDATE equipment
                            SET status = 'OK'
                            WHERE equipment_id = NEW.equipment_id;
                          END IF;
                          RETURN NEW;
                        END;
                        $$ LANGUAGE plpgsql
                        """);
                    st.execute("""
                        DROP TRIGGER IF EXISTS trg_maintenance_completed_equipment_ok
                        ON maintenance_record
                        """);
                    st.execute("""
                        CREATE TRIGGER trg_maintenance_completed_equipment_ok
                        AFTER UPDATE OF repair_status ON maintenance_record
                        FOR EACH ROW
                        EXECUTE FUNCTION set_equipment_ok_when_maintenance_completed()
                        """);
                }
            });
        }
    }
    public Database() throws ExceptionInInitializerError{
        try{
            this.sessionFactory = new Configuration().configure().buildSessionFactory();
            ensureMaintenanceTrigger();
        }
        catch (Throwable e){
            System.err.println("Database could not be setup");
            throw new ExceptionInInitializerError(e);
        }
        
    }

    public SessionFactory getSessionFactory(){
        return this.sessionFactory;
    }
    public <T> void createNew(T entity){
        Session session = sessionFactory.openSession();
        Transaction tr = session.beginTransaction();
        session.persist(entity);
        tr.commit();

    }

    public <T, U> T retrieve(Class<T> c, U id){
        Session session = sessionFactory.openSession();
        T retrieved_entity = session.get(c, id);
        return retrieved_entity;
    }

    public <T, U> T retrieve(Class<T> c, String where){
        Session session = sessionFactory.openSession();
        List<T> retrieved_list = session.createQuery("FROM "+ c.getSimpleName()+" WHERE "+where, c).getResultList();
        if(retrieved_list.size() == 0) return null;
        return retrieved_list.get(0);
    }


    public <T> List<T> retrieveAll(Class<T> c, String hqlQuery){
        Session session = sessionFactory.openSession();
        List<T> data = session.createQuery(hqlQuery, c).getResultList();
        return data;
    }

    public <T> List<T> retrieveAll(Class<T> c){
        Session session = sessionFactory.openSession();
        List<T> data = session.createQuery("FROM "+c.getSimpleName(), c).getResultList();
        return data;
    }

    public <T> void update(T entity){
        Session session = sessionFactory.openSession();
        Transaction tr = session.beginTransaction();
        session.merge(entity);
        tr.commit();
    }

    public <T> void delete(T entity){
        Session session = sessionFactory.openSession();
        Transaction tr = session.beginTransaction();
        session.remove(entity);
        tr.commit();
    }



}