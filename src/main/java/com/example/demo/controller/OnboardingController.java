package com.example.demo.controller;

import com.example.demo.controller.request.userprofile.UpdateUserProfileRequest;
import com.example.demo.exception.InvalidInputException;
import com.example.demo.exception.ServiceException;
import com.example.demo.model.ddb.UserProfile;
import com.example.demo.service.UserProfileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static com.example.demo.constant.SecurityConstants.ONBOARD_ENDPOINT_PREFIX;

@Slf4j
@RestController
@RequestMapping(ONBOARD_ENDPOINT_PREFIX)
public class OnboardingController {

    private final UserProfileService userProfileService;

    public OnboardingController(UserProfileService userProfileService) {
        this.userProfileService = userProfileService;
    }
    @GetMapping("/user")
    public String newUserOnboarding() {
        return "add some necessary information about the user";
    }

    @GetMapping("/admin")
    public String newAdminOnboarding() {
        return "add some necessary information about the admin";
    }

    @PostMapping("/update")
    public ResponseEntity<UserProfile> updateOnboarding(@RequestBody UpdateUserProfileRequest updateUserProfileRequest) {
        String userId = userProfileService.getUserId();

        try {
            UserProfile updatedProfile = userProfileService.updateUserProfile(userId, updateUserProfileRequest);
            return  ResponseEntity.ok(updatedProfile);
        }
        catch (InvalidInputException e){
            throw new InvalidInputException(e.getMessage());
        }
        catch (Exception e) {
            throw new ServiceException("Failed to update candidate", e);
        }
    }
}
