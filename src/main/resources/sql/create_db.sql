CREATE DATABASE IF NOT EXISTS milouuu CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE milouuu;
CREATE TABLE IF NOT EXISTS users (
  id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(255) NOT NULL,
  email VARCHAR(255) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS emails (
  id INT PRIMARY KEY AUTO_INCREMENT,
  code CHAR(6) NOT NULL UNIQUE,
  sender_id INT NOT NULL,
  subject VARCHAR(255) NOT NULL,
  body TEXT NOT NULL,
  sent_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_emails_sender FOREIGN KEY (sender_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS email_recipients (
  email_id INT NOT NULL,
  user_id INT NOT NULL,
  is_read BOOLEAN NOT NULL DEFAULT FALSE,
  read_at DATETIME NULL,
  PRIMARY KEY (email_id, user_id),
  CONSTRAINT fk_er_email FOREIGN KEY (email_id) REFERENCES emails(id),
  CONSTRAINT fk_er_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE INDEX idx_emails_sent_at ON emails(sent_at DESC);

select * from milouuu.users;
select * from milouuu.email_recipients;
select * from milouuu.emails;