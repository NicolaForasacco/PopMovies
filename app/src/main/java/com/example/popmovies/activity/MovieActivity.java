package com.example.popmovies.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.popmovies.R;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.utils.DownloadImage;

public class MovieActivity extends AppCompatActivity {

    private MovieItem movie;
    private TextView movieText;
    private ImageView posterImageView;
    private TextView movieDirector;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        movie = getIntent().getParcelableExtra("movie");

        movieText = findViewById(R.id.movieTitle);
        posterImageView = findViewById(R.id.app_bar_image);
        movieDirector = findViewById(R.id.movieDirector);

        new DownloadImage(posterImageView).execute(movie.getPosterUrl());
        movieText.setText(movie.getTitle());
        movieDirector.setText(movie.getDirector());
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
