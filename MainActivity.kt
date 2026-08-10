package com.moviehub.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

data class Title(
    val name: String,
    val year: String,
    val type: String,
    val genre: String,
    val overview: String,
    val poster: String
)

private val sampleTitles = listOf(
    Title("The Last Horizon", "2026", "Movie", "Sci-Fi",
        "A crew races across a collapsing solar system to save humanity.",
        "https://image.tmdb.org/t/p/w500/placeholder.jpg"),
    Title("Night City", "2026", "Series", "Crime",
        "A detective returns to a city where every secret has a price.",
        "https://image.tmdb.org/t/p/w500/placeholder.jpg"),
    Title("Kingdom of Ash", "2026", "Movie", "Fantasy",
        "A young ruler must unite rival kingdoms before an ancient enemy rises.",
        "https://image.tmdb.org/t/p/w500/placeholder.jpg"),
    Title("Signal 9", "2026", "Series", "Thriller",
        "A mysterious broadcast appears every midnight and predicts tomorrow.",
        "https://image.tmdb.org/t/p/w500/placeholder.jpg")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MovieHubApp() }
    }
}

@Composable
fun MovieHubApp() {
    var tab by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Title?>(null) }
    var query by remember { mutableStateOf("") }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Color(0xFF0B0B0F),
            surface = Color(0xFF15151B),
            primary = Color(0xFFE50914)
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF0B0B0F)) {
            if (selected != null) {
                DetailScreen(selected!!) { selected = null }
            } else {
                Scaffold(
                    containerColor = Color(0xFF0B0B0F),
                    bottomBar = {
                        NavigationBar(containerColor = Color(0xFF111116)) {
                            listOf(
                                Icons.Default.Home to "Home",
                                Icons.Default.Movie to "Movies",
                                Icons.Default.Tv to "Series",
                                Icons.Default.Favorite to "My List"
                            ).forEachIndexed { i, pair ->
                                NavigationBarItem(
                                    selected = tab == i,
                                    onClick = { tab = i },
                                    icon = { Icon(pair.first, contentDescription = pair.second) },
                                    label = { Text(pair.second) }
                                )
                            }
                        }
                    }
                ) { padding ->
                    LazyColumn(
                        modifier = Modifier.padding(padding),
                        contentPadding = PaddingValues(bottom = 20.dp)
                    ) {
                        item {
                            Text(
                                "MOVIEHUB",
                                modifier = Modifier.padding(20.dp, 22.dp, 20.dp, 8.dp),
                                color = Color.White,
                                fontSize = 25.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        item {
                            OutlinedTextField(
                                value = query,
                                onValueChange = { query = it },
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                placeholder = { Text("Search movies & series") },
                                leadingIcon = { Icon(Icons.Default.Search, null) },
                                singleLine = true
                            )
                        }
                        item {
                            Text(
                                when (tab) {
                                    1 -> "Latest Movies"
                                    2 -> "Latest Series"
                                    3 -> "My List"
                                    else -> "Trending Now"
                                },
                                modifier = Modifier.padding(20.dp, 24.dp, 16.dp, 10.dp),
                                color = Color.White,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        val filtered = sampleTitles.filter {
                            (query.isBlank() || it.name.contains(query, true)) &&
                            (tab == 0 || tab == 3 || (tab == 1 && it.type == "Movie") || (tab == 2 && it.type == "Series"))
                        }

                        items(filtered) { title ->
                            TitleRow(title) { selected = title }
                        }

                        if (filtered.isEmpty()) {
                            item {
                                Text(
                                    "No titles found.",
                                    modifier = Modifier.padding(20.dp),
                                    color = Color.LightGray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TitleRow(title: Title, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 7.dp)
            .background(Color(0xFF15151B)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = title.poster,
            contentDescription = title.name,
            modifier = Modifier.size(92.dp, 132.dp),
            contentScale = ContentScale.Crop
        )
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text("${title.year} • ${title.type} • ${title.genre}", color = Color.Gray)
            Spacer(Modifier.height(8.dp))
            Text(title.overview, color = Color.LightGray, maxLines = 3, fontSize = 13.sp)
        }
    }
}

@Composable
fun DetailScreen(title: Title, back: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF0B0B0F))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = back) { Icon(Icons.Default.ArrowBack, "Back", tint = Color.White) }
            Text(title.name, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        AsyncImage(
            model = title.poster,
            contentDescription = title.name,
            modifier = Modifier.fillMaxWidth().height(420.dp),
            contentScale = ContentScale.Crop
        )

        Column(modifier = Modifier.padding(20.dp)) {
            Text(title.name, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text("${title.year} • ${title.type} • ${title.genre}", color = Color.Gray)
            Spacer(Modifier.height(16.dp))
            Text(title.overview, color = Color.LightGray, fontSize = 16.sp)
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = { /* Connect to an authorized trailer/watch provider here. */ },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.PlayArrow, null)
                Spacer(Modifier.width(8.dp))
                Text("Watch Trailer")
            }
        }
    }
}
