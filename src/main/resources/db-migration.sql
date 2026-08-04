-- Database Migration Script
-- Run this script to fix the users table schema

-- Remove old 'name' column if it exists
ALTER TABLE users DROP COLUMN IF EXISTS name;

-- Ensure required columns exist
ALTER TABLE users 
  MODIFY COLUMN username VARCHAR(255) NOT NULL UNIQUE,
  MODIFY COLUMN email VARCHAR(255) NOT NULL UNIQUE,
  MODIFY COLUMN password VARCHAR(255) NOT NULL,
  MODIFY COLUMN role VARCHAR(255) NOT NULL DEFAULT 'CUSTOMER',
  MODIFY COLUMN active BOOLEAN NOT NULL DEFAULT TRUE;

-- Add full_name column if it doesn't exist
ALTER TABLE users 
  ADD COLUMN IF NOT EXISTS full_name VARCHAR(255);

-- Add phone column if it doesn't exist  
ALTER TABLE users 
  ADD COLUMN IF NOT EXISTS phone VARCHAR(255);
