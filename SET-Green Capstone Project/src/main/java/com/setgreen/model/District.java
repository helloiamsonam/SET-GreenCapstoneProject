package com.setgreen.model;

import java.io.Serializable;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

/**
 * A district groups schools together. Districts are created from the team CSV files on startup
 * or by an assignor/admin.
 */
@Data
@Entity
public class District implements Serializable {
    private static final long serialVersionUID = 26637590832680761L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String districtName;
}
