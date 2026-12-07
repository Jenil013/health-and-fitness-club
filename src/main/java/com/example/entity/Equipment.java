package com.example.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "equipment")
public class Equipment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "equipment_id")
    private Long equipment_id;

    @Column(name = "equipment_name", nullable = false)
    private String equipment_name;

    @Column(name = "status", nullable = false)
    private String status;

    @ManyToOne
    @JoinColumn (name = "room_id")
    private Room associatedRoom;

    public Equipment(){}

    public Room getRoom(){
        return associatedRoom;
    }
    public void setRoom(Room r){
        associatedRoom = r;
    }
}
