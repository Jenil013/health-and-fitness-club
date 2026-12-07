package com.example.repository;

import java.time.LocalDateTime;
import java.util.List;

import com.example.entity.Admin;
import com.example.entity.Room;
import com.example.entity.Session;
import com.example.entity.Trainer;

import org.hibernate.SessionFactory;

public class AdminRepository {

    private final SessionFactory sessionFactory;

    public AdminRepository(Database db) {
        this.sessionFactory = db.getSessionFactory();
    }

    public Admin findAdminById(Long adminId) {
        try (org.hibernate.Session session = sessionFactory.openSession()) {
            return session.get(Admin.class, adminId);
        }
    }

    // Schedule a group class.
    public Long createGroupSession(Long adminId, Long roomId, Long trainerId, int capacity, LocalDateTime start, LocalDateTime end) {

        try (org.hibernate.Session hibernateSession = sessionFactory.openSession()) {
            hibernateSession.beginTransaction();
            try {
                Admin admin = hibernateSession.get(Admin.class, adminId);
                Room room = hibernateSession.get(Room.class, roomId);
                Trainer trainer = hibernateSession.get(Trainer.class, trainerId);
                if (admin == null || room == null || trainer == null) {
                    throw new IllegalArgumentException("Admin, room, or trainer not found.");
                }

                Session clubSession = new Session();
                clubSession.setSession_type("GROUP");
                clubSession.setCapacity(capacity);
                clubSession.setRoom(room);
                clubSession.setTrainer(trainer);
                clubSession.setAdmin(admin);
                clubSession.setStart_at(start);
                clubSession.setEnd_at(end);
                hibernateSession.persist(clubSession);
                hibernateSession.getTransaction().commit();
                return clubSession.getSession_id();
            } catch (RuntimeException e) {
                if (hibernateSession.getTransaction().isActive()) {
                    hibernateSession.getTransaction().rollback();
                }
                throw e;
            }
        }
    }

    public Session findGroupSessionById(Long sessionId) {
        try (org.hibernate.Session session = sessionFactory.openSession()) {
            return session.createQuery("""
                    FROM Session s JOIN FETCH s.trainer JOIN FETCH s.room
                    WHERE s.session_id = :id AND s.session_type = 'GROUP'""", Session.class)
                    .setParameter("id", sessionId)
                    .uniqueResult();
        }
    }

    // Rooms free in [start,end], ignoring the session being edited.
    public List<Room> findAvailableRoomsExcluding(LocalDateTime start, LocalDateTime end, Long sessionId) {
        try (org.hibernate.Session session = sessionFactory.openSession()) {
            return session.createQuery("""
                    FROM Room r WHERE r.room_id NOT IN (
                        SELECT s.room.room_id FROM Session s
                        WHERE s.session_id <> :sessionId
                        AND s.start_at < :end AND :start < s.end_at)""", Room.class)
                    .setParameter("sessionId", sessionId)
                    .setParameter("start", start)
                    .setParameter("end", end)
                    .getResultList();
        }
    }

    // Trainers whose availability covers [start,end] and have no other overlapping session.
    public List<Trainer> findAvailableTrainersExcluding(LocalDateTime start, LocalDateTime end, Long sessionId) {
        try (org.hibernate.Session session = sessionFactory.openSession()) {
            return session.createQuery("""
                    SELECT DISTINCT a.trainer FROM Trainer_Availability a
                    WHERE a.id.start_at <= :start AND a.end_at >= :end
                    AND a.trainer.trainer_id NOT IN (
                        SELECT s.trainer.trainer_id FROM Session s
                        WHERE s.session_id <> :sessionId
                        AND s.start_at < :end AND :start < s.end_at)""", Trainer.class)
                    .setParameter("sessionId", sessionId)
                    .setParameter("start", start)
                    .setParameter("end", end)
                    .getResultList();
        }
    }

    public void updateGroupSession(Long sessionId, LocalDateTime start, LocalDateTime end,
                               int capacity, Long roomId, Long trainerId) {
    try (org.hibernate.Session hibernateSession = sessionFactory.openSession()) {
        hibernateSession.beginTransaction();
        try {
            Session clubSession = hibernateSession.get(Session.class, sessionId);
            Room room = hibernateSession.get(Room.class, roomId);
            Trainer trainer = hibernateSession.get(Trainer.class, trainerId);
            if (clubSession == null || room == null || trainer == null) {
                throw new IllegalArgumentException("Session, room, or trainer not found.");
            }
            clubSession.setStart_at(start);
            clubSession.setEnd_at(end);
            clubSession.setCapacity(capacity);
            clubSession.setRoom(room);
            clubSession.setTrainer(trainer);
            hibernateSession.getTransaction().commit();
        } catch (RuntimeException e) {
            if (hibernateSession.getTransaction().isActive()) {
                hibernateSession.getTransaction().rollback();
            }
            throw e;
        }
    }
}
}