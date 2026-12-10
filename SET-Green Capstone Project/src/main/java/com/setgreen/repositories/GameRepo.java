package com.setgreen.repositories;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.setgreen.model.Game;

@Repository
public interface GameRepo extends CrudRepository<Game, Long>{
    @Modifying
    @Query("UPDATE Game g SET g.approved = :tf WHERE g.id = :id")
    void updateVerify(@Param("id") Long id, @Param("tf") boolean tf);

    @Query("SELECT g FROM Game g WHERE (g.homedistrict.districtName = :d OR g.awaydistrict.districtName = :d) AND g.rejected = FALSE")
	List<Game> findInDistrictAll(@Param("d") String d);
    
    @Query("SELECT g FROM Game g WHERE (g.hometeam = :n OR g.awayteam = :n) AND g.rejected = FALSE")
	List<Game> findByTeamAll(@Param("n") String n);
    
    @Query("SELECT g FROM Game g WHERE (g.hometeam = :n OR g.awayteam = :n) AND g.approved = TRUE AND g.rejected = FALSE")
	List<Game> findByTeamVerified(@Param("n") String n);
    
    @Query("SELECT g FROM Game g WHERE (g.homedistrict.districtName = :d OR g.awaydistrict.districtName = :d) AND g.approved = TRUE AND g.rejected = FALSE")
    List<Game> findInDistrictVerified(@Param("d") String d);

    @Query("SELECT g FROM Game g WHERE (g.homedistrict.districtName = :d OR g.awaydistrict.districtName = :d) AND g.awayAccepted = TRUE AND g.rejected = FALSE")
    List<Game> findInDistrictAccepted(@Param("d") String d);
    
    @Modifying
    @Query("UPDATE Game g SET g.awayAccepted = :tf WHERE g.id = :id AND g.awayAccepted = FALSE")
	void updateAccept(@Param("id") Long id, @Param("tf") boolean tf);

    @Modifying
    @Query("UPDATE Game g SET g.uAcceptor = :u WHERE g.id = :id")
	void updateUAcceptor(@Param("id") Long id, @Param("u") String u);

    @Modifying
    @Query("UPDATE Game g SET g.uApprover = :u WHERE g.id = :id")
	void updateUApprover(@Param("id") Long id, @Param("u") String u);

    
    @Query("SELECT g FROM Game g WHERE g.approved = TRUE AND g.rejected = FALSE")
	List<Game> findAllVerifiedAndRejectedFalse();
    
    List<Game> findAllByAwayAcceptedTrueAndRejectedFalse();

	List<Game> findByApprovedFalseAndRejectedFalse();
	
	@Query("SELECT g FROM Game g WHERE (g.hometeamId = :hId OR g.awayteamId = :aId) AND g.approved = :isAprvd AND g.rejected = :isRjctd")
	List<Game> getByGameExample(@Param("hId") Long homeId, @Param("aId") Long awayId, @Param("isAprvd") boolean apprvd, @Param("isRjctd") boolean rjctd);
	
	@Modifying
    @Query("UPDATE Game g SET g.rejected = TRUE, g.awayNotification = :tf, g.homeNotification = TRUE WHERE g.id = :id")
	void updateRejected(@Param("id") Long id, @Param("tf") boolean tf);

	
	@Modifying
    @Query("UPDATE Game g SET g.awayNotification = :tf WHERE g.id = :id")
	void updateAwayteamNotification(@Param("id") long id, @Param("tf") boolean tf);
	@Modifying
    @Query("UPDATE Game g SET g.homeNotification = :tf WHERE g.id = :id")
	void updateHometeamNotification(@Param("id") long id, @Param("tf") boolean tf);
	
	@Query("SELECT g FROM Game g WHERE (g.hometeamId = :hId AND g.homeNotification = :hn) OR (g.awayteamId = :hId AND g.awayNotification = :an)")
	List<Game> findByTeamIdAndNotifications(@Param("hId") long t_id, @Param("hn") boolean h_notif, @Param("an") boolean a_notif);
	
	List<Game> findByHometeamIdAndAwayAcceptedTrue(long id);

	List<Game> findByAwayteamIdAndAwayAcceptedTrue(long id);

	List<Game> findByHometeamIdAndAwayAcceptedFalse(long id);

	List<Game> findByAwayteamIdAndAwayAcceptedFalse(long id);

	List<Game> findByHometeamIdAndApprovedFalse(long id);

	List<Game> findByAwayteamIdAndApprovedFalse(long id);

	List<Game> findByApprovedFalse();
	
	@Query("SELECT g FROM Game g WHERE (g.hometeamId = :i OR g.awayteamId = :i)")
	List<Game> findByTeamIdAll(@Param("i") long id);
	@Query("SELECT g FROM Game g WHERE (g.hometeamId = :i OR g.awayteamId = :i) AND g.approved = :b")
	List<Game> findTeamIdAndApproved(@Param("i") long id, @Param("b") boolean b);
	@Query("SELECT g FROM Game g WHERE (g.hometeamId = :i OR g.awayteamId = :i) AND g.awayAccepted = :b")
	List<Game> findByTeamIdAndVerified(@Param("i") long id, @Param("b") boolean b);
	@Query("SELECT g FROM Game g WHERE g.hometeamId = :hId OR g.awayteamId = :hId OR g.hometeamId = :aId OR g.awayteamId = :aId")
	List<Game> getByTeamIds(@Param("hId") Long homeId, @Param("aId") Long awayId);

	List<Game> findByHometeamIdAndHasBeenEditedTrue(long id);
	
	@Query("SELECT g from Game g WHERE g.time BETWEEN :st AND :et AND g.approved = TRUE AND g.rejected = FALSE")
	List<Game> findByBetweenDateAndApprovedTrueAndAwayAcceptedTrue(@Param("st") Date s, @Param("et") Date e);
	
	@Query("SELECT g from Game g WHERE g.time > :st AND g.approved = TRUE AND g.rejected = FALSE")
	List<Game> findByAfterDateAndApprovedTrueAndAwayAcceptedTrue(@Param("st") Date s);
}