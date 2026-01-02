    package com.example.demo.controller;

import com.example.demo.context.UserContextProvider;
import com.example.demo.service.FacebookPageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

import static com.example.demo.constant.SecurityConstants.FACEBOOK_PAGES_PREFIX;


@RestController
@RequestMapping(FACEBOOK_PAGES_PREFIX)
@Slf4j
@RequiredArgsConstructor
public class FacebookPagePostController {

    private final FacebookPageService facebookPageService;
    private final UserContextProvider userContextProvider;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getUserPages() {
        String userId = userContextProvider.getUserIdOrException();
        Map<String, Object> pages = facebookPageService.getUserPages(userId);
        return ResponseEntity.ok(pages);
    }

    @PostMapping("/{pageId}/posts/feed")
    public ResponseEntity<Map<String, Object>> createPagePostFeed(
            @PathVariable String pageId,
            @RequestBody Map<String, Object> postData) {

        String userId = userContextProvider.getUserIdOrException();
        Map<String, Object> result = facebookPageService.createPagePostFeed(userId, pageId, postData);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{pageId}/posts/image")
    public ResponseEntity<Map<String, Object>> createPagePostImage(
            @PathVariable String pageId,
            @RequestBody Map<String, Object> postData) {

        String userId = userContextProvider.getUserIdOrException();
        Map<String, Object> result = facebookPageService.createPagePostImage(userId, pageId, postData);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{pageId}/posts")
    public ResponseEntity<Map<String, Object>> getPagePosts(
            @PathVariable String pageId,
            @RequestParam(defaultValue = "10") int limit) {

        String userId = userContextProvider.getUserIdOrException();
        Map<String, Object> posts = facebookPageService.getPagePosts(userId, pageId, limit);
        return ResponseEntity.ok(posts);
    }

    @DeleteMapping("/{pageId}/posts/{postId}")
    public ResponseEntity<Map<String, Object>> deletePagePost(
            @PathVariable String pageId,
            @PathVariable String postId) {

        String userId = userContextProvider.getUserIdOrException();
        Map<String, Object> result = facebookPageService.deletePagePost(userId, pageId, postId);
        return ResponseEntity.ok(result);
    }
}
