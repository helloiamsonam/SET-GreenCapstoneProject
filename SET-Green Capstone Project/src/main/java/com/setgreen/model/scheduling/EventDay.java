package com.setgreen.model.scheduling;

import java.util.Date;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;
@Data
@Entity
public class EventDay {
	@Id
	@GeneratedValue(strategy=GenerationType.SEQUENCE)
	Long id;
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm")
	private Date dte;
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm")
	private Date endDate;
	private String reason;
}
