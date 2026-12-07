INSERT INTO Users (user_id, username, email, join_date) VALUES
  (1, 'diego', 'diego@example.com', '2026-01-15'),
  (2, 'dragon', 'dragon@example.com', '2026-02-08'),
  (3, 'alma', 'alma@example.com', '2026-02-12');

INSERT INTO Movie (movie_id, title, release_year, length_minutes, synopsis) VALUES
  (1, 'Godzilla Minus Zero', 2026, 135, 'A family in postwar Japan faces a renewed kaiju threat.'),
  (2, 'Clayface', 2026, 108, 'An actor undergoes a terrifying transformation in Gotham.'),
  (3, 'Moonlight', 2016, 111, 'A young man searches for identity and connection across three chapters of his life.'),
  (4, 'Annihilation', 2018, 115, 'A biologist joins an expedition into a mysterious changing landscape.'),
  (5, 'Rango', 2011, 107, 'A pet chameleon becomes the unlikely sheriff of a desert town.');

INSERT INTO Genre (genre_id, genre_name) VALUES
  (1, 'Science Fiction'),
  (2, 'Horror'),
  (3, 'Drama'),
  (4, 'Thriller'),
  (5, 'Animation'),
  (6, 'Comedy');

INSERT INTO Actor (actor_id, actor_name) VALUES
  (1, 'Ryunosuke Kamiki'),
  (2, 'Tom Rhys Harries'),
  (3, 'Mahershala Ali'),
  (4, 'Natalie Portman'),
  (5, 'Johnny Depp'),
  (6, 'Isla Fisher');

INSERT INTO Director (director_id, director_name) VALUES
  (1, 'Takashi Yamazaki'),
  (2, 'James Watkins'),
  (3, 'Barry Jenkins'),
  (4, 'Alex Garland'),
  (5, 'Gore Verbinski');

INSERT INTO Watchlist (watchlist_id, user_id, list_name, description) VALUES
  (1, 1, 'Watch Later', 'Movies I want to watch.'),
  (2, 2, 'Horror Picks', 'Horror movies for movie night.'),
  (3, 3, 'Favorites', 'Movies worth revisiting.');

INSERT INTO Movie_Genre (movie_id, genre_id) VALUES
  (1, 1),
  (1, 3),
  (2, 2),
  (2, 4),
  (3, 3),
  (4, 1),
  (4, 4),
  (5, 5),
  (5, 6);

INSERT INTO Movie_Actor (movie_id, actor_id) VALUES
  (1, 1),
  (2, 2),
  (3, 3),
  (4, 4),
  (5, 5),
  (5, 6);

INSERT INTO Movie_Director (movie_id, director_id) VALUES
  (1, 1),
  (2, 2),
  (3, 3),
  (4, 4),
  (5, 5);

INSERT INTO Review (review_id, user_id, movie_id, rating, review_text, review_date) VALUES
  (1, 1, 1, 5, 'Beautiful end to the saga and a great sequel', '2026-11-03'),
  (2, 1, 2, 3, 'The first half was very weirdly paced and some of the acting really threw me off', '2026-10-27'),
  (3, 1, 3, 4, 'Looked beautiful and was beautiful', '2026-10-01'),
  (4, 2, 1, 4, 'Great monster sequences and a moving story.', '2026-11-08'),
  (5, 3, 3, 5, 'A powerful and carefully told story.', '2026-10-21');

INSERT INTO Watchlist_Movie (watchlist_id, movie_id) VALUES
  (1, 4),
  (1, 5),
  (2, 2),
  (3, 3);

INSERT INTO User_Watched_Movie (user_id, movie_id, watched_date) VALUES
  (1, 1, '2026-11-03'),
  (1, 2, '2026-10-27'),
  (1, 3, '2026-10-01'),
  (2, 1, '2026-11-08'),
  (3, 3, '2026-10-21');

SELECT setval(pg_get_serial_sequence('users', 'user_id'), (SELECT MAX(user_id) FROM Users), true);
SELECT setval(pg_get_serial_sequence('movie', 'movie_id'), (SELECT MAX(movie_id) FROM Movie), true);
SELECT setval(pg_get_serial_sequence('genre', 'genre_id'), (SELECT MAX(genre_id) FROM Genre), true);
SELECT setval(pg_get_serial_sequence('watchlist', 'watchlist_id'), (SELECT MAX(watchlist_id) FROM Watchlist), true);
SELECT setval(pg_get_serial_sequence('review', 'review_id'), (SELECT MAX(review_id) FROM Review), true);

