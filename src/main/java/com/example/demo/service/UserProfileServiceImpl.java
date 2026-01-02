package com.example.demo.service;


import com.example.demo.model.ddb.UserProfile;
import com.example.demo.util.AppCollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.example.demo.constant.JwtConstants.STATELESS_PASSWORD;

@Service
public class UserProfileServiceImpl implements UserDetailsService {

    private final UserProfileService userProfileService;

    @Autowired
    public UserProfileServiceImpl(final UserProfileService userProfileService) {
        this.userProfileService = userProfileService;
    }

    @Override
    public UserDetails loadUserByUsername(final String username) {
        final UserProfile userProfile = userProfileService.getUserProfileOrException(username);

        final List<SimpleGrantedAuthority> authorities =
                AppCollectionUtils.nullSafeImmutableSet(userProfile.getUserRoles()).stream()
                        .map(role -> new SimpleGrantedAuthority(role.name()))
                        .toList();

        return new User(userProfile.getUserId(), STATELESS_PASSWORD, authorities);
    }
}
