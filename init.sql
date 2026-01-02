CREATE TABLE user_profile (
    user_id VARCHAR(255) NOT NULL PRIMARY KEY ,
    email_id VARCHAR(255) NOT NULL UNIQUE ',
    name VARCHAR(255),
    phone_number VARCHAR(20),
    age INT ,
    gender VARCHAR(10),
    address TEXT,
    city VARCHAR(100),
    dob DATE,
    created_at DATETIME ,
    updated_at DATETIME,

    INDEX idx_email (email_id),
    INDEX idx_phone (phone_number),
    INDEX `idx_city (city)
) ;

CREATE TABLE user_roles (
    user_id VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('USER', 'ADMIN')),

    PRIMARY KEY (user_id, role),
    FOREIGN KEY (user_id) REFERENCES user_profile(user_id) ON DELETE CASCADE
) ;

CREATE TABLE facebook_account (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL,
    facebook_user_id VARCHAR(255) NOT NULL ,
    user_access_token_short TEXT,
    user_access_token_long TEXT,
    page_access_tokens LONGTEXT,
    token_expires_at DATETIME,

    FOREIGN KEY (user_id) REFERENCES user_profile(user_id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_fb_user_id (facebook_user_id),
    INDEX idx_expires_at (token_expires_at)
);