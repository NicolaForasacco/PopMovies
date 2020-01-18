package com.example.popmovies.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.popmovies.R;
import com.example.popmovies.adapter.CastAdapter;
import com.example.popmovies.fragment.ReviewDialogFragment;
import com.example.popmovies.helper.PreferencesManager;
import com.example.popmovies.helper.SQLiteHandler;
import com.example.popmovies.model.CastItem;
import com.example.popmovies.model.FeedItem;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.model.ReviewItem;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.DownloadImage;
import com.example.popmovies.utils.RequestController;
import com.example.popmovies.utils.ResourseManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.w3c.dom.Text;

import java.util.ArrayList;

public class MovieActivity extends AppCompatActivity implements ReviewDialogFragment.NoticeDialogListener {

    private MovieItem movie;
    private ArrayList<CastItem> castItems = new ArrayList<CastItem>();
    private ReviewItem myReview, bestReview, worstReview;
    private UserItem user;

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

    private RecyclerView castRecyclerView;
    private CastAdapter castAdapter;
    private LinearLayout bestReviewLyt, myReviewLyt, worstReviewLyt;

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
        myReview = db.getReview(pref.loggedUser(), movie.getId());

        if(myReview != null)
            movie.setSeen(true);

        movieText = findViewById(R.id.movieTitle);
        posterImageView = findViewById(R.id.app_bar_image);
        movieDirector = findViewById(R.id.movieDirector);
        moviePlot = findViewById(R.id.moviePlot);
        imdbRating = findViewById(R.id.imdbRating);
        tomatoesRating = findViewById(R.id.tomatoesRating);
        metaRating = findViewById(R.id.metaRating);
        watchListBtn = findViewById(R.id.watchlistButton);
        seenBtn = findViewById(R.id.seenButton);

        myReviewLyt = findViewById(R.id.myReviewLyt);
        bestReviewLyt = findViewById(R.id.bestReviewLyt);
        worstReviewLyt = findViewById(R.id.worstReviewLyt);

        myReviewLyt.setVisibility(View.GONE);
        bestReviewLyt.setVisibility(View.GONE);
        worstReviewLyt.setVisibility(View.GONE);

        castRecyclerView = findViewById(R.id.castList);
        castAdapter = new CastAdapter(castItems);
        castRecyclerView.setAdapter(castAdapter);

        watchListBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if(movie.isInWatchList()) {
                    //TODO richiesta al server per rimuovere il film anche lì e quindi eseguire le operazioni in locale dopo la risposta del server
                    movie.setInWatchList(false);
                    db.removeFromWatchList(pref.loggedUser(), movie.getId());
                } else {
                    //TODO richiesta al sever per aggiungere il film e quindi eseguire le operazioni in locale dopo la risposta del server
                    movie.setInWatchList(true);
                    db.addMovie(movie);
                    db.addMovieToWatchList(pref.loggedUser(), movie.getId());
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
                    // TODO richiesta server eliminazione review e quindi eseguire le operazioni in locale dopo la risposta del server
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

                        parseReviews(response);
                        showReviews();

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

            //movie.setId(Integer.parseInt(response.getString("id")));  //TODO da togliere il commento una volta funzionanti le richieste e risposte dal server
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
            movie.setInWatchList(response.getBoolean("inWatchList"));

            JSONArray mainCast = response.getJSONArray("mainCast");

            castItems.clear();
            for(int i = 0; i < mainCast.length(); i++){
                JSONObject castMember = mainCast.getJSONObject(i);
                castItems.add(new CastItem(castMember.getString("name"), castMember.getString("pic")));
            }

        }catch (JSONException e){}

