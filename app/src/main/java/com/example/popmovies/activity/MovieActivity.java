package com.example.popmovies.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.popmovies.R;
import com.example.popmovies.adapter.CastAdapter;
import com.example.popmovies.fragment.ReviewDialogFragment;
import com.example.popmovies.helper.PreferencesManager;
import com.example.popmovies.helper.SQLiteHandler;
import com.example.popmovies.model.CastItem;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.model.ReviewItem;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.App;
import com.example.popmovies.utils.ResourceManager;
import com.example.popmovies.utils.ServerManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

/**
 * Activity displaying the details of a single movie
 */
public class MovieActivity extends AppCompatActivity implements ReviewDialogFragment.NoticeDialogListener {

    private MovieItem movie;
    private ArrayList<CastItem> castItems = new ArrayList<CastItem>();
    private ReviewItem myReview, bestReview, worstReview;

    private SQLiteHandler db;
    private PreferencesManager pref;

    private ImageView posterImageView, watchListBtn, seenBtn, shareBtn;
    private TextView movieTitleTxt, movieDirectorTxt, moviePlotTxt, imdbRatingTxt, tomatoesRatingTxt, metaRatingTxt, seenTxt, watchListTxt;
    private LinearLayout bestReviewLyt, myReviewLyt, worstReviewLyt;

    /**
     * Recycler view containing the cast of the movie
     */
    private RecyclerView castRecyclerView;

