package com.example.demo.model.ddb;

import com.example.demo.model.UserRole;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Set;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "user_profile", indexes = {
        @Index(name = "idx_email", columnList = "emailId"),
        @Index(name = "idx_phone", columnList = "phoneNumber")
})
public class UserProfile {

    @Id
    @Column(nullable = false)
    private String userId;

    @Column(unique = true, nullable = false)
    private String emailId;

    private String name;

    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "role")
    private Set<UserRole> userRoles;

    private String phoneNumber;

    private int age;

    private String gender;

    private String address;

    private String city;

    private Date dob;

    private Date updatedAt;

    @JsonIgnore
    @OneToMany(mappedBy = "userProfile", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private Set<FacebookAccount> facebookAccounts;
}
