package com.example.movie.config;

import com.example.movie.entity.Movie;
import com.example.movie.repository.MovieRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.ArrayList;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedMovies(MovieRepository movieRepository) {
        return args -> {
            if (movieRepository.count() > 0) {
                return;
            }

            List<Movie> movies = new ArrayList<>();

            movies.add(createMovie("Inception", "Sci-Fi", "Christopher Nolan", "Leonardo DiCaprio, Joseph Gordon-Levitt", 2010, 4.5));
            movies.add(createMovie("Dangal", "Biography", "Nitesh Tiwari", "Aamir Khan, Fatima Sana Shaikh", 2016, 4.8));
            movies.add(createMovie("Pan's Labyrinth", "Fantasy", "Guillermo del Toro", "Ivana Baquero, Sergi López", 2006, 4.7));
            movies.add(createMovie("Parasite", "Thriller", "Bong Joon Ho", "Song Kang-ho, Lee Sun-kyun", 2019, 4.6));
            movies.add(createMovie("Amelie", "Romance", "Jean-Pierre Jeunet", "Audrey Tautou, Mathieu Kassovitz", 2001, 4.4));
            
            movies.add(createMovie("The Matrix", "Sci-Fi", "Lana Wachowski, Lilly Wachowski", "Keanu Reeves, Laurence Fishburne", 1999, 4.8));
            movies.add(createMovie("Gladiator", "Action", "Ridley Scott", "Russell Crowe, Joaquin Phoenix", 2000, 4.7));
            movies.add(createMovie("Titanic", "Romance", "James Cameron", "Leonardo DiCaprio, Kate Winslet", 1997, 4.3));
            movies.add(createMovie("Avatar", "Sci-Fi", "James Cameron", "Sam Worthington, Zoe Saldana", 2009, 4.4));
            movies.add(createMovie("The Godfather", "Crime", "Francis Ford Coppola", "Marlon Brando, Al Pacino", 1972, 4.9));
            movies.add(createMovie("Pulp Fiction", "Crime", "Quentin Tarantino", "John Travolta, Uma Thurman", 1994, 4.8));
            movies.add(createMovie("Forrest Gump", "Drama", "Robert Zemeckis", "Tom Hanks, Robin Wright", 1994, 4.8));
            movies.add(createMovie("Fight Club", "Drama", "David Fincher", "Brad Pitt, Edward Norton", 1999, 4.7));
            movies.add(createMovie("Spirited Away", "Animation", "Hayao Miyazaki", "Rumi Hiiragi, Miyu Irino", 2001, 4.8));
            movies.add(createMovie("Joker", "Drama", "Todd Phillips", "Joaquin Phoenix, Robert De Niro", 2019, 4.6));
            movies.add(createMovie("Jurassic Park", "Adventure", "Steven Spielberg", "Sam Neill, Laura Dern", 1993, 4.5));
            movies.add(createMovie("Toy Story", "Animation", "John Lasseter", "Tom Hanks, Tim Allen", 1995, 4.5));
            movies.add(createMovie("Black Panther", "Action", "Ryan Coogler", "Chadwick Boseman, Michael B. Jordan", 2018, 4.3));
            movies.add(createMovie("Spider-Man: No Way Home", "Action", "Jon Watts", "Tom Holland, Zendaya", 2021, 4.7));
            movies.add(createMovie("Dune", "Sci-Fi", "Denis Villeneuve", "Timothée Chalamet, Rebecca Ferguson", 2021, 4.6));

            movieRepository.saveAll(movies);
        };
    }

    private Movie createMovie(String title, String genre, String director, String castNames, int year, double rating) {
        Movie m = new Movie();
        m.setTitle(title);
        m.setGenre(genre);
        m.setDirector(director);
        m.setCastNames(castNames);
        m.setKeywords(genre.toLowerCase() + ", " + director.toLowerCase());
        m.setReleaseYear(year);
        m.setAvgRating(rating);
        return m;
    }
}
