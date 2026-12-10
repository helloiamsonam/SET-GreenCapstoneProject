package com.setgreen.model;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * A team of a school.
 * tmName is the display name, tmClass the classification and internalName the name used by the
 * referee assignment (Arbiter) export.
 */
@Data
@NoArgsConstructor
@Entity
public class Teams implements Serializable {
    private static final long serialVersionUID = -877221888835515046L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne
    private School school;

    @NotEmpty(message = "Must have a team name")
    @Column(length = 50)
    private String tmName;

    @NotEmpty(message = "Must have a team classification")
    @Column(length = 50)
    private String tmClass;

    @Column(length = 20)
    private String teamGender;

    @Column(length = 50)
    private String internalName;
}
