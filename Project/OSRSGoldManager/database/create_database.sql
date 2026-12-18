-- OSRS Gold Management Application
-- Author: RB
-- Purpose: Create the application database and customers table.


-- Create the database if it does not already exist.
CREATE DATABASE IF NOT EXISTS osrs_gold;

-- Select the application database.
USE osrs_gold;

-- Create the customers table to store customer purchase information.
CREATE TABLE IF NOT EXISTS customers (
                                         id                   BIGINT       NOT NULL AUTO_INCREMENT,
                                         user_name            VARCHAR(80)  NOT NULL UNIQUE,
                                         character_name       VARCHAR(80)  NOT NULL,
                                         user_email           VARCHAR(254) NOT NULL,
                                         user_address         VARCHAR(255) NOT NULL,
                                         gold_purchase_amount BIGINT       NOT NULL,

    -- Define the unique customer identifier.
                                         PRIMARY KEY (id),

    -- Enforce a minimum purchase amount of 1,000 gold.
                                         CHECK (gold_purchase_amount >= 1000)
);


-- Display available databases to verify database creation.
SHOW DATABASES;

-- Display tables to verify customer table creation.
SHOW TABLES;