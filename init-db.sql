-- Create databases
CREATE DATABASE IF NOT EXISTS projectx_user CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS projectx_tweet CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Grant privileges
GRANT ALL PRIVILEGES ON projectx_user.* TO 'projectx'@'%';
GRANT ALL PRIVILEGES ON projectx_tweet.* TO 'projectx'@'%';

FLUSH PRIVILEGES;
