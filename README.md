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