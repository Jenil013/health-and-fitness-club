package com.example.repository;

import java.util.List;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import com.example.entity.Trainer;
import com.example.entity.Member;
import com.example.entity.Fitness_Goal;
import com.example.entity.Health_Metric;

public class TrainerRepository {
    private final SessionFactory sessionFactory = new Configuration().configure().buildSessionFactory();

    public void close() {
        sessionFactory.close();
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
}