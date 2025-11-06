-- Add nickname and subscribe_announce fields for user profiles
ALTER TABLE users
  ADD COLUMN nickname VARCHAR(50) NULL AFTER username,
  ADD COLUMN subscribe_announce TINYINT(1) NOT NULL DEFAULT 1 AFTER email;

-- Create unique index for nickname to enforce uniqueness
CREATE UNIQUE INDEX idx_users_nickname ON users(nickname);

-- Note: Run this script in your MySQL instance before deploying code changes that insert nickname/subscribe_announce
