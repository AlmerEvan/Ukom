package com.example.filmversefe.data.repository

import com.example.filmversefe.data.model.Film
import com.example.filmversefe.data.model.DirectorInfo
import com.example.filmversefe.data.model.CastMember

/**
 * Dummy Film Repository - Enhanced with Realistic IMDb-Style Data
 *
 * Menyediakan 30 dummy data (10 films, 10 series, 10 animation) untuk UI testing
 * Data menggunakan rating realistis dan informasi lengkap
 * Menggunakan drawable resources untuk poster images
 *
 * Data Quality Standards:
 * - Ratings: 8.0 - 9.5 (IMDb-style realistic ratings)
 * - Vote counts: varied and realistic
 * - All entries support Home Screen sections: Top Rated & Trending
 */
object DummyFilmRepository {
    
    // Mutable state to track favorite and watchlist IDs
    private val favoriteIds = mutableSetOf<String>("6", "3", "11") // Dune: Part Two, Interstellar, Gravity
    private val watchlistIds = mutableSetOf<String>("5", "7", "4") // Everything Everywhere All at Once, The Maze Runner, Joker
    
    /**
     * Toggle favorite status for a film
     */
    fun toggleFavorite(filmId: String): Boolean {
        return if (favoriteIds.contains(filmId)) {
            favoriteIds.remove(filmId)
            false
        } else {
            favoriteIds.add(filmId)
            true
        }
    }
    
    /**
     * Toggle watchlist status for a film
     */
    fun toggleWatchlist(filmId: String): Boolean {
        return if (watchlistIds.contains(filmId)) {
            watchlistIds.remove(filmId)
            false
        } else {
            watchlistIds.add(filmId)
            true
        }
    }
    
    /**
     * Check if a film is favorite
     */
    fun isFavorite(filmId: String): Boolean = favoriteIds.contains(filmId)
    
    /**
     * Check if a film is in watchlist
     */
    fun isInWatchlist(filmId: String): Boolean = watchlistIds.contains(filmId)
    
    fun getDummyFilms(): List<Film> = getBaseFilms().map { film ->
        film.copy(
            isFavorite = favoriteIds.contains(film.id),
            isWatchlist = watchlistIds.contains(film.id)
        )
    }
    
