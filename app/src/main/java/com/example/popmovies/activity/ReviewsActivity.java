package com.example.popmovies.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.popmovies.Interfaces.ItemClickListener;
import com.example.popmovies.R;
import com.example.popmovies.adapter.ListReviewAdapter;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.model.ReviewItem;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.App;
import com.example.popmovies.utils.ServerManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

/**
 * Activity showing all the reviews submitted for a single movie
 */
public class ReviewsActivity extends AppCompatActivity implements ItemClickListener {

    private ArrayList<ReviewItem> reviews = new ArrayList<ReviewItem>();
    private MovieItem movie;
    private ListReviewAdapter reviewAdapter;
    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reviews);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        movie = getIntent().getParcelableExtra(getString(R.string.movie));

        getSupportActionBar().setTitle(movie.getTitle());
        getSupportActionBar().setSubtitle(getString(R.string.AllReviewsTitle));
        
        recyclerView = findViewById(R.id.reviews);
        reviewAdapter = new ListReviewAdapter(reviews,this);
        recyclerView.setAdapter(reviewAdapter);
        
        getAllMovieReviewFromServer(movie.getId());
    }

    /**
     * Get all the reviews from the server and notify the adapter
     * @param movieId
     */
    private void getAllMovieReviewFromServer(String movieId) {


        ServerManager.getAllReviews(movieId, new Response.Listener<JSONObject>() {

            @Override
            public void onResponse(JSONObject response) {

                reviews.clear();
                reviews.addAll(parseReviewItemsFromJson(response));
                reviewAdapter.notifyDataSetChanged();
            }
        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                // TODO: Handle error
                App.showGeneralErrorMessage(getCurrentFocus());
            }
        });
    }

    /**
     * Parse the json response containing the reviews and add them to the list
     * @param response
     * @return
     */
    private ArrayList<ReviewItem> parseReviewItemsFromJson(JSONObject response){

        ArrayList<ReviewItem> items = new ArrayList<ReviewItem>();
        items.clear();

        try {
            JSONArray reviews = response.getJSONArray(getString(R.string.reviewsJsonKey));

            for (int i = 0; i < reviews.length(); i++) {

                JSONObject review = reviews.getJSONObject(i);

                ReviewItem reviewItem = new ReviewItem();
                reviewItem.setUser(new UserItem(review));
                reviewItem.setMovie(movie);
                reviewItem.setReviewDataFromJson(review);

                items.add(reviewItem);
            }
        }catch(JSONException e){
            App.showGeneralErrorMessage(getCurrentFocus());
        }

        return  items;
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

    /**
     * Callback for the click of the user on the like button of a review
     * @param view
     * @param position
     */
    @Override
    public void onItemClick(View view, int position) {
        ReviewItem review = reviewAdapter.getItems().get(position);

        if(review.isMyLike()){
            //remove like from review
            review.setLikes(review.getLikes() - 1);
            review.setMyLike(false);
            ServerManager.unlike(review.getMovie().getId(), review.getUser().getIdUser(), null, null);
        }else{
            //like to the review
            review.setLikes(review.getLikes() + 1);
            review.setMyLike(true);
            ServerManager.like(review.getMovie().getId(), review.getUser().getIdUser(), null, null);
        }

        reviewAdapter.notifyDataSetChanged();
    }

    @Override
    public void onItemLongClick(View view, int position) {}
}
