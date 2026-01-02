package com.example.demo.repository;

import com.example.demo.model.ddb.FacebookAccount;
import com.example.demo.model.ddb.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FacebookAccountRepository extends JpaRepository<FacebookAccount, Long> {
    List<FacebookAccount> findByUserProfile(UserProfile userProfile);
    List<FacebookAccount> findByUserProfileUserId(String userId);
}