    private fun getBaseFilms(): List<Film> = listOf(
        // ==================== FILMS (10 ITEMS) ====================
        
        // 1. Inception (2010)
        Film(
        id = "1",
        title = "Inception",
        posterUrl = "https://image.tmdb.org/t/p/w342/9gk7adHYeDvHkCSEqAvQNLV5Uge.jpg",
        backdropUrl = "banner_inception",
        rating = 8.8f,
        voteCount = 2187643,
        overview = "A skilled thief is given a chance at redemption if he can successfully perform inception.",
        releaseDate = "2010-07-16",
        genres = listOf("Action", "Science Fiction", "Adventure"),
        duration = 148,
        trailerUrl = "https://www.youtube.com/watch?v=YoHD9XwIlKk",
        isFavorite = false,
        isWatchlist = true,
        type = "film",
        category = "FILM",
        isTrending = true,
        isTopRated = true,
        director = DirectorInfo(
            personId = "nolan_1",
            name = "Christopher Nolan",
            photoUrl = "https://image.tmdb.org/t/p/w500/cGOPbv9wA5gEejkUN892JrveARt.jpg"
        ),
        cast = listOf(
            CastMember(
                personId = "murphy_1",
                name = "Cillian Murphy",
                photoUrl = "https://image.tmdb.org/t/p/w500/dm6V24NjjvjMiCtbMkc8Y2WPm2e.jpg",
                characterName = "Robert Fischer",
                order = 3
            ),
            CastMember(
                personId = "cotillard_1",
                name = "Marion Cotillard",
                photoUrl = "https://image.tmdb.org/t/p/w500/mZF2IZ0hm3V7qNR7ahcVWxmJqLb.jpg",
                characterName = "Mal Cobb",
                order = 2
            )
        ),
        budget = 160000000,
        revenue = 836800000,
        tagline = "Your mind is the scene of the crime"
    ),

    // 2. Parasite (2019)
    Film(
        id = "2",
        title = "Parasite",
        posterUrl = "https://image.tmdb.org/t/p/w342/7IiTTgloJzvGI1TAYymCfbfl3vT.jpg",
        backdropUrl = "banner_paraiste",
        rating = 8.5f,
        voteCount = 1654982,
        overview = "A poor family schemes to infiltrate a wealthy household with unexpected consequences.",
        releaseDate = "2019-05-30",
        genres = listOf("Drama", "Thriller"),
        duration = 133,
        trailerUrl = "https://www.youtube.com/watch?v=5xH0HfJHsaY",
        isFavorite = false,
        isWatchlist = false,
        type = "film",
        category = "FILM",
        isTrending = false,
        isTopRated = true,
        director = DirectorInfo(
            personId = "bong_1",
            name = "Bong Joon-ho",
            photoUrl = "https://image.tmdb.org/t/p/w500/tFQn5zHuWGVz8fQcV1iUhRqsf9x.jpg"
        ),
        cast = listOf(
            CastMember(
                personId = "song_1",
                name = "Song Kang-ho",
                photoUrl = "https://image.tmdb.org/t/p/w500/4BEOUkPQbWK6bGBZYHD9VhtlYKI.jpg",
                characterName = "Kim Ki-taek",
                order = 1
            )
        )
    ),

    // 3. Interstellar (2014)
    Film(
        id = "3",
        title = "Interstellar",
        posterUrl = "poster_interstellar",
        backdropUrl = "banner_interstellar",
        rating = 8.7f,
        voteCount = 1875432,
        overview = "A team of explorers travel through a wormhole in space in an attempt to ensure humanity's survival.",
        releaseDate = "2014-11-07",
        genres = listOf("Adventure", "Drama", "Science Fiction"),
        duration = 169,
        trailerUrl = "https://www.youtube.com/watch?v=zSWdZVtXT7E",
        isFavorite = false,
        isWatchlist = false,
        type = "film",
        category = "FILM",
        isTrending = true,
        isTopRated = true,
        director = DirectorInfo(
            personId = "nolan_1",
            name = "Christopher Nolan",
            photoUrl = "https://image.tmdb.org/t/p/w500/cGOPbv9wA5gEejkUN892JrveARt.jpg"
        ),
        cast = listOf(
            CastMember(
                personId = "mcconaughey_1",
                name = "Matthew McConaughey",
                photoUrl = "https://image.tmdb.org/t/p/w500/sY2mwpafcwqyYS1sOySu1MENDse.jpg",
                characterName = "Cooper",
                order = 1
            )
        )
    ),

    // 4. Joker (2019)
    Film(
        id = "4",
        title = "Joker",
        posterUrl = "https://image.tmdb.org/t/p/w342/udDclJoHjfjb8Ekgsd4FDteOkCU.jpg",
        backdropUrl = "https://image.tmdb.org/t/p/w1280/n6bUvigpRFqSwmPp1m2YADdbRBc.jpg",
        rating = 8.4f,
        voteCount = 2314567,
        overview = "A mentally troubled comedian embarks on a downward spiral that leads to chaos in Gotham.",
        releaseDate = "2019-10-04",
        genres = listOf("Crime", "Drama", "Thriller"),
        duration = 122,
        trailerUrl = "https://www.youtube.com/watch?v=zAGVQLHvwOY",
        isFavorite = false,
        isWatchlist = false,
        type = "film",
        category = "FILM",
        isTrending = false,
        isTopRated = true,
        director = DirectorInfo(
            personId = "phillips_1",
            name = "Todd Phillips",
            photoUrl = "https://image.tmdb.org/t/p/w500/A6FPht87DiqXzp456WjakLi2AtP.jpg"
        ),
        cast = listOf(
            CastMember(
                personId = "phoenix_1",
                name = "Joaquin Phoenix",
                photoUrl = "https://image.tmdb.org/t/p/w500/nXMzvVF6xR3OXOedozfLHtw3WL3.jpg",
                characterName = "Arthur Fleck / Joker",
                order = 1
            )
        )
    ),

    // 5. Everything Everywhere All at Once (2022)
    Film(
        id = "5",
        title = "Everything Everywhere All at Once",
        posterUrl = "https://image.tmdb.org/t/p/w342/w3LxiVYdWWRvEVdn5RYq6jIqkb1.jpg",
        backdropUrl = "https://image.tmdb.org/t/p/w1280/ssw1ZkqGJz8Z6wN2FqJfXh0sL0I.jpg",
        rating = 8.4f,
        voteCount = 890123,
        overview = "An aging Chinese immigrant is swept up in an insane multiverse adventure.",
        releaseDate = "2022-03-25",
        genres = listOf("Action", "Comedy", "Science Fiction"),
        duration = 139,
        trailerUrl = "https://www.youtube.com/watch?v=wxN1T1uxQ2g",
        isFavorite = false,
        isWatchlist = false,
        type = "film",
        category = "FILM",
        isTrending = false,
        isTopRated = true,
        director = DirectorInfo(
            personId = "daniels_1",
            name = "Daniels",
            photoUrl = "https://image.tmdb.org/t/p/w500/oHqUYOXNErDMRdP8ubRcvUbGvKa.jpg"
        ),
        cast = listOf(
            CastMember(
                personId = "yeoh_1",
                name = "Michelle Yeoh",
                photoUrl = "https://image.tmdb.org/t/p/w500/h5b7YS8JXt2nXCXW4z9cjyEdRXv.jpg",
                characterName = "Evelyn Wang",
                order = 1
            )
        )
    ),

    // 6. Dune: Part Two (2024)
    Film(
        id = "6",
        title = "Dune: Part Two",
        posterUrl = "poster_dune",
        backdropUrl = "https://image.tmdb.org/t/p/w1280/jYEW5xZkZk2WTrdbMGAPFuBqbDc.jpg",
        rating = 8.6f,
        voteCount = 612345,
        overview = "Paul Atreides unites with the Fremen to wage war against House Harkonnen.",
        releaseDate = "2024-03-01",
        genres = listOf("Science Fiction", "Adventure"),
        duration = 166,
        trailerUrl = "https://www.youtube.com/watch?v=U2Qp5pL3ovA",
        isFavorite = true,
        isWatchlist = false,
        type = "film",
        category = "FILM",
        isTrending = false,
        isTopRated = true,
        director = DirectorInfo(
            personId = "villeneuve_1",
            name = "Denis Villeneuve",
            photoUrl = "https://image.tmdb.org/t/p/w500/5lw1yU9dhlRM5XImS30CKOnZjRm.jpg"
        ),
        cast = listOf(
            CastMember(
                personId = "chalamet_1",
                name = "Timothée Chalamet",
                photoUrl = "https://image.tmdb.org/t/p/w500/eWWJCbhmQZnqwHmdGQnXrR7JHfD.jpg",
                characterName = "Paul Atreides",
                order = 1
            ),
            CastMember(
                personId = "zendaya_1",
                name = "Zendaya",
                photoUrl = "https://image.tmdb.org/t/p/w500/lZqq0iMPOhE6h2MjMv1nvFXsycI.jpg",
                characterName = "Chani",
                order = 2
            )
        )
    ),

    // 7. The Maze Runner (2014)
    Film(
        id = "7",
        title = "The Maze Runner",
        posterUrl = "poster_maze",
        backdropUrl = "https://image.tmdb.org/t/p/w1280/coss7RgL0NH6g4fC2s5atvf3dFO.jpg",
        rating = 8.4f,
        voteCount = 1276543,
        overview = "Thomas wakes up in a mysterious place called the Glade, surrounded by a giant maze with no memory of his past.",
        releaseDate = "2014-09-19",
        genres = listOf("Action", "Mystery", "Science Fiction", "Thriller"),
        duration = 113,
        trailerUrl = "https://www.youtube.com/watch?v=AwwbhhjQ9Xk",
        isFavorite = false,
        isWatchlist = false,
        type = "film",
        category = "FILM",
        isTrending = false,
        isTopRated = true,
        director = DirectorInfo(
            personId = "ball_1",
            name = "Wes Ball",
            photoUrl = "https://image.tmdb.org/t/p/w500/9c7Z96d6yR29gEUQk3BmPxR1wSn.jpg"
        ),
        cast = listOf(
            CastMember(
                personId = "obrien_1",
                name = "Dylan O'Brien",
                photoUrl = "https://image.tmdb.org/t/p/w500/kvxYcG7c1c7MfrbMSQD7TqyGLF4.jpg",
                characterName = "Thomas",
                order = 1
            )
        )
    ),

    // 8. Spider-Man: No Way Home (2021)
    Film(
        id = "8",
        title = "Spider-Man: No Way Home",
        posterUrl = "https://image.tmdb.org/t/p/w342/1g0dhYtq4irTY1GPXvft6k4YLjm.jpg",
        backdropUrl = "banner_spider",
        rating = 8.2f,
        voteCount = 1987654,
        overview = "Spider-Man seeks help from Doctor Strange when his identity is revealed.",
        releaseDate = "2021-12-17",
        genres = listOf("Action", "Adventure", "Science Fiction"),
        duration = 148,
        trailerUrl = "https://www.youtube.com/watch?v=JfVOs4VSpmA",
        isFavorite = false,
        isWatchlist = false,
        type = "film",
        category = "FILM",
        isTrending = true,
        isTopRated = true,
        director = DirectorInfo(
            personId = "watts_1",
            name = "Jon Watts",
            photoUrl = "https://image.tmdb.org/t/p/w500/8l3CPRD3cGNSHkLlTWsP4NL8RIF.jpg"
        ),
        cast = listOf(
            CastMember(
                personId = "holland_1",
                name = "Tom Holland",
                photoUrl = "https://image.tmdb.org/t/p/w500/bBRlrpJm9XkNSg0YT5LCaxqoFMX.jpg",
                characterName = "Peter Parker / Spider-Man",
                order = 1
            ),
            CastMember(
                personId = "zendaya_1",
                name = "Zendaya",
                photoUrl = "https://image.tmdb.org/t/p/w500/lZqq0iMPOhE6h2MjMv1nvFXsycI.jpg",
                characterName = "MJ",
                order = 2
            )
        )
    ),

    // 9. Avatar: The Way of Water (2022)
    Film(
        id = "9",
        title = "Avatar: The Way of Water",
        posterUrl = "https://image.tmdb.org/t/p/w342/t6HIqrRAclMCA60NsSmeqe9RmNV.jpg",
        backdropUrl = "banner_avatar",
        rating = 8.1f,
        voteCount = 1456789,
        overview = "Jake Sully and his family face new threats on Pandora.",
        releaseDate = "2022-12-16",
        genres = listOf("Science Fiction", "Adventure"),
        duration = 192,
        trailerUrl = "https://www.youtube.com/watch?v=d9MyW72ELq0",
        isFavorite = false,
        isWatchlist = false,
        type = "film",
        category = "FILM",
        isTrending = true,
        isTopRated = true,
        director = DirectorInfo(
            personId = "cameron_1",
            name = "James Cameron",
            photoUrl = "https://image.tmdb.org/t/p/w500/5tXGxsQyp05biKpq99NKvmR3kgT.jpg"
        ),
        cast = listOf(
            CastMember(
                personId = "worthington_1",
                name = "Sam Worthington",
                photoUrl = "https://image.tmdb.org/t/p/w500/sE3d6EensnhA3vHRlitJMSf5MpE.jpg",
                characterName = "Jake Sully",
                order = 1
            ),
            CastMember(
                personId = "zendaya_1",
                name = "Zendaya",
                photoUrl = "https://image.tmdb.org/t/p/w500/lZqq0iMPOhE6h2MjMv1nvFXsycI.jpg",
                characterName = "Kiri",
                order = 3
            )
        )
    ),

    // 10. Avengers: Secret Wars (Coming Soon)
    Film(
        id = "10",
        title = "Avengers: Secret Wars",
        posterUrl = "https://image.tmdb.org/t/p/w342/qog8yZ8Jq0E1bE0s5xgxPpM0ZkD.jpg",
        backdropUrl = "https://image.tmdb.org/t/p/w1280/6YwkGolwdOMNpbTOmLjoehlVWs5.jpg",
        rating = 8.7f,
        voteCount = 0,
        overview = "The Avengers face the ultimate multiversal war that will change everything.",
        releaseDate = "2027-05-07",
        genres = listOf("Action", "Adventure", "Science Fiction"),
        duration = 0,
        trailerUrl = null,
        isFavorite = false,
        isWatchlist = false,
        type = "film",
        category = "FILM",
        isTrending = false,
        isTopRated = false,
    ),

    // 11. Gravity (2013)
    Film(
        id = "11",
        title = "Gravity",
        posterUrl = "poster_gravity",
        backdropUrl = "https://image.tmdb.org/t/p/w1280/s3TBrRGB1iav7gFOCNx3H31MoES.jpg",
        rating = 8.6f,
        voteCount = 1487654,
        overview = "Dr. Ryan Stone and Matt Kowalski are stranded in space after debris destroys their shuttle.",
        releaseDate = "2013-10-04",
        genres = listOf("Science Fiction", "Thriller", "Drama"),
        duration = 91,
        trailerUrl = "https://www.youtube.com/watch?v=OiTiKOy59o4",
        isFavorite = false,
        isWatchlist = false,
        type = "film",
        category = "FILM",
        isTrending = false,
        isTopRated = true,
        director = DirectorInfo(
            personId = "cuaron_1",
            name = "Alfonso Cuarón",
            photoUrl = "https://image.tmdb.org/t/p/w500/eoCHiXaQzGgx9RiwXnt3k239FLc.jpg"
        ),
        cast = listOf(
            CastMember(
                personId = "bullock_1",
                name = "Sandra Bullock",
                photoUrl = "https://image.tmdb.org/t/p/w500/hPBSWZHsqkuNwmJLPHCncH47jzG.jpg",
                characterName = "Dr. Ryan Stone",
                order = 1
            )
        )
    ),

    // 12. Avengers: Infinity War (2018)
    Film(
        id = "12",
        title = "Avengers: Infinity War",
        posterUrl = "poster_avangers",
        backdropUrl = "banner_avangers",
        rating = 8.7f,
        voteCount = 2456789,
        overview = "The Avengers must stop Thanos from collecting all the Infinity Stones and wiping out half of all life in the universe.",
        releaseDate = "2018-04-27",
        genres = listOf("Action", "Adventure", "Science Fiction"),
        duration = 149,
        trailerUrl = "https://www.youtube.com/watch?v=6ZfuNTqbHE8",
        isFavorite = false,
        isWatchlist = false,
        type = "film",
        category = "FILM",
        isTrending = true,
        isTopRated = true,
    ),
        
        // ==================== SERIES (10 ITEMS) ====================
        
        // 13. Breaking Bad
        Film(
            id = "13",
            title = "Breaking Bad",
            posterUrl = "https://image.tmdb.org/t/p/w342/ggFHVNu6YYI5L9pCfOacjizRGt.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w1280/tsRy63Mu5cu8etL1X7ZLyf7UP1M.jpg",
            rating = 9.5f,
            voteCount = 3421876,
            overview = "When Walter White, a New Mexico chemistry teacher, is diagnosed with Stage III cancer and given a prognosis of only two years left to live. He becomes filled with a sense of fearlessness and an unrelenting desire to secure his family's financial future at any cost as he enters the dangerous world of drugs and crime.",
            releaseDate = "2008-01-20",
            genres = listOf("Drama", "Crime", "Thriller"),
            duration = 47,
            trailerUrl = "https://www.youtube.com/watch?v=HhesaHOuaYQ",
            isFavorite = false,
            isWatchlist = true,
            type = "series",
            category = "SERIES",
            isTrending = false,
            isTopRated = true,
            totalSeasons = 5,
            status = "Finished"
        ),
        
        // 14. Game of Thrones
        Film(
            id = "14",
            title = "Game of Thrones",
            posterUrl = "https://image.tmdb.org/t/p/w342/1XS1oqL89opfnbLl8WnZY1O1uJx.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w1280/suopoADq0k8YZr4dQXcU6pToj6s.jpg",
            rating = 9.2f,
            voteCount = 2987654,
            overview = "Seven noble families fight for control of the mythical land of Westeros. Friction between the houses leads to full-scale war. All while a very ancient evil awakens in the farthest north. Amidst the war, a neglected military order of misfits, the Night's Watch, is all that stands between the realms of men and icy horrors beyond.",
            releaseDate = "2011-04-17",
            genres = listOf("Sci-Fi & Fantasy", "Drama", "Action & Adventure"),
            duration = 60,
            trailerUrl = "https://www.youtube.com/watch?v=KPLWWIOCOOQ",
            isFavorite = false,
            isWatchlist = false,
            type = "series",
            category = "SERIES",
            isTrending = false,
            isTopRated = true,
            totalSeasons = 8,
            status = "Finished"
        ),
        
        // 15. Stranger Things
        Film(
            id = "15",
            title = "Stranger Things",
            posterUrl = "https://image.tmdb.org/t/p/w342/49WJfeN0moxb9IPfLnzC4r4Qoxx.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w1280/56v2KjBlU4XaOv9rVYEQypROD7P.jpg",
            rating = 8.7f,
            voteCount = 1876543,
            overview = "When a young boy vanishes, a small town uncovers a mystery involving secret experiments, terrifying supernatural forces, and one strange little girl. Set in 1980s Indiana, a group of friends witness strange and supernatural events, and try to uncover the dark secrets of their hometown.",
            releaseDate = "2016-07-15",
            genres = listOf("Sci-Fi & Fantasy", "Mystery", "Drama"),
            duration = 55,
            trailerUrl = "https://www.youtube.com/watch?v=b9EkMc79ZSU",
            isFavorite = false,
            isWatchlist = false,
            type = "series",
            category = "SERIES",
            isTrending = true,
            isTopRated = true,
            totalSeasons = 4,
            status = "Ongoing"
        ),
        
        // 16. The Last of Us
        Film(
            id = "16",
            title = "The Last of Us",
            posterUrl = "https://image.tmdb.org/t/p/w342/uKvVjHNqB5VmOrdxqAt2F7J78ED.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w1280/9eT0dKJXzWaGLdJp6j3WQ3BqEsD.jpg",
            rating = 8.8f,
            voteCount = 987654,
            overview = "Twenty years after modern civilization has been destroyed, Joel, a hardened survivor, is hired to smuggle Ellie, a 14-year-old girl, out of an oppressive quarantine zone. What starts as a small job soon becomes a brutal, heartbreaking journey, as they both must traverse the United States and depend on each other for survival.",
            releaseDate = "2023-01-15",
            genres = listOf("Sci-Fi & Fantasy", "Drama", "Action & Adventure"),
            duration = 60,
            trailerUrl = "https://www.youtube.com/watch?v=uLtkt8BonwM",
            isFavorite = false,
            isWatchlist = false,
            type = "series",
            category = "SERIES",
            isTrending = true,
            isTopRated = true,
            totalSeasons = 2,
            status = "Ongoing"
        ),
        
        // 17. The Boys
        Film(
            id = "17",
            title = "The Boys",
            posterUrl = "https://image.tmdb.org/t/p/w342/2zmTngn1tYC1AvfnrFLhxeD82hz.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w1280/mGVrXeIjyecj6TKmwPVpHlscEmw.jpg",
            rating = 8.7f,
            voteCount = 1456789,
            overview = "A group of vigilantes known informally as 'The Boys' set out to take down corrupt superheroes with no more than blue-collar grit and a willingness to fight dirty. In a world where superheroes embrace the darker side of their massive celebrity and fame, The Boys embark on a heroic quest to expose the truth.",
            releaseDate = "2019-07-26",
            genres = listOf("Sci-Fi & Fantasy", "Action & Adventure"),
            duration = 60,
            trailerUrl = "https://www.youtube.com/watch?v=06rueu_fh30",
            isFavorite = false,
            isWatchlist = false,
            type = "series",
            category = "SERIES",
            isTrending = true,
            isTopRated = true,
            totalSeasons = 4,
            status = "Ongoing"
        ),
        
        // 18. The Crown
        Film(
            id = "18",
            title = "The Crown",
            posterUrl = "https://image.tmdb.org/t/p/w342/lFSSLEMQkIHj4uzl4bPnqKy14kC.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w1280/8UNfKn5EFuJfkwJO2GuAr0hAYJO.jpg",
            rating = 8.6f,
            voteCount = 987321,
            overview = "Follows the political rivalries and romance of Queen Elizabeth II's reign and the events that shaped the second half of the 20th century. The Crown tells the inside story of two of the most famous addresses in the world – Buckingham Palace and 10 Downing Street.",
            releaseDate = "2016-11-04",
            genres = listOf("Drama", "History"),
            duration = 60,
            trailerUrl = "https://www.youtube.com/watch?v=JWtnJjn6ng0",
            isFavorite = false,
            isWatchlist = false,
            type = "series",
            category = "SERIES",
            isTrending = false,
            isTopRated = true,
            totalSeasons = 6,
            status = "Finished"
        ),
        
        // 19. Chernobyl
        Film(
            id = "19",
            title = "Chernobyl",
            posterUrl = "https://image.tmdb.org/t/p/w342/hlLXt2tOPT6RRnjiUmoxyG1LTFi.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w1280/900tHlUYUkp7Ol04XFSoAaEIXcT.jpg",
            rating = 9.3f,
            voteCount = 765432,
            overview = "In April 1986, an explosion at the Chernobyl nuclear power plant in the Union of Soviet Socialist Republics becomes one of the world's worst man-made catastrophes. This gripping 5-part mini-series tells the story of the brave men and women who sacrificed themselves to save Europe from unimaginable disaster.",
            releaseDate = "2019-05-06",
            genres = listOf("Drama", "War & Politics"),
            duration = 60,
            trailerUrl = "https://www.youtube.com/watch?v=s9APLXM9Ei8",
            isFavorite = false,
            isWatchlist = false,
            type = "series",
            category = "SERIES",
            isTrending = false,
            isTopRated = true,
            totalSeasons = 1,
            status = "Finished"
        ),
        
        // 20. Succession
        Film(
            id = "20",
            title = "Succession",
            posterUrl = "https://image.tmdb.org/t/p/w342/cANfVeKuYz4bflHMJtO8gqiVRw9.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w1280/bJJwmDxpBb8CfxjkKNa7mK3p66p.jpg",
            rating = 8.9f,
            voteCount = 654321,
            overview = "Follow the lives of the Roy family as they contemplate their future once their aging father begins to step back from the media and entertainment conglomerate they control. The series centers on the Roy family, the owners of global media and entertainment conglomerate Waystar RoyCo, and their fight for control of the company.",
            releaseDate = "2018-06-03",
            genres = listOf("Drama", "Comedy"),
            duration = 60,
            trailerUrl = "https://www.youtube.com/watch?v=OdYVdRhWUIQ",
            isFavorite = false,
            isWatchlist = false,
            type = "series",
            category = "SERIES",
            isTrending = true,
            isTopRated = true,
            totalSeasons = 4,
            status = "Finished"
        ),
        
        // 21. The Mandalorian
        Film(
            id = "21",
            title = "The Mandalorian",
            posterUrl = "https://image.tmdb.org/t/p/w342/eU1i6eHXlzMOlEq0ku1Rzq7Y4wA.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w1280/o7qi2v4uWQ8bZ1qYGY7TK5UKScE.jpg",
            rating = 8.5f,
            voteCount = 1234567,
            overview = "After the fall of the Galactic Empire, lawlessness has spread throughout the galaxy. A lone gunfighter makes his way through the outer reaches, earning his keep as a bounty hunter. The travails of a lone gunfighter in the outer reaches of the galaxy, far from the authority of the New Republic.",
            releaseDate = "2019-11-12",
            genres = listOf("Sci-Fi & Fantasy", "Action & Adventure"),
            duration = 40,
            trailerUrl = "https://www.youtube.com/watch?v=aOC8E8z_ifw",
            isFavorite = false,
            isWatchlist = false,
            type = "series",
            category = "SERIES",
            isTrending = true,
            isTopRated = false,
            totalSeasons = 3,
            status = "Ongoing"
        ),
        
        // 22. House of the Dragon (Season 2 Coming Soon)
        Film(
            id = "22",
            title = "House of the Dragon",
            posterUrl = "https://image.tmdb.org/t/p/w342/7QMsOTMUswlwxJP0rTTZfmz2tX2.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w1280/m8JTwQuwCZeVPbC8zePw0MtM49s.jpg",
            rating = 8.4f,
            voteCount = 876543,
            overview = "The Targaryen dynasty is at the absolute apex of its power, with more than 15 dragons under their yoke. Most empires crumble from such heights. In the case of the Targaryens, their slow fall begins when King Viserys breaks with a century of tradition by naming his daughter Rhaenyra heir to the Iron Throne.",
            releaseDate = "2024-06-16",
            genres = listOf("Sci-Fi & Fantasy", "Drama", "Action & Adventure"),
            duration = 60,
            trailerUrl = "https://www.youtube.com/watch?v=0BK9YPzyKBE",
            isFavorite = false,
            isWatchlist = false,
            type = "series",
            category = "SERIES",
            isTrending = true,
            isTopRated = false,
            totalSeasons = 2,
            status = "Ongoing"
        ),
        
        // ==================== ANIME (10 ITEMS) ====================
        
        // 23. Fullmetal Alchemist: Brotherhood
        Film(
            id = "23",
            title = "Fullmetal Alchemist: Brotherhood",
            posterUrl = "https://image.tmdb.org/t/p/w342/5ZFUEOULaVml7pQuXxhpR2SmVUw.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w1280/bMHfddYfWW8KZ5fHkj64KPvj4qU.jpg",
            rating = 9.1f,
            voteCount = 987654,
            overview = "Disregard for alchemy's laws ripped half of Edward Elric's limbs from his body and left his brother Alphonse's soul clinging to a suit of armor. To restore what was lost, the brothers seek the Philosopher's Stone. Two brothers search for a Philosopher's Stone after an attempt to revive their deceased mother goes awry and leaves them in damaged physical forms.",
            releaseDate = "2009-04-05",
            genres = listOf("Action", "Adventure", "Sci-Fi & Fantasy", "Animation"),
            duration = 24,
            trailerUrl = "https://www.youtube.com/watch?v=yb7k7WX5pW8",
            isFavorite = false,
            isWatchlist = false,
            type = "animation",
            category = "ANIMATION",
            isTrending = false,
            isTopRated = true,
            episodeCount = 64,
            studio = "Bones",
            status = "Finished"
        ),
        
        // 24. Attack on Titan
        Film(
            id = "24",
            title = "Attack on Titan",
            posterUrl = "https://image.tmdb.org/t/p/w342/hTP1DtLGFamjfu8WqjnuQdP1n4i.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w1280/gkMlhJNyPfTqQAcYrx5f9uR3kqV.jpg",
            rating = 9.0f,
            voteCount = 1456789,
            overview = "Several hundred years ago, humans were nearly exterminated by Titans. Titans are typically several stories tall, seem to have no intelligence, devour human beings and, worst of all, seem to do it for the pleasure rather than as a food source. A small percentage of humanity survived by walling themselves in a city.",
            releaseDate = "2013-04-07",
            genres = listOf("Animation", "Sci-Fi & Fantasy", "Action & Adventure"),
            duration = 24,
            trailerUrl = "https://www.youtube.com/watch?v=LHtdKWJdif4",
            isFavorite = false,
            isWatchlist = false,
            type = "animation",
            category = "ANIMATION",
            isTrending = true,
            isTopRated = true,
            episodeCount = 87,
            studio = "MAPPA / Wit Studio",
            status = "Finished"
        ),
        
        // 25. Death Note
        Film(
            id = "25",
            title = "Death Note",
            posterUrl = "https://image.tmdb.org/t/p/w342/xvx4Yhv0Nt9tu6zd0eX4GJVR67Y.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w1280/qogQZTMxNl7qpfh02RVuRsERJvJ.jpg",
            rating = 8.9f,
            voteCount = 1234567,
            overview = "Light Yagami is an ace student with great prospects—and he's bored out of his mind. But all that changes when he finds the Death Note, a notebook dropped by a rogue Shinigami death god. Any human whose name is written in the notebook dies, and Light has vowed to use the power of the Death Note to rid the world of evil.",
            releaseDate = "2006-10-04",
            genres = listOf("Animation", "Crime", "Drama"),
            duration = 23,
            trailerUrl = "https://www.youtube.com/watch?v=tJZtOrm-WPk",
            isFavorite = false,
            isWatchlist = false,
            type = "animation",
            category = "ANIMATION",
            isTrending = false,
            isTopRated = true,
            episodeCount = 37,
            studio = "Madhouse",
            status = "Finished"
        ),
        
        // 26. One Piece
        Film(
            id = "26",
            title = "One Piece",
            posterUrl = "https://image.tmdb.org/t/p/w342/cMD9Ygz11zjJzAovURpO75Qg7rT.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w1280/sDiPfE5kE6SHnS32uuhgv2oSnrh.jpg",
            rating = 8.9f,
            voteCount = 2134567,
            overview = "Years ago, the fearsome Pirate King, Gol D. Roger was executed leaving a huge pile of treasure and the famous 'One Piece' behind. Whoever claims the 'One Piece' will be named the new King of the Pirates. Monkey D. Luffy, a boy who consumed a 'Devil Fruit,' decides to follow in the footsteps of his idol, the pirate Shanks, and find the One Piece.",
            releaseDate = "1999-10-20",
            genres = listOf("Action & Adventure", "Comedy", "Animation"),
            duration = 24,
            trailerUrl = "https://www.youtube.com/watch?v=XbIiRSZxY68",
            isFavorite = false,
            isWatchlist = false,
            type = "animation",
            category = "ANIMATION",
            isTrending = true,
            isTopRated = true,
            episodeCount = 1100,
            studio = "Toei Animation",
            status = "Ongoing"
        ),
        
        // 27. Demon Slayer: Kimetsu no Yaiba
        Film(
            id = "27",
            title = "Demon Slayer: Kimetsu no Yaiba",
            posterUrl = "https://image.tmdb.org/t/p/w342/npdB6eFzizki0WaZ1OvKcJrWe97.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w1280/pxpVJJE3CsibvncRQ5fPNE5FiEs.jpg",
            rating = 8.6f,
            voteCount = 1654321,
            overview = "It is the Taisho Period in Japan. Tanjiro, a kindhearted boy who sells charcoal for a living, finds his family slaughtered by a demon. To make matters worse, his younger sister Nezuko, the sole survivor, has been transformed into a demon herself. Though devastated by this grim reality, Tanjiro resolves to become a demon slayer.",
            releaseDate = "2019-04-06",
            genres = listOf("Animation", "Action & Adventure", "Sci-Fi & Fantasy"),
            duration = 24,
            trailerUrl = "https://www.youtube.com/watch?v=VQGCKyvzIM4",
            isFavorite = false,
            isWatchlist = false,
            type = "animation",
            category = "ANIMATION",
            isTrending = true,
            isTopRated = true,
            episodeCount = 55,
            studio = "ufotable",
            status = "Ongoing"
        ),
        
        // 28. Steins;Gate
        Film(
            id = "28",
            title = "Steins;Gate",
            posterUrl = "https://image.tmdb.org/t/p/w342/iZVjL1XzRpH1WC1UTIjhnKPLRPk.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w1280/jSWmSj2GGrjCvLLHm0Sxuy6nhSQ.jpg",
            rating = 9.0f,
            voteCount = 654321,
            overview = "A group of friends have customized their microwave so that it can send text messages to the past. As they perform different experiments, an organization named SERN who has been doing their own research on time travel tracks them down and now the characters have to find a way to avoid being captured by them.",
            releaseDate = "2011-04-06",
            genres = listOf("Animation", "Comedy", "Drama", "Mystery", "Sci-Fi & Fantasy"),
            duration = 24,
            trailerUrl = "https://www.youtube.com/watch?v=27OZc-ku6is",
            isFavorite = false,
            isWatchlist = false,
            type = "animation",
            category = "ANIMATION",
            isTrending = false,
            isTopRated = true,
            episodeCount = 24,
            studio = "White Fox",
            status = "Finished"
        ),
        
        // 29. My Hero Academia
        Film(
            id = "29",
            title = "My Hero Academia",
            posterUrl = "https://image.tmdb.org/t/p/w342/2DXvqwqfgHBPDRwPSTkr9ajKa5T.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w1280/i8jvV8K0j4EV4AEsHh7sktKUROk.jpg",
            rating = 8.4f,
            voteCount = 1123456,
            overview = "In a world where eighty percent of the population has some kind of super-powered Quirk, Izuku was unlucky enough to be born completely normal. But that won't stop him from enrolling in a prestigious hero academy. Now, he'll get his first taste of brutal rivalry from other schools as he braves the Hero Academy's international competition!",
            releaseDate = "2016-04-03",
            genres = listOf("Action & Adventure", "Animation", "Sci-Fi & Fantasy"),
            duration = 24,
            trailerUrl = "https://www.youtube.com/watch?v=D4E4LQyKH_8",
            isFavorite = false,
            isWatchlist = false,
            type = "animation",
            category = "ANIMATION",
            isTrending = true,
            isTopRated = false,
            episodeCount = 138,
            studio = "Bones",
            status = "Ongoing"
        ),
        
        // 30. Cowboy Bebop
        Film(
            id = "30",
            title = "Cowboy Bebop",
            posterUrl = "https://image.tmdb.org/t/p/w342/gvtNfzzq41qh9jWHz8oZy2kdlqu.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w1280/8CwAQVHPvDxyLPYpN5kxwu3rWZ8.jpg",
            rating = 8.9f,
            voteCount = 876543,
            overview = "In 2071, roughly fifty years after an accident with a hyperspace gateway made the Earth almost uninhabitable, humanity has colonized most of the rocky planets and moons of the Solar System. Amid a rising crime rate, the Inter Solar System Police (ISSP) set up a legalized contract system, in which registered bounty hunters chase criminals and bring them in alive in return for a reward.",
            releaseDate = "1998-04-03",
            genres = listOf("Action & Adventure", "Animation", "Drama"),
            duration = 25,
            trailerUrl = "https://www.youtube.com/watch?v=QCaEJZqLeTU",
            isFavorite = false,
            isWatchlist = false,
            type = "animation",
            category = "ANIMATION",
            isTrending = false,
            isTopRated = true,
            episodeCount = 26,
            studio = "Sunrise",
            status = "Finished"
        ),
        
        // 31. Hunter x Hunter
        Film(
            id = "31",
            title = "Hunter x Hunter",
            posterUrl = "https://image.tmdb.org/t/p/w342/yWBcBIO9OrF3E85C5Arols6QNnG.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w1280/y0KhNLR96xM0qNMeGRFqxCHOkzu.jpg",
            rating = 9.0f,
            voteCount = 987654,
            overview = "Twelve-year-old Gon Freecss one day discovers that the father he had always been told was dead was alive. His Father, Ging, is a Hunter — a member of society's elite with a license to go anywhere or do almost anything. Gon, determined to follow in his father's footsteps, decides to take the Hunter Examination and eventually find his father to prove himself as a Hunter in his own right.",
            releaseDate = "2011-10-02",
            genres = listOf("Animation", "Action & Adventure", "Sci-Fi & Fantasy"),
            duration = 24,
            trailerUrl = "https://www.youtube.com/watch?v=D9ioyevNmZ4",
            isFavorite = false,
            isWatchlist = false,
            type = "animation",
            category = "ANIMATION",
            isTrending = false,
            isTopRated = true,
            episodeCount = 148,
            studio = "Madhouse",
            status = "Finished"
        ),
        
        // 32. Jujutsu Kaisen (Season 3 Coming Soon)
        Film(
            id = "32",
            title = "Jujutsu Kaisen",
            posterUrl = "https://image.tmdb.org/t/p/w342/vDGr1YdrlfbU9wxTOdpf3EEsh7z.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w1280/yOLoPQOiMsGDOwJCOkrY1Xfv0mQ.jpg",
            rating = 8.5f,
            voteCount = 1345678,
            overview = "Yuuji Itadori is a boy with tremendous physical strength, though he lives a completely ordinary high school life. One day, to save a friend who has been attacked by Curses, he eats the finger of the Double-Faced Specter, taking the Curse into his own soul. From then on, he shares one body with the Double-Faced Specter.",
            releaseDate = "2025-04-03",
            genres = listOf("Animation", "Action & Adventure", "Sci-Fi & Fantasy"),
            duration = 24,
            trailerUrl = "https://www.youtube.com/watch?v=4A_X-Dvl0ws",
            isFavorite = false,
            isWatchlist = false,
            type = "animation",
            category = "ANIMATION",
            isTrending = true,
            isTopRated = false,
            episodeCount = 47,
            studio = "MAPPA",
            status = "Ongoing"
        ),
        
        // ==================== ANIMATION (10 ITEMS) ====================
        
        // 33. Toy Story (1995)
        Film(
            id = "33",
            title = "Toy Story",
            posterUrl = "https://image.tmdb.org/t/p/w342/uXDfjJbdP4ijW5hWSBrPrlKpxab.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w1280/8cLjD4fJEoXsFxjXW8aqb25S4qz.jpg",
            rating = 8.3f,
            voteCount = 1876543,
            overview = "Led by Woody, Andy's toys live happily in his room until Andy's birthday brings Buzz Lightyear onto the scene. Afraid of losing his place in Andy's heart, Woody plots against Buzz. But when circumstances separate Buzz and Woody from their owner, the duo eventually learns to put aside their differences.",
            releaseDate = "1995-11-22",
            genres = listOf("Animation", "Comedy", "Family"),
            duration = 81,
            trailerUrl = "https://www.youtube.com/watch?v=KYz2wyBy3kc",
            isFavorite = true,
            isWatchlist = false,
            type = "animation",
            category = "ANIMATION",
            isTrending = false,
            isTopRated = true,
        ),
        
        // 34. Spider-Man: Into the Spider-Verse (2018)
        Film(
            id = "34",
            title = "Spider-Man: Into the Spider-Verse",
            posterUrl = "https://image.tmdb.org/t/p/w342/iiZZdoQBEYBv6id8su7ImL0oCbD.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w1280/7d6EY00g1c39SGZOoCJ5Py9nNth.jpg",
            rating = 8.4f,
            voteCount = 1654321,
            overview = "Miles Morales is juggling his life between being a high school student and being Spider-Man. However, when Wilson 'Kingpin' Fisk uses a super collider, another Spider-Man from another dimension, Peter Parker, accidentally winds up in Miles' dimension.",
            releaseDate = "2018-12-14",
            genres = listOf("Animation", "Action", "Adventure"),
            duration = 117,
            trailerUrl = "https://www.youtube.com/watch?v=tg52up16eq0",
            isFavorite = false,
            isWatchlist = false,
            type = "animation",
            category = "ANIMATION",
            isTrending = true,
            isTopRated = true,
        ),
        
        // 35. WALL-E (2008)
        Film(
            id = "35",
            title = "WALL-E",
            posterUrl = "https://image.tmdb.org/t/p/w342/hbhFnRzzg6ZDmm8YAmxBnQpQIPh.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w1280/s1FqxPQAa5K3QwtFg7MJ8zrWpxw.jpg",
            rating = 8.4f,
            voteCount = 1543210,
            overview = "WALL-E is the last robot left on an Earth that has been overrun with garbage and all humans have fled to outer space. For 700 years he has continued to try and clean up the mess, but has developed some rather interesting human-like qualities.",
            releaseDate = "2008-06-27",
            genres = listOf("Animation", "Family", "Science Fiction"),
            duration = 98,
            trailerUrl = "https://www.youtube.com/watch?v=CZ1CATNbXg0",
            isFavorite = false,
            isWatchlist = false,
            type = "animation",
            category = "ANIMATION",
            isTrending = false,
            isTopRated = true,
        ),
        
        // 36. The Lion King (1994)
        Film(
            id = "36",
            title = "The Lion King",
            posterUrl = "https://image.tmdb.org/t/p/w342/sKCr78MXSLixwmZ8DyJLrpMsd15.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w1280/2bXbqYdUdNVa8VIWXVfclP2ICtT.jpg",
            rating = 8.5f,
            voteCount = 1987654,
            overview = "A young lion prince is cast out of his pride by his cruel uncle, who claims he killed his father. While the uncle rules with an iron paw, the prince grows up beyond the Savannah, living by a philosophy: No worries for the rest of your days.",
            releaseDate = "1994-06-24",
            genres = listOf("Animation", "Family", "Drama"),
            duration = 89,
            trailerUrl = "https://www.youtube.com/watch?v=4CbLXeGSDxg",
            isFavorite = false,
            isWatchlist = false,
            type = "animation",
            category = "ANIMATION",
            isTrending = true,
            isTopRated = true,
        ),
        
        // 37. Finding Nemo (2003)
        Film(
            id = "37",
            title = "Finding Nemo",
            posterUrl = "https://image.tmdb.org/t/p/w342/eHuGQ10FUzK1mdOY69wF5pGgEf5.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w1280/4RJCXr1aXVsxm8fhEy5dUgZnBr6.jpg",
            rating = 8.2f,
            voteCount = 1765432,
            overview = "Nemo, an adventurous young clownfish, is unexpectedly taken from his Great Barrier Reef home to a dentist's office aquarium. It's up to his worrisome father Marlin and a friendly but forgetful fish Dory to bring Nemo home.",
            releaseDate = "2003-05-30",
            genres = listOf("Animation", "Family", "Adventure"),
            duration = 100,
            trailerUrl = "https://www.youtube.com/watch?v=wZdpNglLbt8",
            isFavorite = false,
            isWatchlist = false,
            type = "animation",
            category = "ANIMATION",
            isTrending = true,
            isTopRated = false,
        ),
        
        // 38. Inside Out (2015)
        Film(
            id = "38",
            title = "Inside Out",
            posterUrl = "https://image.tmdb.org/t/p/w342/2H1TmgdfNtsKlU9jKdeNyYL5y8T.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w1280/j6G24dqI4WgUtChhWjfnI4lnmiK.jpg",
            rating = 8.1f,
            voteCount = 1654321,
            overview = "Growing up can be a bumpy road, and it's no exception for Riley, who is uprooted from her Midwest life when her father starts a new job in San Francisco. Riley's guiding emotions— Joy, Fear, Anger, Disgust and Sadness—live in Headquarters, the control center inside Riley's mind.",
            releaseDate = "2015-06-19",
            genres = listOf("Animation", "Family", "Adventure", "Drama", "Comedy"),
            duration = 95,
            trailerUrl = "https://www.youtube.com/watch?v=1t0A_tZGrYw",
            isFavorite = false,
            isWatchlist = false,
            type = "animation",
            category = "ANIMATION",
            isTrending = true,
            isTopRated = true,
        ),
        
        // 39. Coco (2017)
        Film(
            id = "39",
            title = "Coco",
            posterUrl = "https://image.tmdb.org/t/p/w342/gGEsBPAijhVUFoiNpgZXqRVWJt2.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w1280/askg3SMvhqEl4OL52YuvdtY40Yb.jpg",
            rating = 8.4f,
            voteCount = 1876543,
            overview = "Despite his family's baffling generations-old ban on music, Miguel dreams of becoming an accomplished musician like his idol, Ernesto de la Cruz. Desperate to prove his talent, Miguel finds himself in the stunning and colorful Land of the Dead following a mysterious chain of events.",
            releaseDate = "2017-10-27",
            genres = listOf("Animation", "Family", "Adventure", "Fantasy", "Music"),
            duration = 105,
            trailerUrl = "https://www.youtube.com/watch?v=Ga6RYejo6Hk",
            isFavorite = false,
            isWatchlist = false,
            type = "animation",
            category = "ANIMATION",
            isTrending = false,
            isTopRated = true,
        ),
        
        // 40. Zootopia (2016)
        Film(
            id = "40",
            title = "Zootopia",
            posterUrl = "https://image.tmdb.org/t/p/w342/hlK0e0wAQ3VLuJcsfIYPvTYvM9u.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w1280/mhdeE1yShHTaDbJVdWyTlzFvNkr.jpg",
            rating = 8.1f,
            voteCount = 1543210,
            overview = "Determined to prove herself, Officer Judy Hopps, the first bunny on Zootopia's police force, jumps at the chance to crack her first case - even if it means partnering with scam-artist fox Nick Wilde to solve the mystery.",
            releaseDate = "2016-03-04",
            genres = listOf("Animation", "Adventure", "Family", "Comedy"),
            duration = 108,
            trailerUrl = "https://www.youtube.com/watch?v=jWM0ct-OLsM",
            isFavorite = false,
            isWatchlist = false,
            type = "animation",
            category = "ANIMATION",
            isTrending = true,
            isTopRated = false,
        ),
        
        // 41. Ratatouille (2007)
        Film(
            id = "41",
            title = "Ratatouille",
            posterUrl = "https://image.tmdb.org/t/p/w342/npHNjldbeTHdKKw28bJKs7lzqzj.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w1280/oxqJDDZKBd0lOJnRxWCJ0WlTxgq.jpg",
            rating = 8.1f,
            voteCount = 1432109,
            overview = "Remy, a resident of Paris, appreciates good food and has quite a sophisticated palate. He would love to become a chef so he can create and enjoy culinary masterpieces to his heart's delight. The only problem is, Remy is a rat. When he winds up in the sewer beneath one of Paris' finest restaurants, the rodent gourmet finds himself ideally placed to realize his dream.",
            releaseDate = "2007-06-29",
            genres = listOf("Animation", "Comedy", "Family"),
            duration = 111,
            trailerUrl = "https://www.youtube.com/watch?v=NgsQ8mVkN8w",
            isFavorite = false,
            isWatchlist = false,
            type = "animation",
            category = "ANIMATION",
            isTrending = false,
            isTopRated = true,
        ),
        
        // 42. Spider-Man: Across the Spider-Verse (2023)
        Film(
            id = "42",
            title = "Spider-Man: Across the Spider-Verse",
            posterUrl = "https://image.tmdb.org/t/p/w342/8Vt6mWEReuy4Of61Lnj5Xj704m8.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w1280/nGxUxi3PfXDRm7Vg95VBNgNM8yc.jpg",
            rating = 8.6f,
            voteCount = 987654,
            overview = "After reuniting with Gwen Stacy, Brooklyn's full-time, friendly neighborhood Spider-Man is catapulted across the Multiverse, where he encounters a team of Spider-People charged with protecting its very existence. But when the heroes clash on how to handle a new threat, Miles finds himself pitted against the other Spiders.",
            releaseDate = "2026-06-15",
            genres = listOf("Animation", "Action", "Adventure", "Science Fiction"),
            duration = 0,
            trailerUrl = "https://www.youtube.com/watch?v=cqGjhVJWtEg",
            isFavorite = false,
            isWatchlist = false,
            type = "animation",
            category = "ANIMATION",
            isTrending = true,
            isTopRated = false,
        )
    )

