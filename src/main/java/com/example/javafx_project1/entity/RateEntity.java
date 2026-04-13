package com.example.javafx_project1.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDate;

@Entity
@Table(name = "rates")
public class RateEntity implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "rate_value", nullable = false)
    private int rateValue; // 0-6

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id", nullable = false)
    private ClassEmployeeEntity group;

    @Column(name = "rate_date", nullable = false)
    private LocalDate rateDate;

    @Column(name = "comment", columnDefinition = "TEXT")
    private String comment;

    // Konstruktory
    public RateEntity() {}

    public RateEntity(int rateValue, ClassEmployeeEntity group, LocalDate rateDate, String comment) {
        this.rateValue = rateValue;
        this.group = group;
        this.rateDate = rateDate;
        this.comment = comment;
    }

    // Gettery i settery
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getRateValue() {
        return rateValue;
    }

    public void setRateValue(int rateValue) {
        if (rateValue < 0 || rateValue > 6) {
            throw new IllegalArgumentException("Rate value must be between 0 and 6");
        }
        this.rateValue = rateValue;
    }

    public ClassEmployeeEntity getGroup() {
        return group;
    }

    public void setGroup(ClassEmployeeEntity group) {
        this.group = group;
    }

    public LocalDate getRateDate() {
        return rateDate;
    }

    public void setRateDate(LocalDate rateDate) {
        this.rateDate = rateDate;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}