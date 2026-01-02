package com.example.demo.model.ddb;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "facebook_account")
public class FacebookAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserProfile userProfile;

    @Column(nullable = false)
    private String facebookUserId;  // FB user/page ID

    @Lob
    @Column(name = "user_access_token_short", columnDefinition = "TEXT")
    private String userAccessTokenShort;

    @Lob
    @Column(name = "user_access_token_long", columnDefinition = "TEXT")
    private String userAccessTokenLong;

    @Lob
    @Column(name = "page_access_tokens", columnDefinition = "LONGTEXT")
    private String pageAccessTokensJson;  // {pageId: token}

    private LocalDateTime tokenExpiresAt;


}
