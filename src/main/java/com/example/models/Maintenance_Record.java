package com.example.models;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table (name = "maintenance_record")
public class Maintenance_Record {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "maintenance_id")
    public Long maintenance_id;

    @Column(name = "repair_status", nullable = false)
    public String repair_status;

    @ManyToOne(optional = false)
    @JoinColumn(name = "admin_id", nullable = false)
    private Admin admin;

    @ManyToOne(optional = false)
    @JoinColumn(name = "equipment_id", nullable = false)
    private Equipment equipment;

    @OneToMany(mappedBy = "maintenance_record", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<Maintenance_Task> maintenance_tasks;
    public Maintenance_Record(){}

    public Maintenance_Record(Admin admin, Equipment equipment){
        this.admin = admin;
        this.equipment = equipment;
        this.repair_status = "UNASSIGNED";
        maintenance_tasks = new ArrayList<>();
    }

    public void addTask(Maintenance_Task mt){
        if (maintenance_tasks == null) {
            maintenance_tasks = new ArrayList<>();
        }
        int taskNumber = maintenance_tasks.size() + 1;
        mt.setMaintenanceRecord(this, taskNumber);
        maintenance_tasks.add(mt);
    }

}