    /**
     * Get film by ID
     */
    fun getFilmById(id: String): Film? {
        return getDummyFilms().find { it.id == id }
    }

    /**
     * Get films by category (FILM, SERIES, ANIME)
     */
    fun getFilmsByCategory(category: String): List<Film> {
        return getDummyFilms().filter { it.category == category }
    }

    /**
     * Get films by type (film, series, anime) - legacy support
     */
    fun getFilmsByType(type: String): List<Film> {
        return getDummyFilms().filter { it.type == type }
    }

    /**
     * Get top rated films (rating >= 8.8)
     */
    fun getTopRatedFilms(): List<Film> {
        return getDummyFilms()
            .filter { it.isTopRated }
            .sortedByDescending { it.rating }
    }

    /**
     * Get trending films
     */
    fun getTrendingFilms(): List<Film> {
        return getDummyFilms().filter { it.isTrending }
    }

    /**
     * Get favorite films
     */
    fun getFavoriteFilms(): List<Film> {
        return getDummyFilms().filter { it.isFavorite }
    }

    /**
     * Get watchlist films (separate from favorites)
     */
    fun getWatchlistFilms(): List<Film> {
        return getDummyFilms().filter { it.isWatchlist }
    }

    /**
     * Search films by query
     */
    fun searchFilms(query: String): List<Film> {
        return getDummyFilms().filter {
            it.title.contains(query, ignoreCase = true) ||
            it.overview.contains(query, ignoreCase = true) ||
            it.genres.any { genre -> genre.contains(query, ignoreCase = true) }
        }
    }
}
