package com.setgreen.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.setgreen.model.User;

@Repository
public interface UserRepo extends JpaRepository<User, Long> {

    User findByEmail(String email);

    boolean existsByEmail(String email);

    User findByResetTokenHash(String resetTokenHash);

    @Query("SELECT u FROM User u WHERE u.verified IS NULL OR u.verified = FALSE")
    List<User> findUnverifiedUsers();

    @Modifying
    @Query("UPDATE User u SET u.password = :newPass WHERE u.email = :who")
    void updatePassword(@Param("who") String who, @Param("newPass") String newPass);

    @Modifying
    @Query("UPDATE User u SET u.verified = :tf WHERE u.email = :who")
    void updateVerify(@Param("who") String who, @Param("tf") boolean tf);

    @Modifying
    @Query("UPDATE User u SET u.verified = :tf WHERE u.id = :who")
    void updateVerify(@Param("who") Long id, @Param("tf") boolean toSet);

    @Modifying
    @Query("UPDATE User u SET u.firstname = :fn, u.lastname = :ln WHERE u.id = :who")
    void updateName(@Param("fn") String firstname, @Param("ln") String lastname, @Param("who") Long id);
}
