# Dependencies (Mac)
1. brew install openjdk@21
2. curl -L https://jdbc.postgresql.org/download/postgresql-42.7.15.jar -o postgresql.jar

# Create the DB locally
1. createdb -h localhost movie_tracker_dev
# Create the tables
2. psql -h localhost -d movie_tracker_dev -f tables.sql
# Insert our sample data
3. psql -h localhost -d movie_tracker_dev -f insert_data.sql
# Launch
4. java -cp ".:postgresql.jar" MovieTracker

# Dependencies (Windows) to run Locally
1. download and place MovieTracker.java, tables.sql, postegresql.jar, insret_data.sql into a folder
2. open powershell and
   a. winget install -e --id Microsoft.OpenJDK.21
   b. winget install -e --id PostgreSQL.PostgreSQL.16
3. createdb -h localhost -U postgres movie_tracker_dev
4. psql -h localhost -U postgres -d movie_tracker_dev -f tables.sql
5. psql -h localhost -U postgres -d movie_tracker_dev -f insert_data.sql
6. javac -cp ".;postgresql.jar" MovieTracker.java
7. java -cp ".;postgresql.jar" MovieTracker