    private CastAdapter castAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie);

        pref = new PreferencesManager(getApplicationContext());
        db = new SQLiteHandler(getApplicationContext());

        userInterfaceInit();

        movie = getIntent().getParcelableExtra(getString(R.string.movie));

        if(movie != null) {
            movie.setInWatchList(db.isMovieInWatchList(pref.loggedUser(), movie.getId()));
            myReview = db.getReview(pref.loggedUser(), movie.getId());

            if (myReview != null) movie.setSeen(true);

            getMovieDetailsFromServer(movie.getId());
        }

        handleIntent(getIntent());
    }

    /**
     * Setup of the interface elements of the current activity
     */
    private void userInterfaceInit(){

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("");
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        movieTitleTxt = findViewById(R.id.movieTitle);
        posterImageView = findViewById(R.id.app_bar_image);
        movieDirectorTxt = findViewById(R.id.movieDirector);
        moviePlotTxt = findViewById(R.id.moviePlot);
        imdbRatingTxt = findViewById(R.id.imdbRating);
        tomatoesRatingTxt = findViewById(R.id.tomatoesRating);
        metaRatingTxt = findViewById(R.id.metaRating);

        watchListBtn = findViewById(R.id.watchlistButton);
        seenBtn = findViewById(R.id.seenButton);
        shareBtn = findViewById(R.id.shareButton);

        seenTxt = findViewById(R.id.seenTxt);
        watchListTxt = findViewById(R.id.watchListTxt);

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
                if(movie.isInWatchList())
                    deleteMovieFromWatchlist();
                else
                    putMovieInWatchlist();
            }
        });

        seenBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!movie.isSeen()) {
                    if(pref.skipReview())
                        sendEmptyReview();
                    else
                        showReviewForm(null);
                }else
                    removeReview();
            }
        });

        shareBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                shareMovieString();
            }
        });

        setUpQuickLinks();
    }

    /**
     * Setup the quick links to site as amazon, google etc.
     */
    private  void setUpQuickLinks(){
        findViewById(R.id.imdbLink).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String url = getApplicationContext().getString(R.string.imdbLink) + movie.getId();
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            }
        });

        findViewById(R.id.amazonLink).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String url = getApplicationContext().getString(R.string.amazonLink) + movie.getTitle();
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            }
        });

        findViewById(R.id.googleLink).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String url = getApplicationContext().getString(R.string.googleLink) + movie.getTitle();
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            }
        });

        findViewById(R.id.rottenTomatoesLink).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String url = getApplicationContext().getString(R.string.rottenTomatoesLink) + movie.getTitle();
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            }
        });
    }

    /**
     * Create an intent to share the movie link as a string outside of the app
     */
    private void shareMovieString(){
        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, getString(R.string.shareMovieUrl) + movie.getId());
        sendIntent.setType("text/plain");

        Intent shareIntent = Intent.createChooser(sendIntent, null);
        startActivity(shareIntent);
    }

    /**
     * Delete the movie from the watchlist in the client and server db
     */
    private void deleteMovieFromWatchlist(){

        watchListBtn.setImageDrawable(ResourceManager.getInWatchListImage(!movie.isInWatchList()));

        ServerManager.deleteFromWatchlist(movie.getId(), new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                movie.setInWatchList(false);
                db.removeFromWatchList(pref.loggedUser(), movie.getId());
                showMovieDetails(movie);
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                App.showGeneralErrorMessage(getCurrentFocus());
                showMovieDetails(movie);
            }
        });
    }

    /**
     * Put the movie in the watchlist in the client and server db
     */
    private void putMovieInWatchlist(){

        watchListBtn.setImageDrawable(ResourceManager.getInWatchListImage(!movie.isInWatchList()));

        ServerManager.putInWatchlist(movie.getId(), new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                movie.setInWatchList(true);
                db.addMovie(movie);
                db.addMovieToWatchList(pref.loggedUser(), movie.getId());
                showMovieDetails(movie);

            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                App.showGeneralErrorMessage(getCurrentFocus());
                showMovieDetails(movie);
            }
        });
    }

    /**
     * Handle the intent from a string link shared previously outside of the app
     * @param intent
     */
    private void handleIntent(Intent intent) {

        String appLinkAction = intent.getAction();
        Uri appLinkData = intent.getData();

        if (Intent.ACTION_VIEW.equals(appLinkAction) && appLinkData != null){
            String movieId = appLinkData.getLastPathSegment();

            getMovieDetailsFromServer(movieId);
        }
    }

    /**
     * Get the movie info from the server
     * @param movieId
     */
    private void getMovieDetailsFromServer(final String movieId){

        ServerManager.movies(movieId, new Response.Listener<JSONObject>() {

            @Override
            public void onResponse(JSONObject response) {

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
    }

    /**
     * Return a movie item parsed from the json
     * @param response
     * @return
     */
    private MovieItem parseJsonToMovie(JSONObject response){
        MovieItem movie = new MovieItem("1", "test1", "https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg", "director1", null);
        try{

            movie = new MovieItem(response);

            JSONArray mainCast = response.getJSONArray(getString(R.string.mainCastJsonKey));

            castItems.clear();
            for(int i = 0; i < mainCast.length(); i++){
                JSONObject castMember = mainCast.getJSONObject(i);
                castItems.add(new CastItem(castMember));
            }

        }catch (JSONException e){}

        return movie;
    }

    /**
     * Parse the response json object containing the logged user review and the best/worst ones
     * @param response
     */
    private void parseReviews(JSONObject response){

        try {
            if (movie.isSeen())
                myReview = new ReviewItem(db.getUserDetails(pref.loggedUser()),
                        movie,
                        response.getString(getString(R.string.myReviewJsonKey)),
                        ReviewItem.PopScore.of(response.getInt(getString(R.string.myPopScoreJsonKey))),
                        response.getInt(getString(R.string.likesJsonKey)));

            JSONObject bestReviewObject;
            if (response.has(getString(R.string.bestReviewJsonKey))) {
                bestReviewObject = response.getJSONObject(getString(R.string.bestReviewJsonKey));

                bestReview = new ReviewItem();
                bestReview.setUser(new UserItem(bestReviewObject));
                bestReview.setMovie(movie);
                bestReview.setReviewDataFromJson(bestReviewObject);

            } else
                 bestReview = null;

            JSONObject worstReviewObject;
            if (response.has(getString(R.string.worstReviewJsonKey))) {
                worstReviewObject = response.getJSONObject(getString(R.string.worstReviewJsonKey));

                worstReview = new ReviewItem();
                worstReview.setUser(new UserItem(worstReviewObject));
                worstReview.setMovie(movie);
                worstReview.setReviewDataFromJson(worstReviewObject);
            } else
                worstReview = null;

            if(bestReview != null && worstReview != null) {
                findViewById(R.id.allReviewBtn).setVisibility(View.VISIBLE);
                findViewById(R.id.allReviewBtn).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        App.openReviewsActivity(movie);
                    }
                });
            }else
                findViewById(R.id.allReviewBtn).setVisibility(View.GONE);

        }catch (JSONException e){
            App.showGeneralErrorMessage(getCurrentFocus());
        }

        return;
    }

    /**
     * Bind the movie details to the corresponding views
     * @param movie
     */
    private void showMovieDetails(MovieItem movie){

        ServerManager.getImage(movie.getPosterUrl(), posterImageView, R.drawable.poster_placeholder);

        movieTitleTxt.setText(movie.getTitle());

        String underTitle = movie.getDirector() + ", " + movie.getYear() + " ∙ " + movie.getRuntime() + "min";
        movieDirectorTxt.setText(underTitle);

        moviePlotTxt.setText(movie.getPlot());

        ((ImageView)findViewById(R.id.popScore)).setImageDrawable(ResourceManager.getPopScoreImage(movie.getPopScore()));
        imdbRatingTxt.setText(String.valueOf(movie.getImdbRating()));
        tomatoesRatingTxt.setText(String.valueOf(movie.getRottenTomatoes()));
        metaRatingTxt.setText(String.valueOf(movie.getMetacritic()));
        ((TextView)findViewById(R.id.popScoreRating)).setText(String.valueOf(movie.getDoublePopScore()));

        ((TextView)findViewById(R.id.seenNumber)).setText(String.valueOf(movie.getSeenN()));
        ((TextView)findViewById(R.id.watchlistNumber)).setText(String.valueOf(movie.getInWatchListN()));

        watchListBtn.setImageDrawable(ResourceManager.getInWatchListImage(movie.isInWatchList()));

        if(movie.isInWatchList())
            watchListTxt.setText(getString(R.string.in_watchlist));
        else
            watchListTxt.setText(getString(R.string.add_to_watchlist));

        seenBtn.setImageDrawable(ResourceManager.getSeenImage(movie.isSeen()));

        if(movie.isSeen())
            seenTxt.setText(getString(R.string.seen));
        else
            seenTxt.setText(getString(R.string.not_seen));


        castAdapter.notifyDataSetChanged();
    }

    /**
     * Show the logged user review and the best/worst ones
     */
    private void showReviews(){

        if(myReview != null && myReview.getPopScore() != ReviewItem.PopScore.NONE){
            myReviewLyt.setVisibility(View.VISIBLE);
            myReviewLyt.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    showReviewForm(myReview);
                }
            });

            ((TextView)myReviewLyt.findViewById(R.id.myReview)).setText(myReview.getReview());
            ((ImageView)myReviewLyt.findViewById(R.id.myPopScore)).setImageDrawable(ResourceManager.getPopScoreImage(myReview.getPopScore()));
        }else
            myReviewLyt.setVisibility(View.GONE);

        if(bestReview != null){
            bestReviewLyt.setVisibility(View.VISIBLE);

            View.OnClickListener userClick = new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    App.openUserActivity(bestReview.getUser());
                }
            };

            ServerManager.getImage(bestReview.getUser().getImageUrl(),(ImageView)bestReviewLyt.findViewById(R.id.userImageBest), R.drawable.avatar_placeholder);
            ((ImageView)bestReviewLyt.findViewById(R.id.userImageBest)).setOnClickListener(userClick);

            ((TextView)bestReviewLyt.findViewById(R.id.userNameBest)).setText(bestReview.getUser().getName());
            ((TextView)bestReviewLyt.findViewById(R.id.userNameBest)).setOnClickListener(userClick);

            final TextView reviewTxt = (TextView)bestReviewLyt.findViewById(R.id.reviewBest);

            reviewTxt.setText(bestReview.getReview());
            reviewTxt.setOnClickListener(new View.OnClickListener() {
                boolean fullShowed = false;
                @Override
                public void onClick(View view) {

                    if(!fullShowed) {
                        reviewTxt.setMaxLines(Integer.MAX_VALUE);
                        reviewTxt.setEllipsize(null);
                    }else {

                        reviewTxt.setMaxLines(getResources().getInteger(R.integer.maxTextLinesSmall));
                        reviewTxt.setEllipsize(TextUtils.TruncateAt.END);
                    }

                    fullShowed = !fullShowed;
                }
            });

            ((ImageView)bestReviewLyt.findViewById(R.id.popScoreBest)).setImageDrawable(ResourceManager.getPopScoreImage(bestReview.getPopScore()));

            bestReviewLyt.findViewById(R.id.bestLikesLyt).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if(bestReview.isMyLike()){
                        //tolgo il like dalla review
                        bestReview.setLikes(bestReview.getLikes() - 1);
                        bestReview.setMyLike(false);
                        ServerManager.unlike(bestReview.getMovie().getId(), bestReview.getUser().getIdUser(), null, null);
                    }else{
                        //metto il like alla review
                        bestReview.setLikes(bestReview.getLikes() + 1);
                        bestReview.setMyLike(true);
                        ServerManager.like(bestReview.getMovie().getId(), bestReview.getUser().getIdUser(), null, null);
                    }
                    showReviews();
                }
            });

            ImageView bestLikesImg = bestReviewLyt.findViewById(R.id.bestLikesImg);
            TextView bestLikesTxt = bestReviewLyt.findViewById(R.id.bestLikesTxt);

            bestLikesImg.setImageDrawable(ResourceManager.getLikeThumb(bestReview.isMyLike()));

            if(bestReview.getLikes() > 0) {
                bestReviewLyt.findViewById(R.id.bestLikesTxt).setVisibility(View.VISIBLE);
                bestLikesTxt.setText(String.valueOf(bestReview.getLikes()));

                if(bestReview.isMyLike())
                    bestLikesTxt.setTextColor(getResources().getColor(R.color.colorAccent));
                else
                    bestLikesTxt.setTextColor(Color.BLACK);

            }else {
                bestLikesTxt.setTextColor(Color.BLACK);
                bestLikesTxt.setVisibility(View.GONE);
            }
        } else
            bestReviewLyt.setVisibility(View.GONE);

        if(worstReview != null){
            worstReviewLyt.setVisibility(View.VISIBLE);

            View.OnClickListener userClick = new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    App.openUserActivity(worstReview.getUser());
                }
            };

            ServerManager.getImage(worstReview.getUser().getImageUrl(),(ImageView)worstReviewLyt.findViewById(R.id.userImageWorst), R.drawable.avatar_placeholder);
            ((ImageView)worstReviewLyt.findViewById(R.id.userImageWorst)).setOnClickListener(userClick);

            ((TextView)worstReviewLyt.findViewById(R.id.userNameWorst)).setText(worstReview.getUser().getName());
            ((TextView)worstReviewLyt.findViewById(R.id.userNameWorst)).setOnClickListener(userClick);

            final TextView reviewTxt = (TextView)worstReviewLyt.findViewById(R.id.reviewWorst);

            reviewTxt.setText(worstReview.getReview());
            reviewTxt.setOnClickListener(new View.OnClickListener() {
                boolean fullShowed = false;
                @Override
                public void onClick(View view) {

                    if(!fullShowed) {
                        reviewTxt.setMaxLines(Integer.MAX_VALUE);
                        reviewTxt.setEllipsize(null);
                    }else {

                        reviewTxt.setMaxLines(getResources().getInteger(R.integer.maxTextLinesSmall));
                        reviewTxt.setEllipsize(TextUtils.TruncateAt.END);
                    }

                    fullShowed = !fullShowed;
                }
            });

            ((ImageView)worstReviewLyt.findViewById(R.id.popScoreWorst)).setImageDrawable(ResourceManager.getPopScoreImage(worstReview.getPopScore()));

            worstReviewLyt.findViewById(R.id.worstLikesLyt).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if(worstReview.isMyLike()){
                        //tolgo il like dalla review
                        worstReview.setLikes(worstReview.getLikes() - 1);
                        worstReview.setMyLike(false);
                        ServerManager.unlike(worstReview.getMovie().getId(), worstReview.getUser().getIdUser(), null, null);
                    }else{
                        //metto il like alla review
                        worstReview.setLikes(worstReview.getLikes() + 1);
                        worstReview.setMyLike(true);
                        ServerManager.like(worstReview.getMovie().getId(), worstReview.getUser().getIdUser(), null, null);
                    }
                    showReviews();
                }
            });

            ImageView worstLikesImg = worstReviewLyt.findViewById(R.id.worstLikesImg);
            TextView worstLikesTxt = worstReviewLyt.findViewById(R.id.worstLikesTxt);

            worstLikesImg.setImageDrawable(ResourceManager.getLikeThumb(worstReview.isMyLike()));

            if(worstReview.getLikes() > 0) {
                worstReviewLyt.findViewById(R.id.worstLikesTxt).setVisibility(View.VISIBLE);
                worstLikesTxt.setText(String.valueOf(worstReview.getLikes()));

                if(worstReview.isMyLike())
                    worstLikesTxt.setTextColor(getResources().getColor(R.color.colorAccent));
                else
                    worstLikesTxt.setTextColor(Color.BLACK);

            }else {
                worstLikesTxt.setTextColor(Color.BLACK);
                worstReviewLyt.findViewById(R.id.worstLikesTxt).setVisibility(View.GONE);
            }
        } else
            worstReviewLyt.setVisibility(View.GONE);
    }

    /**
     * Show the dialog containing the review form.
     * If the review is null the form will be empty otherwise it will be pre compiled
     *
     * @param review
     * @return
     */
    private ReviewDialogFragment showReviewForm(ReviewItem review){
        ReviewDialogFragment reviewDialog;

        if(review != null)
            reviewDialog = new ReviewDialogFragment(review,false);
        else
            reviewDialog = new ReviewDialogFragment(null,false);

        reviewDialog.setListener(this);
        reviewDialog.show(getSupportFragmentManager(),"ReviewDialog");

        return reviewDialog;
    }

    /*private ReviewDialogFragment showEmptyReviewForm(){
        ReviewDialogFragment emptyDialog = new ReviewDialogFragment(null,true);
        emptyDialog.show(getSupportFragmentManager(),"ReviewDialog");
        return emptyDialog;
    }*/

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleIntent(intent);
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

        ReviewDialogFragment reviewDialog = (ReviewDialogFragment)dialog;

        reviewDialog.showProgressBar();

        if(!movie.isSeen() && movie.isInWatchList())
            deleteMovieFromWatchlist();

        myReview = new ReviewItem(db.getUserDetails(pref.loggedUser()),
                                            movie,
                                            ((EditText)dialog.getDialog().findViewById(R.id.reviewEdit)).getText().toString(),
                                            reviewDialog.getReview().getPopScore(),
                                            reviewDialog.getReview().getLikes());
        sendReview(myReview, reviewDialog);
    }

    /**
     * Remove the movie from the watchlist and send to the server an empty review to check the movie as seen
     */
    private void sendEmptyReview(){
        if(!movie.isSeen() && movie.isInWatchList())
            deleteMovieFromWatchlist();

        myReview = new ReviewItem(db.getUserDetails(pref.loggedUser()), movie, "", ReviewItem.PopScore.NONE, 0);
        sendReview(myReview, null);
    }

    @Override
    public void onDialogNegativeClick(DialogFragment dialog) {
        dialog.getDialog().cancel();
    }

    /**
     * Send the review to the server and update the local db
     * @param review
     * @param dialog
     */
    private void sendReview(ReviewItem review, final ReviewDialogFragment dialog){

        Response.Listener<JSONObject> success = new Response.Listener<JSONObject>() {
                @Override
                public void onResponse(JSONObject response) {

                    if(!movie.isSeen() && movie.isInWatchList()) {
                        movie.setInWatchList(false);
                        db.removeFromWatchList(pref.loggedUser(), movie.getId());
                    }

                    if(db.isMovieSeen(pref.loggedUser(), movie.getId()))
                        db.updateReview(myReview);
                    else
                        db.addReview(myReview);

                    movie.setSeen(true);

                    if(dialog != null)
                        dialog.getDialog().cancel();

                    showMovieDetails(movie);
                    showReviews();
                }
            };

            Response.ErrorListener error = new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    dialog.hideProgressBar();
                    seenBtn.setImageDrawable(ResourceManager.getSeenImage(movie.isSeen()));
                    App.showGeneralErrorMessage(getCurrentFocus());
                }
            };

            try {
                seenBtn.setImageDrawable(ResourceManager.getSeenImage(!movie.isSeen()));
                ServerManager.setSeen(movie.getId(), review, success, error);

            } catch (JSONException e) {
                seenBtn.setImageDrawable(ResourceManager.getSeenImage(movie.isSeen()));
                dialog.hideProgressBar();
                App.showGeneralErrorMessage(getCurrentFocus());
        }
    }

    /**
     * Remove the review of the logged user from the server/client
     */
    private void removeReview(){

        seenBtn.setImageDrawable(ResourceManager.getSeenImage(!movie.isSeen()));

        ServerManager.unSeen(movie.getId(), new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {

                if(db.isMovieSeen(pref.loggedUser(), movie.getId()))
                    db.removeReview(myReview);

                movie.setSeen(false);
                myReview = null;


                getMovieDetailsFromServer(movie.getId());
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                seenBtn.setImageDrawable(ResourceManager.getSeenImage(movie.isSeen()));
                App.showGeneralErrorMessage(getCurrentFocus());
            }
        });
    }
}
