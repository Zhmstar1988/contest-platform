-- Flyway V1: Core schema
-- All 12 services initial schemas

USE contest_init;

-- Already created in schema-init.sql, this file provides Flyway entry point
-- Each service has its own db/migration/V1__init_*.sql

-- Seata undo_log placeholder (actual created above)
-- CREATE TABLE IF NOT EXISTS undo_log ( ... );
