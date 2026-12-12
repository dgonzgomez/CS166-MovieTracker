DROP TABLE IF EXISTS Users CASCADE;
DROP TABLE IF EXISTS Movie CASCADE;
DROP TABLE IF EXISTS Genre CASCADE;
DROP TABLE IF EXISTS Actor CASCADE;
DROP TABLE IF EXISTS Director CASCADE;
DROP TABLE IF EXISTS Watchlist CASCADE;
DROP TABLE IF EXISTS Review CASCADE;
DROP TABLE IF EXISTS Movie_Genre CASCADE;
DROP TABLE IF EXISTS Watchlist_Movie CASCADE;
DROP TABLE IF EXISTS User_Watched_Movie CASCADE;
DROP TABLE IF EXISTS Movie_Actor CASCADE;
DROP TABLE IF EXISTS Movie_Director CASCADE;

CREATE TABLE Users (
  user_id SERIAL PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  email VARCHAR(255) NOT NULL UNIQUE,
  join_date DATE NOT NULL DEFAULT CURRENT_DATE
);

CREATE TABLE Movie (
  movie_id SERIAL PRIMARY KEY,
  title VARCHAR(50) NOT NULL,
  release_year INT NOT NULL,
  length_minutes INT NOT NULL CHECK (length_minutes > 0),
  synopsis TEXT
);

CREATE TABLE Genre (
  genre_id SERIAL PRIMARY KEY,
  genre_name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE Actor (
  actor_id INTEGER PRIMARY KEY,
  actor_name TEXT NOT NULL CHECK (btrim(actor_name) <> '')
);

CREATE TABLE Director (
  director_id INTEGER PRIMARY KEY,
  director_name TEXT NOT NULL CHECK (btrim(director_name) <> '')
);

CREATE TABLE Watchlist (
  watchlist_id SERIAL PRIMARY KEY,
  user_id INT NOT NULL,
  list_name VARCHAR(100) NOT NULL,
  description TEXT,
  FOREIGN KEY (user_id) REFERENCES Users(user_id) ON DELETE CASCADE
);

CREATE TABLE Review (
  review_id SERIAL PRIMARY KEY,
  user_id INT NOT NULL,
  movie_id INT NOT NULL,
  rating INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
  review_text TEXT,
  review_date DATE NOT NULL DEFAULT CURRENT_DATE,
  UNIQUE (user_id, movie_id),
  FOREIGN KEY (user_id) REFERENCES Users(user_id) ON DELETE CASCADE
);

CREATE TABLE Movie_Genre (
  movie_id INT NOT NULL,
  genre_id INT NOT NULL,
  PRIMARY KEY (movie_id, genre_id),
  FOREIGN KEY (movie_id) REFERENCES Movie(movie_id) ON DELETE CASCADE,
  FOREIGN KEY (genre_id) REFERENCES Genre(genre_id) ON DELETE CASCADE
);

CREATE TABLE Watchlist_Movie (
  watchlist_id INT NOT NULL,
  movie_id INT NOT NULL,
  PRIMARY KEY (watchlist_id, movie_id),
  FOREIGN KEY (watchlist_id) REFERENCES Watchlist(watchlist_id) ON DELETE CASCADE,
  FOREIGN KEY (movie_id) REFERENCES Movie(movie_id) ON DELETE CASCADE
);

CREATE TABLE User_Watched_Movie (
  user_id INT NOT NULL,
  movie_id INT NOT NULL,
  watched_date DATE NOT NULL DEFAULT CURRENT_DATE,
  PRIMARY KEY (user_id, movie_id),
  FOREIGN KEY (user_id) REFERENCES Users(user_id) ON DELETE CASCADE,
  FOREIGN KEY (movie_id) REFERENCES Movie(movie_id) ON DELETE CASCADE
);

CREATE TABLE Movie_Actor (
  movie_id INT NOT NULL,
  actor_id INT NOT NULL,
  PRIMARY KEY (movie_id, actor_id),
  FOREIGN KEY (actor_id) REFERENCES Actor(actor_id) ON DELETE CASCADE
);

CREATE TABLE Movie_Director (
  movie_id INT NOT NULL,
  director_id INT NOT NULL,
  PRIMARY KEY (movie_id, director_id),
  FOREIGN KEY (director_id) REFERENCES Director(director_id) ON DELETE CASCADE
);

ALTER TABLE Review
  ADD CONSTRAINT review_movie_fk
  FOREIGN KEY (movie_id) REFERENCES Movie(movie_id) ON DELETE CASCADE;

ALTER TABLE Movie_Actor
  ADD CONSTRAINT movie_actor_movie_fk
  FOREIGN KEY (movie_id) REFERENCES Movie(movie_id) ON DELETE CASCADE;

ALTER TABLE Movie_Director
  ADD CONSTRAINT movie_director_movie_fk
  FOREIGN KEY (movie_id) REFERENCES Movie(movie_id) ON DELETE CASCADE;