package com.example.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;
@Entity 
@Table (name = "room")
public class Room {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long room_id;

    @OneToMany (mappedBy = "associatedRoom", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<Equipment> equipment = new ArrayList<>();

    //Getter and Setter for Room
    public Long getRoom_id() {
        return room_id;
    }
    public void setRoom_id(Long room_id) {
        this.room_id = room_id;
    }

    public void removeEquipment(Equipment eq){
        int i;
        for(i = 0; i < equipment.size(); i++){

            if(eq.equals(equipment.get(i))){
                break;
            }
        }
        equipment.remove(i);
    }
    public void associateEquipment(Equipment eq){
        eq.setRoom(this);
        equipment.add(eq);
    }
}
