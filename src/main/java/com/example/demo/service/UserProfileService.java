package com.example.demo.service;

import com.example.demo.configuration.AppConfig;
import com.example.demo.context.UserContextProvider;
import com.example.demo.controller.request.userprofile.UpdateUserProfileRequest;
import com.example.demo.exception.InvalidInputException;
import com.example.demo.model.UserRole;
import com.example.demo.model.ddb.UserProfile;
import com.example.demo.repository.UserProfileRepository;
import lombok.extern.slf4j.Slf4j;
import org.apache.catalina.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.Provider;
import java.util.*;

@Slf4j
@Service
@Transactional
public class UserProfileService {

    private final UserProfileRepository userProfileRepository;
    private final AppConfig appConfig;

    @Autowired
    public UserProfileService(final UserProfileRepository userProfileRepository,
                              final AppConfig appConfig) {
        this.userProfileRepository = userProfileRepository;
        this.appConfig = appConfig;
    }

    public UserProfile createMinimalUserProfile(final String emailId, final OAuth2AuthenticationToken oauthToken,String provider) {
        String givenName = oauthToken.getPrincipal().getAttribute("given_name");
        String familyName = oauthToken.getPrincipal().getAttribute("family_name");
        String name = oauthToken.getPrincipal().getAttribute("name");
        Boolean emailVerified = oauthToken.getPrincipal().getAttribute("email_verified");
        Map<String, String> oauthAttributes = new HashMap<>();
        if (givenName != null) oauthAttributes.put("given_name", givenName);
        if (familyName != null) oauthAttributes.put("family_name", familyName);
        if (name != null) oauthAttributes.put("name", name);
        if (emailVerified != null) oauthAttributes.put("email_verified", emailVerified.toString());

        final UserProfile minimalUserProfile = UserProfile.builder()
                .userId(generateNewUserId())
                .emailId(emailId)
                .name(name)
                .userRoles(Set.of(UserRole.USER))
                .build();

        UserProfile savedProfile = userProfileRepository.save(minimalUserProfile);
        log.debug("Created minimal user profile for email: {}", emailId);
        return savedProfile;
    }

    public Optional<UserProfile> getUserProfile(final String userId) {
        return userProfileRepository.findById(userId);
    }

    public UserProfile getUserProfileOrException(final String userId) {
        return getUserProfile(userId)
                .orElseThrow(() -> new InvalidInputException(
                        "No user profile found for userId - " + userId, "User not found"));
    }

    public Optional<UserProfile> getUserProfileFromEmail(final String emailId) {
        return userProfileRepository.findByEmailId(emailId);
    }

    public UserProfile updateUserProfile(final String userId, final UpdateUserProfileRequest updateUserProfileRequest) {
        UserProfile existingProfile = getUserProfileOrException(userId);

        if (updateUserProfileRequest.getPhoneNumber() != null) {
            validatePhoneNumberUniqueness(updateUserProfileRequest.getPhoneNumber());
        }


        if (updateUserProfileRequest.getAge() != 0) {
            existingProfile.setAge(updateUserProfileRequest.getAge());
        }

        if (updateUserProfileRequest.getGender() != null) {
            existingProfile.setGender(updateUserProfileRequest.getGender());
        }

        if (updateUserProfileRequest.getAddress() != null) {
            existingProfile.setAddress(updateUserProfileRequest.getAddress());
        }

        if (updateUserProfileRequest.getCity() != null) {
            existingProfile.setCity(updateUserProfileRequest.getCity());
        }

        if (updateUserProfileRequest.getDob() != null) {
            existingProfile.setDob(updateUserProfileRequest.getDob());
        }

        existingProfile.setUpdatedAt(new Date());

        UserProfile updatedProfile = userProfileRepository.save(existingProfile);
        log.info("Updated user profile: {} with email: {}", userId, existingProfile.getEmailId());

        return updatedProfile;
    }

    public UserProfile updateUserProfile(final UserProfile userProfile) {
        return userProfileRepository.save(userProfile);
    }

    public void deleteUserProfile(final String userId) {
        userProfileRepository.deleteById(userId);
        log.debug("Deleted user profile: {}", userId);
    }


    public void validatePhoneNumberUniqueness(String phoneNumber) {
        userProfileRepository.findByPhoneNumber(phoneNumber)
                .ifPresent(existing -> {
                    throw new InvalidInputException(
                            "Phone number already associated with another user.",
                            "Phone number already associated with another user."
                    );
                });
    }

    public boolean userHasRole(final UserProfile userProfile, final UserRole role) {
        return Optional.ofNullable(userProfile)
                .map(UserProfile::getUserRoles)
                .map(roles -> roles.contains(role))
                .orElse(false);
    }

    public List<UserProfile> getUserProfiles(List<String> userIds) {
        return userProfileRepository.findByUserIds(userIds);
    }

    private String generateNewUserId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }

    public String getUserId(){
        return UserContextProvider.getUserIdOrException();
    }
}
