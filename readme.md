###Social Media Management Tool – Flintzy Backend Assignment###

A Spring Boot 3 backend that allows users to:

Log in via Google/LinkedIn OAuth2

Connect Facebook using OAuth2 to store short life and long life access token(to get user related data for future purpose) and we will store pageid and page access token(cred operations)

Link Facebook Pages using the Facebook Graph API (I used Resttemplate but webclient prefered)

Publish posts (text & image) to linked Facebook Pages

Fetch and delete posts from Facebook Pages
All APIs are secured with JWT and data is persisted in MySQL.


1. Tech Stack
Backend: Spring Boot 3, Spring Web, Spring Security 6
Auth: OAuth2 Client (Google, LinkedIn, Facebook), JWT (jjwt)
Database: MySQL 8.x, Spring Data JPA, Hibernate
HTTP: RestTemplate for Facebook Graph APIBuild: Maven, Java 17+
Other: Lombok, Jackson


2. Working

  - OAuth2 login (Google/LinkedIn) creates or loads a UserProfile and issues a JWT as an HttpOnly cookie.
  - Facebook connect is a secondary OAuth2 flow that exchanges a short-lived FB token for a long-lived token and fetches page access tokens using /me/accounts.
  - Facebook pages & posts operations use stored page tokens and Graph API:
      /feed – text posts
      /photos – posts with images


3. How to Run the Application
- Required dependencies : Java 17, maven , mysql , facebook app permissions(with pages_manage_posts, pages_read_engagement, pages_show_list, public_profile, email permissions)
- Google & LinkedIn OAuth apps
- Clone the repository (https://github.com/nani102004/facebook-page-integration-using-Oauth-Login)
- Create database & apply schema (not required jpa will create tables)
- Configure application.properties (Set DB username/password)
- mvn clean install and mvn spring-boot:run
- Application runs at:  http://localhost:8080


4 Authentication & OAuth Flow

4.1 endpoints
GET http://localhost:8080/api/v1/auth/login/google?role=USER (use it )
GET http://localhost:8080/api/v1/auth/login/linkedin?role=USER (client secret key is expired)

- use above url in browser not in postman
- role query param is validated and stored in a HttpOnly cookie.
- Browser is redirected to /oauth2/authorization/{providerId}.
- On successful OAuth callback:UserProfile is created or fetched., Role is assigned.,JWT is generated and stored as ACCESS-TOKEN cookie.
- User is redirected to: 1)New user → /api/v1/boarding/user 2) Existing user → /api/v1/login/user

6.2 Onboarding

- endpoint : POST /api/v1/boarding/update
- add access token in cookies in postman with domain as "localhost"

request body :
{
  "phoneNumber": "+919876543210",
  "age": 25,
  "gender": "male",
  "address": "Some street",
  "city": "Bangalore",
  "dob": "2000-01-01"
}

response body :
{
    "userId": "e4ae537667",
    "emailId": "pa21eeb0b47@student.nitw.ac.in",
    "name": "21EEB0B47 PENDEM AJAY",
    "userRoles": [
        "USER"
    ],
    "phoneNumber": "+919848058064",
    "age": 28,
    "gender": "male",
    "address": "123 MG",
    "city": "Bangalore",
    "dob": "1996-05-15T00:00:00.000Z",
    "updatedAt": "2026-01-02T05:11:29.668Z"
}

6.3 Facebook Connect endpoint
- GET /api/v1/social/facebook/connect?role=USER (use it in browser)
- Requires user to be already logged in (JWT).
- Triggers Facebook OAuth2 flow (/oauth2/authorization/facebook).
- On callback:
  - Short-lived user token → exchanged for long-lived token.
  - /me/accounts?fields=id,name,access_token is called.
  - Page tokens are stored in facebook_account.page_access_tokens.

6.4 Facebook Page APIs
1 8.1 Get Linked Pages
- GET /api/v1/facebook/pages
response body :
{
  "userId": "u_abc123xyz",
  "accountsCount": 1,
  "pages": [
    {
      "pageId": "944255428767561",
      "pageName": "My Business Page",
      "accessToken": "EAA....",
      "accountId": "1"
    }
  ]
}

2 Create Text Post on Page
- POST /api/v1/facebook/pages/944255428767561/posts/feed

request body
{
  "message": "New blog published: Spring Security with Facebook Pages"
}

response body
{
  "postId": "944255428767561_122100381819191870",
  "pageId": "944255428767561",
  "message": "Post created successfully"
}

3 Create Image Post on Page
- POST /api/v1/facebook/pages/944255428767561/posts/image
request body
{
  "message": "Check out this product screenshot",
  "url": "https://picsum.photos/800/600.jpg"
}

response body
{
  "postId": "122100402309191870",
  "pageId": "944255428767561",
  "message": "Post created successfully"
}

4 Get Page Posts
- GET /api/v1/facebook/pages/944255428767561/posts
response body
{
  "pageId": "944255428767561",
  "posts": [
    {
      "id": "944255428767561_122100402489191870",
      "message": "Check out this product screenshot",
      "created_time": "2026-01-01T18:14:37+0000",
      "permalink_url": "https://www.facebook.com/122100425289191870/posts/122100402489191870"
    },
    {
      "id": "944255428767561_122100388449191870",
      "message": "Launching our new feature tommorrow! 🚀",
      "created_time": "2026-01-01T18:09:45+0000",
      "permalink_url": "https://www.facebook.com/122100425289191870/posts/122100388449191870"
    }
  ]
}

5 Delete Page Post
- /api/v1/facebook/pages/944255428767561/posts/944255428767561_122100388449191870

response body
{
  "postId": "944255428767561_122100388449191870",
  "pageId": "944255428767561",
  "message": "Post deleted successfully"
}