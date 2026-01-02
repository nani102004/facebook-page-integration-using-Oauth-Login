package com.example.demo.service;

import com.example.demo.model.ddb.FacebookAccount;
import com.example.demo.model.ddb.UserProfile;
import com.example.demo.repository.FacebookAccountRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class FacebookAccountService {

    private final FacebookAccountRepository repository;

    public FacebookAccountService(FacebookAccountRepository repository) {
        this.repository = repository;
    }

    public FacebookAccount saveOrUpdate(FacebookAccount fbAccount) {
        return repository.save(fbAccount);
    }

    public List<FacebookAccount> findByUserProfile(UserProfile userProfile) {
        return repository.findByUserProfile(userProfile);
    }

    public List<FacebookAccount> findByUserId(String userId) {
        return repository.findByUserProfileUserId(userId);
    }
}