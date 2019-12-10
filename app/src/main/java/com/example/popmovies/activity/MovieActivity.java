package com.example.popmovies.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.popmovies.R;
import com.example.popmovies.utils.DownloadImage;
import com.example.popmovies.utils.JsonGetter;

import org.json.JSONException;
import org.json.JSONObject;

public class MovieActivity extends AppCompatActivity {

    // private MovieItem movie;
    private TextView movieText;
    private ImageView posterImageView;
    private TextView movieDirector;
    private TextView moviePlot;
    private TextView imdbRating;
    private TextView tomatoesRating;
    private TextView metaRating;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // movie = getIntent().getParcelableExtra("movie");

        movieText = findViewById(R.id.movieTitle);
        posterImageView = findViewById(R.id.app_bar_image);
        movieDirector = findViewById(R.id.movieDirector);
        moviePlot = findViewById(R.id.moviePlot);
        imdbRating = findViewById(R.id.imdbRating);
        tomatoesRating = findViewById(R.id.tomatoesRating);
        metaRating = findViewById(R.id.metaRating);

        // new DownloadImage(posterImageView).execute(movie.getPosterUrl());
        // movieText.setText(movie.getTitle());
        // movieDirector.setText(movie.getDirector());


        JsonGetter jsonGetter = new JsonGetter() {
            protected void onPostExecute(@org.jetbrains.annotations.NotNull JSONObject response) {
                try {
                    new DownloadImage(posterImageView).execute(response.getString("poster"));

                    movieText.setText(response.getString("title"));

                    String underTitle = response.getString("director") + ", ";
                    underTitle += response.getString("year") + " ∙ ";
                    underTitle += response.getString("runtime") + "min";
                    movieDirector.setText(underTitle);

                    moviePlot.setText(response.getString("plot"));

                    imdbRating.setText(response.getString("imdbRating"));
                    tomatoesRating.setText(response.getString("rottenTomatoes"));
                    metaRating.setText((response.getString("metacritic")));
                } catch (JSONException e) {
                    e.printStackTrace();
                }

            }
        };
        jsonGetter.execute("https://localhost:8000/movies/tt2278388");
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                super.onBackPressed();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
