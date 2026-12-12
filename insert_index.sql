CREATE INDEX idx_movie_genre
ON Movie_Genre(genre_id);

CREATE INDEX idx_movie_title
ON Movie(title, movie_id);