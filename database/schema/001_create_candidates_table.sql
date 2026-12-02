
-- ==================================================
-- Candidate Management Portal
-- Script: 001_create_candidates_table.sql
-- Purpose: Create the initial candidates table
-- Database: MySQL
-- ==================================================

CREATE TABLE candidates (
                            id BIGINT NOT NULL AUTO_INCREMENT,

                            first_name VARCHAR(100) NOT NULL,
                            last_name VARCHAR(100) NOT NULL,
                            email VARCHAR(254) NOT NULL,
                            phone VARCHAR(20),

                            skills TEXT,
                            experience_years INT NOT NULL DEFAULT 0,

                            current_company VARCHAR(150),
                            location VARCHAR(100) NOT NULL,

                            status VARCHAR(30) NOT NULL DEFAULT 'APPLIED',

                            created_at DATETIME(6) NOT NULL,
                            updated_at DATETIME(6) NOT NULL,

                            PRIMARY KEY (id),

                            CONSTRAINT uk_candidates_email
                                UNIQUE (email),

                            CONSTRAINT chk_candidates_experience
                                CHECK (experience_years >= 0),

                            CONSTRAINT chk_candidates_status
                                CHECK (status IN (
                                                  'APPLIED',
                                                  'SCREENING',
                                                  'INTERVIEW',
                                                  'HIRED',
                                                  'REJECTED'
                                    )),

                            INDEX idx_candidates_location (location),
                            INDEX idx_candidates_experience (experience_years),
                            INDEX idx_candidates_status (status)

) ENGINE=InnoDB
  DEFAULT CHARACTER SET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;
