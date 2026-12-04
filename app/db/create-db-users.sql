-- One-time setup of the two database users. Run in the Azure portal:
--   SQL database "inventorydb" > Query editor > log in as the server admin.
-- Type the passwords only into the query editor; never save them in this file.
-- Why two users? Least privilege: the app and the tests each get only what they need,
-- and the server admin password is used for nothing else.

-- ===== Part 1: run BEFORE the first app start =====
-- The app: reads/writes data, and Flyway creates tables (db_ddladmin).
CREATE USER inventory_app WITH PASSWORD = '<type-a-strong-password-here>';
ALTER ROLE db_datareader ADD MEMBER inventory_app;
ALTER ROLE db_datawriter ADD MEMBER inventory_app;
ALTER ROLE db_ddladmin   ADD MEMBER inventory_app;

-- The automated tests: read everything, but may only change products (seed + cleanup).
CREATE USER qa_tests WITH PASSWORD = '<type-another-strong-password-here>';
GRANT SELECT ON SCHEMA::dbo TO qa_tests;

-- ===== Part 2: run AFTER the app has started once (Flyway has then created dbo.products) =====
-- GRANT INSERT, DELETE ON dbo.products TO qa_tests;
