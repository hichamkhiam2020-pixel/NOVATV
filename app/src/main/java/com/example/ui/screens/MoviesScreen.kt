package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.MovieItem
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.HiTvIcons
import com.example.ui.components.MoviePosterCard
import com.example.ui.i18n.LocalHiTvStrings
import com.example.ui.theme.HiBlack
import com.example.ui.theme.HiOutline
import com.example.ui.theme.HiRed
import com.example.ui.theme.HiSurface
import com.example.ui.theme.HiTextSecondary
import com.example.ui.theme.HiWhite

@Composable
fun MoviesScreen(
    movies: List<MovieItem>,
    isArabic: Boolean,
    onOpenMovie: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalHiTvStrings.current
    var selectedRegion by rememberSaveable { mutableStateOf("All") }
    var selectedGenre by rememberSaveable { mutableStateOf("All") }

    val regions = remember(strings) {
        listOf(
            "All" to strings.moviesRegionAll,
            "International" to strings.moviesRegionInternational,
            "Hollywood" to strings.moviesRegionHollywood,
            "French" to strings.moviesRegionFrench,
            "Arabic" to strings.moviesRegionArabic,
            "Moroccan" to strings.moviesRegionMoroccan,
        )
    }

    val genres = remember(strings) {
        listOf(
            "All" to strings.moviesGenreAll,
            "Action" to strings.moviesGenreLabel("Action"),
            "Comedy" to strings.moviesGenreLabel("Comedy"),
            "Drama" to strings.moviesGenreLabel("Drama"),
            "Horror" to strings.moviesGenreLabel("Horror"),
            "Sci-Fi" to strings.moviesGenreLabel("Sci-Fi"),
            "Animation" to strings.moviesGenreLabel("Animation"),
            "Adventure" to strings.moviesGenreLabel("Adventure"),
        )
    }

    val filteredMovies = remember(movies, selectedRegion, selectedGenre) {
        movies.filter { m ->
            val regionOk = selectedRegion == "All" || m.region.equals(selectedRegion, ignoreCase = true)
            val genreOk = selectedGenre == "All" || m.genre.equals(selectedGenre, ignoreCase = true)
            regionOk && genreOk
        }
    }

    Column(
        modifier = modifier.fillMaxSize().background(HiBlack),
    ) {
        // Header
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 4.dp, height = 24.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(HiRed),
                )
                Text(
                    text = strings.moviesHeroTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = HiWhite,
                )
            }
            Text(
                text = strings.moviesHeroSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = HiTextSecondary,
            )
        }

        // Region chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(regions, key = { "reg_${it.first}" }) { (key, label) ->
                FilterPill(
                    label = label,
                    selected = selectedRegion == key,
                    onClick = { selectedRegion = key },
                    tag = "movie_region_${key.lowercase()}",
                )
            }
        }

        // Genre chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(genres, key = { "gen_${it.first}" }) { (key, label) ->
                FilterPill(
                    label = label,
                    selected = selectedGenre == key,
                    onClick = { selectedGenre = key },
                    tag = "movie_genre_${key.lowercase()}",
                )
            }
        }

        if (filteredMovies.isEmpty()) {
            EmptyStatePanel(
                icon = HiTvIcons.Movies,
                title = strings.emptyChannelsTitle,
                body = strings.emptyChannelsBody,
                actionLabel = strings.clearSearch,
                onAction = {
                    selectedRegion = "All"
                    selectedGenre = "All"
                },
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 148.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(filteredMovies, key = { it.id }) { movie ->
                    MoviePosterCard(
                        movie = movie,
                        isArabic = isArabic,
                        onClick = { onOpenMovie(movie.id) },
                        cardWidth = 170.dp,
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) HiRed else HiSurface,
        border = BorderStroke(1.dp, if (selected) HiRed else HiOutline),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = HiWhite,
                maxLines = 1,
            )
        }
    }
}
