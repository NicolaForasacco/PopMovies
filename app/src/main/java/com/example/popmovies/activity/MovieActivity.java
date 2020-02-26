package com.example.popmovies.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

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
import com.example.popmovies.utils.ResourseManager;
import com.example.popmovies.utils.ServerManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class MovieActivity extends AppCompatActivity implements ReviewDialogFragment.NoticeDialogListener {

    private MovieItem movie;
    private ArrayList<CastItem> castItems = new ArrayList<CastItem>();
    private ReviewItem myReview, bestReview, worstReview;

    private SQLiteHandler db;
    private PreferencesManager pref;

    private ImageView posterImageView, watchListBtn, seenBtn, shareBtn;
    private TextView movieText, movieDirector, moviePlot, imdbRating, tomatoesRating, metaRating;
    private LinearLayout bestReviewLyt, myReviewLyt, worstReviewLyt;
    private RecyclerView castRecyclerView;
    private CastAdapter castAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie);

        componentInit();

        pref = new PreferencesManager(getApplicationContext());
        db = new SQLiteHandler(getApplicationContext());

        movie = getIntent().getParcelableExtra("movie");

        if(movie != null) {
            movie.setInWatchList(db.isMovieInWatchList(pref.loggedUser(), movie.getId()));
            myReview = db.getReview(pref.loggedUser(), movie.getId());

            if (myReview != null)
                movie.setSeen(true);

            getMovieDetailsFromServer(movie.getId());
        }

        handleIntent(getIntent());
    }

    private void componentInit(){

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("");
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        movieText = findViewById(R.id.movieTitle);
        posterImageView = findViewById(R.id.app_bar_image);
        movieDirector = findViewById(R.id.movieDirector);
        moviePlot = findViewById(R.id.moviePlot);
        imdbRating = findViewById(R.id.imdbRating);
        tomatoesRating = findViewById(R.id.tomatoesRating);
        metaRating = findViewById(R.id.metaRating);
        watchListBtn = findViewById(R.id.watchlistButton);
        seenBtn = findViewById(R.id.seenButton);
        shareBtn = findViewById(R.id.shareButton);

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

                changeStatusInWatchlist(movie.isInWatchList());
            }
        });

        seenBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!movie.isSeen())
                    showReviewForm(null);
                else
                    removeReview();
            }
        });

        shareBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent sendIntent = new Intent();
                sendIntent.setAction(Intent.ACTION_SEND);
                sendIntent.putExtra(Intent.EXTRA_TEXT, "http://www.popmovies.com/movie/" + movie.getId());
                sendIntent.setType("text/plain");

                Intent shareIntent = Intent.createChooser(sendIntent, null);
                startActivity(shareIntent);
            }
        });
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleIntent(intent);
    }

    private void changeStatusInWatchlist(boolean inWatchlist){
        if (inWatchlist) {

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
                    Toast.makeText(App.getContext(), "Error with the request", Toast.LENGTH_LONG);
                }
            });

        } else {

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
                    Toast.makeText(App.getContext(), "Error with the request", Toast.LENGTH_LONG);
                }
            });
        }
    }

    private void handleIntent(Intent intent) {

        String appLinkAction = intent.getAction();
        Uri appLinkData = intent.getData();

        if (Intent.ACTION_VIEW.equals(appLinkAction) && appLinkData != null){
            String movieId = appLinkData.getLastPathSegment();

            getMovieDetailsFromServer(movieId);
        }
    }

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

    private MovieItem parseJsonToMovie(JSONObject response){
        MovieItem movie = new MovieItem("1", "test1", "https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg", "director1", null);
        try{

            movie = new MovieItem(response);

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
                        ReviewItem.PopScore.of(response.getInt("myPopScore")),
                        response.getInt("likes"));

            JSONObject bestReviewObject;
            if (response.has("bestReview")) {
                bestReviewObject = response.getJSONObject("bestReview");

                UserItem user = new UserItem();
                user.setIdUser(bestReviewObject.getInt("userId"));
                user.setName(bestReviewObject.getString("name"));
                user.setImageUrl(bestReviewObject.getString("avatar"));

                bestReview = new ReviewItem(user,
                        movie,
                        bestReviewObject.getString("text"),
                        ReviewItem.PopScore.of(bestReviewObject.getInt("popScore")),
                        bestReviewObject.getInt("likes"));
                bestReview.setMyLike(bestReviewObject.getBoolean("myLike"));
            } else
                 bestReview = null;

            JSONObject worstReviewObject;
            if (response.has("worstReview")) {
                worstReviewObject = response.getJSONObject("worstReview");

                UserItem user = new UserItem();
                user.setIdUser(worstReviewObject.getInt("userId"));
                user.setName(worstReviewObject.getString("name"));
                user.setImageUrl(worstReviewObject.getString("avatar"));

                worstReview = new ReviewItem(user,
                        movie,
                        worstReviewObject.getString("text"),
                        ReviewItem.PopScore.of(worstReviewObject.getInt("popScore")),
                        worstReviewObject.getInt("likes"));

                worstReview.setMyLike(worstReviewObject.getBoolean("myLike"));
            } else
                worstReview = null;

            if(bestReview != null && worstReview != null) {
                findViewById(R.id.allReviewBtn).setVisibility(View.VISIBLE);
                findViewById(R.id.allReviewBtn).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent intent = new Intent(getApplicationContext(), ReviewsActivity.class);
                        intent.putExtra("movie", movie);
                        startActivity(intent);
                    }
                });
            }else
                findViewById(R.id.allReviewBtn).setVisibility(View.GONE);

        }catch (JSONException e){
            Log.e("Error", e.getMessage());
        }

        return;
    }

    private void showMovieDetails(MovieItem movie){
        ServerManager.getImage(movie.getPosterUrl(), posterImageView, R.drawable.poster_placeholder);

        movieText.setText(movie.getTitle());

        String underTitle = movie.getDirector() + ", ";
        underTitle += movie.getYear() + " ∙ ";
        underTitle += movie.getRuntime() + "min";
        movieDirector.setText(underTitle);

        moviePlot.setText(movie.getPlot());

        ((ImageView)findViewById(R.id.popScore)).setImageDrawable(ResourseManager.getPopScoreImage(movie.getPopScore(),getApplicationContext()));
        imdbRating.setText(String.valueOf(movie.getImdbRating()));
        tomatoesRating.setText(String.valueOf(movie.getRottenTomatoes()));
        metaRating.setText(String.valueOf(movie.getMetacritic()));

        if(movie.isInWatchList()) {
            watchListBtn.setImageDrawable(getResources().getDrawable(R.drawable.ic_watchlist_add_colored_24dp));
            ((TextView)findViewById(R.id.watchListTxt)).setText(getString(R.string.in_watchlist));
        }else {
            watchListBtn.setImageDrawable(getResources().getDrawable(R.drawable.ic_watchlist_add_black_24dp));
            ((TextView)findViewById(R.id.watchListTxt)).setText(getString(R.string.add_to_watchlist));
        }

        if(movie.isSeen()) {
            ((TextView)findViewById(R.id.seenTxt)).setText(getString(R.string.seen));
            seenBtn.setImageDrawable(getResources().getDrawable(R.drawable.ic_seen_colored_24dp));
        }else {
            ((TextView)findViewById(R.id.seenTxt)).setText(getString(R.string.not_seen));
            seenBtn.setImageDrawable(getResources().getDrawable(R.drawable.ic_not_seen_black_24dp));
        }

        castAdapter.notifyDataSetChanged();
    }

    private void showReviews(){

        if(myReview != null){
            myReviewLyt.setVisibility(View.VISIBLE);
            myReviewLyt.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    showReviewForm(myReview);
                }
            });

            ((TextView)myReviewLyt.findViewById(R.id.myReview)).setText(myReview.getReview());
            ((ImageView)myReviewLyt.findViewById(R.id.myPopScore)).setImageDrawable(ResourseManager.getPopScoreImage(myReview.getPopScore(), getApplicationContext()));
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

            ((TextView)bestReviewLyt.findViewById(R.id.reviewBest)).setText(bestReview.getReview());
            ((ImageView)bestReviewLyt.findViewById(R.id.popScoreBest)).setImageDrawable(ResourseManager.getPopScoreImage(bestReview.getPopScore(),getApplicationContext()));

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

            if(bestReview.getLikes() > 0) {
                bestReviewLyt.findViewById(R.id.bestLikesTxt).setVisibility(View.VISIBLE);
                bestLikesTxt.setText(String.valueOf(bestReview.getLikes()));

                if(bestReview.isMyLike()){
                    bestLikesTxt.setTextColor(getResources().getColor(R.color.colorAccent));
                    bestLikesImg.setImageDrawable(getResources().getDrawable(R.drawable.ic_thumb_up_colored_24dp));
                }else {
                    bestLikesTxt.setTextColor(Color.BLACK);
                    bestLikesImg.setImageDrawable(getResources().getDrawable(R.drawable.ic_thumb_up_black_24dp));
                }
            }else {
                bestLikesTxt.setTextColor(Color.BLACK);
                bestLikesImg.setImageDrawable(getResources().getDrawable(R.drawable.ic_thumb_up_black_24dp));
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

            ((TextView)worstReviewLyt.findViewById(R.id.reviewWorst)).setText(worstReview.getReview());
            ((ImageView)worstReviewLyt.findViewById(R.id.popScoreWorst)).setImageDrawable(ResourseManager.getPopScoreImage(worstReview.getPopScore(),getApplicationContext()));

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

            if(worstReview.getLikes() > 0) {
                worstReviewLyt.findViewById(R.id.worstLikesTxt).setVisibility(View.VISIBLE);
                worstLikesTxt.setText(String.valueOf(worstReview.getLikes()));

                if(worstReview.isMyLike()){
                    worstLikesTxt.setTextColor(getResources().getColor(R.color.colorAccent));
                    worstLikesImg.setImageDrawable(getResources().getDrawable(R.drawable.ic_thumb_up_colored_24dp));
                }else {
                    worstLikesTxt.setTextColor(Color.BLACK);
                    worstLikesImg.setImageDrawable(getResources().getDrawable(R.drawable.ic_thumb_up_black_24dp));
                }
            }else {
                worstLikesTxt.setTextColor(Color.BLACK);
                worstLikesImg.setImageDrawable(getResources().getDrawable(R.drawable.ic_thumb_up_black_24dp));
                worstReviewLyt.findViewById(R.id.worstLikesTxt).setVisibility(View.GONE);
            }
        } else
            worstReviewLyt.setVisibility(View.GONE);
    }

    private void showReviewForm(ReviewItem review){
        ReviewDialogFragment reviewDialog;

        if(review != null)
            reviewDialog = new ReviewDialogFragment(review);
        else
            reviewDialog = new ReviewDialogFragment();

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

        if(!movie.isSeen())
            changeStatusInWatchlist(movie.isInWatchList());

        myReview = new ReviewItem(db.getUserDetails(pref.loggedUser()),
                                            movie,
                                            ((EditText)dialog.getDialog().findViewById(R.id.reviewEdit)).getText().toString(),
                                            ((ReviewDialogFragment)dialog).getReview().getPopScore(),
                                            ((ReviewDialogFragment)dialog).getReview().getLikes());
        sendReview(myReview);
    }

    @Override
    public void onDialogNegativeClick(DialogFragment dialog) {
        dialog.getDialog().cancel();
    }

    private void sendReview(ReviewItem review){

        try {
            ServerManager.setSeen(movie.getId(), review, new Response.Listener<JSONObject>() {
                @Override
                public void onResponse(JSONObject response) {

                    if(movie.isInWatchList()) {
                        movie.setInWatchList(false);
                        db.removeFromWatchList(pref.loggedUser(), movie.getId());
                    }

                    if(db.isMovieSeen(pref.loggedUser(), movie.getId()))
                        db.updateReview(myReview);
                    else
                        db.addReview(myReview);

                    movie.setSeen(true);

                    showMovieDetails(movie);
                    showReviews();

                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    Toast.makeText(App.getContext(), "Error with the request", Toast.LENGTH_LONG);
                }
            });
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(App.getContext(), "Error with the json", Toast.LENGTH_LONG);
        }
    }

    private void removeReview(){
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
                Toast.makeText(App.getContext(), "Something went wrong", Toast.LENGTH_LONG);
            }
        });
    }
}
