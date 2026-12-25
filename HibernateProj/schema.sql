-- HRMS (HibernateProj) MySQL Schema
-- Matches com.hibernate.Employee mapped to EmployeeInfo

CREATE DATABASE IF NOT EXISTS hrms
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE hrms;

CREATE TABLE IF NOT EXISTS EmployeeInfo (
  eno VARCHAR(16) NOT NULL PRIMARY KEY,
  FirstName VARCHAR(80) NOT NULL,
  LastName VARCHAR(80) NOT NULL,
  Role VARCHAR(40) NOT NULL DEFAULT 'Employee',
  Department VARCHAR(80) NOT NULL DEFAULT 'Engineering',
  Status VARCHAR(30) NOT NULL DEFAULT 'Active',
  Password VARCHAR(255) NOT NULL, -- PBKDF2-HMAC-SHA256 hash (base64(salt):base64(hash))
  Age INT NOT NULL,
  Phone VARCHAR(15) NOT NULL,
  Aadhaar BIGINT NOT NULL,
  Pan VARCHAR(10) NOT NULL,
  Designation VARCHAR(100) NOT NULL,
  Email VARCHAR(150) NOT NULL,
  WorkEmail VARCHAR(150) NOT NULL,
  BloodGroup VARCHAR(10),
  DOB VARCHAR(20),
  Gender VARCHAR(20),
  salary DOUBLE NOT NULL DEFAULT 0,
  address TEXT
);

-- Note: Register users through the CLI (MainPage) or Web UI (/api/auth/register)
-- so passwords are automatically hashed with PBKDF2-HMAC-SHA256.
