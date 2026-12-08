package com.example.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "health_metric")
public class Health_Metric {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column (name = "health_metric_id")
    private int health_metric_id;

    @Column(name = "weight")
    private Double weight;

    @Column(name = "body_fat")
    private Double body_fat;

    @Column(name = "height")
    private Double height;

    @Column(name = "heart_rate")
    private Integer heart_rate;

    @ManyToOne(optional = false)
    @JoinColumn (name = "member_id", nullable = false)
    private Member member;

    public void setHeight(double height) {
        this.height = height;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public void setBody_fat(double body_fat) {
        this.body_fat = body_fat;
    }

    public void setHeart_rate(int heart_rate) {
        this.heart_rate = heart_rate;
    }

    public void setMember(Member member) {
        this.member = member;
    }


    // Getters
    public int getHealth_metric_id() { return health_metric_id; }
    public Double getWeight() { return weight; }
    public Double getHeight() { return height; }
    public Double getBody_fat() { return body_fat; }
    public Integer getHeart_rate() { return heart_rate; }
}