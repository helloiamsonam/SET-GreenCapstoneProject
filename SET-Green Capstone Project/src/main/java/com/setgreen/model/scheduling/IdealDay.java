package com.setgreen.model.scheduling;

import java.util.Date;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.setgreen.model.Teams;

import lombok.Data;

/**
 * @author Brendon
 *Days that are good for a team
 */
@Data
@Entity
public class IdealDay{
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm")
	private Date dte;
	@ManyToOne
	private Teams tm;
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	Long id;
}
