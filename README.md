# Dependencies (Mac)
1. brew install openjdk@21
2. curl -L https://jdbc.postgresql.org/download/postgresql-42.7.15.jar -o postgresql.jar
3. brew install postgresql@15
4. export PATH="/opt/homebrew/opt/openjdk@21/bin:$PATH"

# Start the database
1. brew services start postgresql@15
# Create the DB locally
2. createdb -h localhost movie_tracker_dev
# Create the tables and indexing
3. psql -h localhost -d movie_tracker_dev -f tables.sql
4. psql -h localhost -d movie_tracker_dev -f insert_index.sql
# Insert our sample data
5. psql -h localhost -d movie_tracker_dev -f insert_data.sql

# Launch
6. javac -cp postgresql.jar MovieTracker.java
7. java -cp ".:postgresql.jar" MovieTracker

# Dependencies (Windows) to run Locally
1. download and place MovieTracker.java, tables.sql, postgresql.jar, insert_data.sql, and insert_index into a folder
2. open powershell and
   a. winget install -e --id Microsoft.OpenJDK.21
   b. winget install -e --id PostgreSQL.PostgreSQL.16
3. Make sure C:\Program Files\PostgreSQL\16\bin is in PATH so createdb and psql are recognized and make sure to open a new terminal after updating
4. createdb -h localhost -U postgres movie_tracker_dev (Will prompt for password that you set when you downloaded postgres or may fail if you didn't set one up; the fix is somewhat convoluted so it is recommended to look up how to fix it yourself. Involves setting "trust" in pg_hba.conf and running ALTER USER postgres WITH PASSWORD '...')
5. psql -h localhost -U postgres -d movie_tracker_dev -f tables.sql
6. psql -h localhost -U postgres -d movie_tracker_dev -f insert_data.sql
7. psql -h localhost -U postgres -d movie_tracker_dev -f insert_index.sql
8. $env:MOVIE_TRACKER_DB_URL = "jdbc:postgresql://localhost:5432/movie_tracker_dev" (assuming default host, port and database name, replace as necessary if not)
9. $env:MOVIE_TRACKER_DB_USER = "postgres"
10. $env:MOVIE_TRACKER_DB_PASSWORD = "your_postgres_password" (REPLACE your_postgres_password with your actual password)
11. javac -cp ".;postgresql.jar" MovieTracker.java
12. java -cp ".;postgresql.jar" MovieTracker
