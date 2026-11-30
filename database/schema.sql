-- Database for the Cricket Challenge app
-- Generated with Claude (Anthropic); the innings column was added later

CREATE DATABASE IF NOT EXISTS cricket_predict;
USE cricket_predict;

-- People who can log in (test accounts only)
CREATE TABLE users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL
);

-- The stored matches we replay
-- status: PENDING (not started), LIVE, FINISHED
CREATE TABLE matches (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  status VARCHAR(10) NOT NULL DEFAULT 'PENDING'
);

-- Every ball of every match, in order
-- status: PENDING (not shown yet), OPEN (taking predictions), CLOSED (result shown)
CREATE TABLE balls (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  match_id BIGINT NOT NULL,
  seq INT NOT NULL,
  over_ball VARCHAR(5) NOT NULL,
  batter VARCHAR(50) NOT NULL,
  bowler VARCHAR(50) NOT NULL,
  runs INT NOT NULL,
  innings INT NOT NULL DEFAULT 1,
  is_wicket BOOLEAN NOT NULL DEFAULT FALSE,
  status VARCHAR(10) NOT NULL DEFAULT 'PENDING',
  FOREIGN KEY (match_id) REFERENCES matches(id),
  UNIQUE (match_id, seq)
);

-- What each user guessed for each ball
-- points stays NULL until the ball is released and scored
CREATE TABLE predictions (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  ball_id BIGINT NOT NULL,
  choice VARCHAR(10) NOT NULL,
  points INT NULL,
  FOREIGN KEY (user_id) REFERENCES users(id),
  FOREIGN KEY (ball_id) REFERENCES balls(id),
  UNIQUE (user_id, ball_id),
  CHECK (choice IN ('DOT', 'RUNS', 'BOUNDARY', 'WICKET'))
);
