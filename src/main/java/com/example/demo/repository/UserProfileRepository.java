package com.example.demo.repository;

import com.example.demo.model.ddb.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, String> {

    Optional<UserProfile> findByEmailId(String emailId);

    Optional<UserProfile> findByPhoneNumber(String phoneNumber);

    @Query("SELECT u FROM UserProfile u WHERE u.userId IN :userIds")
    List<UserProfile> findByUserIds(@Param("userIds") List<String> userIds);
}
