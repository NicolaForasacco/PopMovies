package com.example.popmovies.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.DialogFragment;

import android.media.Image;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.popmovies.R;
import com.example.popmovies.fragment.ReviewDialogFragment;
import com.example.popmovies.helper.PreferencesManager;
import com.example.popmovies.helper.SQLiteHandler;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.model.ReviewItem;
import com.example.popmovies.utils.DownloadImage;
import com.example.popmovies.utils.RequestController;

import org.json.JSONException;
import org.json.JSONObject;

public class MovieActivity extends AppCompatActivity implements ReviewDialogFragment.NoticeDialogListener {

    private MovieItem movie;
    private TextView movieText;
    private ImageView posterImageView;
    private TextView movieDirector;
    private TextView moviePlot;
    private TextView imdbRating;
    private TextView tomatoesRating;
    private TextView metaRating;
    private ImageView watchListBtn;
    private SQLiteHandler db;
    private PreferencesManager pref;
    private ImageView seenBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        pref = new PreferencesManager(getApplicationContext());
        db = new SQLiteHandler(getApplicationContext());

        movie = getIntent().getParcelableExtra("movie");

        movie.setInWatchList(db.isMovieInWatchList(pref.loggedUser(), movie.getId()));

        movieText = findViewById(R.id.movieTitle);
        posterImageView = findViewById(R.id.app_bar_image);
        movieDirector = findViewById(R.id.movieDirector);
        moviePlot = findViewById(R.id.moviePlot);
        imdbRating = findViewById(R.id.imdbRating);
        tomatoesRating = findViewById(R.id.tomatoesRating);
        metaRating = findViewById(R.id.metaRating);
        watchListBtn = findViewById(R.id.watchlistButton);
        seenBtn = findViewById(R.id.seenButton);

        watchListBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                //TODO richiesta al server per rimuovere il film anche lì ?

                if(movie.isInWatchList()) {
                    movie.setInWatchList(false);
                    //db.removeFromWatchList(pref.loggedUser(),movie.getId());
                } else {
                    movie.setInWatchList(true);
                    //db.addMovie(movie);
                    //db.addMovieToWatchList(pref.loggedUser(), movie.getId());
                }
                showMovieDetails(movie);
            }
        });

        seenBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(!movie.isSeen()){
                    showReviewForm();
                }else {
                    // TODO
                }
            }
        });

        showMovieDetails(movie);
        getMovieDetailsFromServer(movie.getId());
    }

    private void getMovieDetailsFromServer(final int movieId){

        String url = "https://jsonplaceholder.typicode.com/todos/1";

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest
                (Request.Method.GET, url, null, new Response.Listener<JSONObject>() {

                    @Override
                    public void onResponse(JSONObject response) {

                        try {

                            {
                                //TODO da togliere quando la funzione effettuerà una vera richiesta al server
                                response = new JSONObject(getResources().getString(R.string.test));
                                response.put("inWatchList", movie.isInWatchList());
                                response.put("seen", movie.isSeen());
                            }

                        }catch (JSONException e){}

                        movie = parseJsonToMovie(response);
                        showMovieDetails(movie);
                    }
                }, new Response.ErrorListener() {

                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // TODO: Handle error
                    }
                });

        RequestController.getInstance(this).addToRequestQueue(jsonObjectRequest);
    }

    private MovieItem parseJsonToMovie(JSONObject response){
        MovieItem movie = new MovieItem();
        try{

            //movie.setId(Integer.parseInt(response.getString("id")));
            movie.setTitle(response.getString("title"));
            movie.setDirector(response.getString("director"));
            movie.setYear(Integer.parseInt(response.getString("year")));
            movie.setRuntime(Integer.parseInt(response.getString("runtime")));
            movie.setPlot(response.getString("plot"));
            movie.setImdbRating(Float.parseFloat(response.getString("imdbRating")));
            movie.setMetacritic(Integer.parseInt(response.getString("metacritic")));
            movie.setPosterUrl(response.getString("poster"));
            movie.setRated(response.getString("rated"));
            movie.setPopScore(response.getInt("popScore"));

            movie.setSeen(response.getBoolean("seen"));
            movie.setMyPopScore(response.getInt("myPopScore"));
            movie.setMyReview(response.getString("myReview"));
            movie.setInWatchList(response.getBoolean("inWatchList"));

        }catch (JSONException e){}

        return movie;
    }

    private void showMovieDetails(MovieItem movie){
        new DownloadImage(posterImageView).execute(movie.getPosterUrl());

        movieText.setText(movie.getTitle());

        String underTitle = movie.getDirector() + ", ";
        underTitle += movie.getYear() + " ∙ ";
        underTitle += movie.getRuntime() + "min";
        movieDirector.setText(underTitle);

        moviePlot.setText(movie.getPlot());

        imdbRating.setText(String.valueOf(movie.getImdbRating()));
        tomatoesRating.setText(String.valueOf(movie.getRottenTomatoes()));
        metaRating.setText(String.valueOf(movie.getMetacritic()));

        if(movie.isInWatchList())
            watchListBtn.setImageDrawable(getResources().getDrawable(R.drawable.ic_playlist_add_blue_24dp));
        else
            watchListBtn.setImageDrawable(getResources().getDrawable(R.drawable.ic_playlist_add_black_24dp));

        if(movie.isSeen())
            seenBtn.setImageDrawable(getResources().getDrawable(R.drawable.ic_visibility_green_24dp));
        else
            seenBtn.setImageDrawable(getResources().getDrawable(R.drawable.ic_visibility_off_black_24dp));
    }

    private void showReviewForm(){
        ReviewDialogFragment reviewDialog = new ReviewDialogFragment();
        reviewDialog.show(getSupportFragmentManager(),"ReviewDialog");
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

    @Override
    public void onDialogPositiveClick(DialogFragment dialog) {

        ReviewItem reviewItem = new ReviewItem();

        reviewItem.setReview(dialog.getDialog().findViewById(R.id.reviewEdit).toString());
        reviewItem.setPopScore(((ReviewDialogFragment)dialog).getPopScore());
        reviewItem.setUser(db.getUserDetails(pref.loggedUser()));
        reviewItem.setMovieReviewed(movie);
        movie.setSeen(true);

        //TODO aggiungere review al db locale
        sendReview(reviewItem);

        showMovieDetails(movie);
    }

    @Override
    public void onDialogNegativeClick(DialogFragment dialog) {
        dialog.getDialog().cancel();
    }

    private void sendReview(ReviewItem review){
        //TODO inviare review al server
    }
}
