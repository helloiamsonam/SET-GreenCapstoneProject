package com.setgreen.model;

import java.io.Serializable;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * A game between a home team and an away team. A game moves through three states:
 * requested by the home team, accepted by the away team, approved by an assignor.
 */
@Data
@NoArgsConstructor
@Entity
public class Game implements Serializable {
    private static final long serialVersionUID = 4946784525722445495L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long hometeamId;
    private Long awayteamId;
    private String hometeam;
    private String awayteam;

    @ManyToOne
    private District homedistrict;

    @ManyToOne
    private District awaydistrict;

    private String location;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private Date time;

    /** Duration of the game in minutes. */
    private int duration;

    private String uRequester;
    private String uAcceptor;
    private String uApprover;
    private boolean approved;
    private boolean awayAccepted;
    private boolean rejected;
    private boolean homeNotification;
    private boolean awayNotification;
    private boolean hasBeenEdited;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date create_At;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date update_At;

    @PrePersist
    protected void onCreate() {
        this.create_At = new Date();
    }

    @PreUpdate
    protected void onUpdate() {
        this.update_At = new Date();
    }

    // Explicit accessors keep the JSON names the frontend has always used (urequester, ...).
    @JsonProperty("urequester")
    public String getURequester() {
        return uRequester;
    }

    @JsonProperty("urequester")
    public void setURequester(String uRequester) {
        this.uRequester = uRequester;
    }

    @JsonProperty("uacceptor")
    public String getUAcceptor() {
        return uAcceptor;
    }

    @JsonProperty("uacceptor")
    public void setUAcceptor(String uAcceptor) {
        this.uAcceptor = uAcceptor;
    }

    @JsonProperty("uapprover")
    public String getUApprover() {
        return uApprover;
    }

    @JsonProperty("uapprover")
    public void setUApprover(String uApprover) {
        this.uApprover = uApprover;
    }

    /** @return the duration of the game in milliseconds. */
    public long durationAsMillis() {
        return Math.abs((long) duration * 60_000L);
    }
}
