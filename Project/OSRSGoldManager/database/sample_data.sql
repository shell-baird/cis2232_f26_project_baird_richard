-- OSRS Gold Management Application
-- Author: Richard Baird
-- Purpose: Insert a demonstration customer into the database.

USE osrs_gold;

-- Insert a sample customer record.
-- IGNORE prevents duplicate username errors when rerunning the script.

INSERT IGNORE INTO customers (
    user_name,
    character_name,
    user_email,
    user_address,
    gold_purchase_amount
)
VALUES (
           'DemoBuyer',
           'DemoKnight',
           'demo@example.com',
           'Demo address',
           1000000
       );