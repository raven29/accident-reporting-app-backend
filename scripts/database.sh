sudo apt install -y postgresql-client      # only once
psql "host=ls-b2b1cfaf77b60de3441933de76d20b3b982363c5.czwm2seo4yk9.eu-west-2.rds.amazonaws.com port=5432 dbname=dbmaster user=dbmasteruser sslmode=require"

CREATE USER appuser WITH PASSWORD 'use-a-long-random-password';
GRANT CONNECT ON DATABASE dbmaster TO appuser;
\c dbmaster
GRANT USAGE, CREATE ON SCHEMA public TO appuser;

# GRANT ... CREATE
# is needed if Hibernate or Flyway should create tables