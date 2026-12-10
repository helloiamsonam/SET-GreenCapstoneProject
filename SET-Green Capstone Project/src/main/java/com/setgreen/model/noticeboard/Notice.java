package com.setgreen.model.noticeboard;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
@Entity
public class Notice {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String title;
	@Column(length=65535)
	private String description;
	@JsonFormat(pattern = "yyyy-MM-dd")
	private Date create_At;
	@JsonFormat(pattern = "yyyy-MM-dd")
	private Date update_At;
	private String author;
	private String imageurl;

	public Notice() {}; //required for pre-persist/update
	
	@PrePersist
	protected void onCreate(){
		this.create_At = new Date();
	}


	@PreUpdate
	protected void onUpdate(){
		this.update_At = new Date();
	}
}