        return movie;
    }

    private void parseReviews(JSONObject response){

        try {

            if (movie.isSeen())
                myReview = new ReviewItem(db.getUserDetails(pref.loggedUser()),
                        movie,
                        response.getString("myReview"),
                        response.getInt("myPopScore"),
                        response.getInt("likes"));

            JSONObject bestReviewObject = response.getJSONObject("bestReview");
            if (bestReviewObject != null) {

                UserItem user = new UserItem();
                user.setIdUser(bestReviewObject.getInt("userId"));
                user.setName(bestReviewObject.getString("name"));
                user.setImageUrl(bestReviewObject.getString("avatar"));

                bestReview = new ReviewItem(user,
                        movie,
                        bestReviewObject.getString("text"),
                        bestReviewObject.getInt("popScore"),
                        bestReviewObject.getInt("likes"));
            }

            JSONObject worstReviewObject = response.getJSONObject("worstReview");
            if (worstReviewObject != null) {

                UserItem user = new UserItem();
                user.setIdUser(worstReviewObject.getInt("userId"));
                user.setName(worstReviewObject.getString("name"));
                user.setImageUrl(worstReviewObject.getString("avatar"));

                worstReview = new ReviewItem(user,
                        movie,
                        worstReviewObject.getString("text"),
                        worstReviewObject.getInt("popScore"),
                        worstReviewObject.getInt("likes"));
            }
        }catch (JSONException e){}

        return;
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


        castAdapter.notifyDataSetChanged();
    }

    private void showReviews(){

        if(myReview != null){
            myReviewLyt.setVisibility(View.VISIBLE);

            ((TextView)myReviewLyt.findViewById(R.id.myReview)).setText(myReview.getReview());
            ((ImageView)myReviewLyt.findViewById(R.id.myPopScore)).setImageDrawable(ResourseManager.getPopScoreImage(myReview.getPopScore(),getApplicationContext()));
        }

        if(bestReview != null){
            bestReviewLyt.setVisibility(View.VISIBLE);

            new DownloadImage(((ImageView)bestReviewLyt.findViewById(R.id.userImageBest))).execute(bestReview.getUser().getImageUrl());
            ((TextView)bestReviewLyt.findViewById(R.id.userNameBest)).setText(bestReview.getUser().getName());
            ((TextView)bestReviewLyt.findViewById(R.id.reviewBest)).setText(bestReview.getReview());
            ((ImageView)bestReviewLyt.findViewById(R.id.popScoreBest)).setImageDrawable(ResourseManager.getPopScoreImage(bestReview.getPopScore(),getApplicationContext()));

            if(bestReview.getLikes() > 0) {
                bestReviewLyt.findViewById(R.id.bestLikes).setVisibility(View.VISIBLE);
                ((TextView) bestReviewLyt.findViewById(R.id.bestLikes)).setText(String.valueOf(bestReview.getLikes()));
            }else
                bestReviewLyt.findViewById(R.id.bestLikes).setVisibility(View.GONE);
        }

        if(worstReview != null){
            worstReviewLyt.setVisibility(View.VISIBLE);

            new DownloadImage(((ImageView)worstReviewLyt.findViewById(R.id.userImageWorst))).execute(worstReview.getUser().getImageUrl());
            ((TextView)worstReviewLyt.findViewById(R.id.userNameWorst)).setText(worstReview.getUser().getName());
            ((TextView)worstReviewLyt.findViewById(R.id.reviewWorst)).setText(worstReview.getReview());
            ((ImageView)worstReviewLyt.findViewById(R.id.popScoreWorst)).setImageDrawable(ResourseManager.getPopScoreImage(worstReview.getPopScore(),getApplicationContext()));

            if(worstReview.getLikes() > 0) {
                worstReviewLyt.findViewById(R.id.worstLikes).setVisibility(View.VISIBLE);
                ((TextView)worstReviewLyt.findViewById(R.id.worstLikes)).setText(String.valueOf(worstReview.getLikes()));
            }else
                worstReviewLyt.findViewById(R.id.worstLikes).setVisibility(View.GONE);
        }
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

        myReview = new ReviewItem(db.getUserDetails(pref.loggedUser()),
                                            movie,
                                            ((EditText)dialog.getDialog().findViewById(R.id.reviewEdit)).getText().toString(),
                                            ((ReviewDialogFragment)dialog).getPopScore(),
                                            0);
        sendReview(myReview);
    }

    @Override
    public void onDialogNegativeClick(DialogFragment dialog) {
        dialog.getDialog().cancel();
    }

    private void sendReview(ReviewItem review){

        //TODO inviare review al server ed eseguire le operazioni in locale dopo la risposta del server
        movie.setSeen(true);
        db.addReview(myReview);

        showMovieDetails(movie);
        showReviews();
    }
}
