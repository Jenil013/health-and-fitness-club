package com.example.repository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import com.example.entity.Session;
import com.example.entity.Member;
import com.example.entity.Fitness_Goal;
import com.example.entity.Health_Metric;
import com.example.entity.Trainer;
import com.example.entity.Trainer_Availability;
import com.example.entity.Trainer_AvailabilityId;

public class TrainerRepository {
    private final SessionFactory sessionFactory = new Configuration().configure().buildSessionFactory();

    public void close() {
        sessionFactory.close();
    }

    public Trainer findTrainerById(String trainerId) {
        try (org.hibernate.Session session = sessionFactory.openSession()) {
            return session.get(Trainer.class, trainerId);
        }
    }

    //Find Member by id
    public Member findMemberById(Long memberId) {
        try (org.hibernate.Session session = sessionFactory.openSession()) {
            return session.get(Member.class, memberId);
        }
    }

    //Find Fitness Goal by member id
    public Fitness_Goal findFitnessGoalByMemberId(Long memberId) {
        try (org.hibernate.Session session = sessionFactory.openSession()) {
            return session.get(Fitness_Goal.class, memberId);
        }
    }

    //Find Health Metric by member id
    public List<Health_Metric> findHealthMetricsByMemberId(Long memberId) {
        try (org.hibernate.Session session = sessionFactory.openSession()) {
            return session.createQuery(
                    "FROM Health_Metric h WHERE h.member.member_id = :id ORDER BY h.health_metric_id DESC",
                    Health_Metric.class)
                    .setParameter("id", memberId)
                    .getResultList();
        }
    }
    public List<Session> getSessionsForTrainer(Long trainerId) {
        try (org.hibernate.Session session = sessionFactory.openSession()) {
            return session.createQuery(
                    "FROM Session s " +
                    "JOIN FETCH s.trainer " +
                    "JOIN FETCH s.room " +
                    "WHERE s.trainer.trainer_id = :trainerId " +
                    "AND s.start_at > :now " +
                    "ORDER BY s.start_at",
                    Session.class)
                    .setParameter("trainerId", trainerId)
                    .setParameter("now", LocalDateTime.now())
                    .getResultList();
        }
    }

    public boolean saveTrainerAvailability(Long trainerId, String startTime, String endTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        try (org.hibernate.Session session = sessionFactory.openSession()) {
            LocalDateTime startAt = LocalDateTime.parse(startTime, formatter);
            LocalDateTime endAt = LocalDateTime.parse(endTime, formatter);

            if (!endAt.isAfter(startAt)) {
                throw new IllegalArgumentException("End time must be after start time.");
            }

            Trainer persistentTrainer = session.get(Trainer.class, trainerId);
            if (persistentTrainer == null) {
                throw new IllegalArgumentException("Trainer not found.");
            }

            Trainer_Availability availability = new Trainer_Availability();
            availability.setId(new Trainer_AvailabilityId(persistentTrainer.getTrainer_id(), startAt));
            availability.setTrainer(persistentTrainer);
            availability.setEnd_at(endAt);

            session.beginTransaction();
            try {
                session.persist(availability);
                session.getTransaction().commit();
            } catch (RuntimeException e) {
                session.getTransaction().rollback();
                throw e;
            }
            return true;
        } catch (DateTimeParseException | IllegalArgumentException e) {
            e.printStackTrace();
            return false;
        }
    }
}