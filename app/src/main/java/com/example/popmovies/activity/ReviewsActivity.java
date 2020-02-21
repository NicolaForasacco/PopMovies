package com.example.popmovies.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.popmovies.R;
import com.example.popmovies.adapter.FeedAdapter;
import com.example.popmovies.adapter.ListReviewAdapter;
import com.example.popmovies.model.CastItem;
import com.example.popmovies.model.FeedItem;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.model.ReviewItem;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.App;
import com.example.popmovies.utils.RequestController;
import com.example.popmovies.utils.ServerManager;
import com.facebook.appevents.ml.Utils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

import static com.example.popmovies.utils.App.getContext;

public class ReviewsActivity extends AppCompatActivity implements ListReviewAdapter.LikeClickListener {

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

        movie = getIntent().getParcelableExtra("movie");

        getSupportActionBar().setTitle(movie.getTitle());
        getSupportActionBar().setSubtitle("Tutte le review");
        
        recyclerView = findViewById(R.id.reviews);
        reviewAdapter = new ListReviewAdapter(reviews,this);
        recyclerView.setAdapter(reviewAdapter);
        
        getAllMovieReviewFromServer(movie.getId());
    }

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
                Toast.makeText(App.getContext(), "Something went wrong", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private ArrayList<ReviewItem> parseReviewItemsFromJson(JSONObject response){

        ArrayList<ReviewItem> items = new ArrayList<ReviewItem>();
        items.clear();

        try {
            JSONArray reviews = response.getJSONArray("reviews");

            for (int i = 0; i < reviews.length(); i++) {

                JSONObject review = reviews.getJSONObject(i);

                UserItem user = new UserItem();
                user.setIdUser(review.getInt("userId"));
                user.setName(review.getString("name"));
                user.setImageUrl(review.getString("avatar"));

                ReviewItem reviewItem = new ReviewItem(user,
                        movie,
                        review.getString("text"),
                        ReviewItem.PopScore.of(review.getInt("popScore")),
                        review.getInt("likes"));

                reviewItem.setMyLike(review.getBoolean("myLike"));

                items.add(reviewItem);
            }
        }catch(JSONException e){}

        return  items;
    }

    @Override
    public void onClick(View view, int position) {
        ReviewItem review = (ReviewItem) reviewAdapter.getItems().get(position);

        if(review.isMyLike()){
            //tolgo il like dalla review
            review.setLikes(review.getLikes() - 1);
            review.setMyLike(false);
            ServerManager.unlike(review.getMovie().getId(), review.getUser().getIdUser(), null, null);
        }else{
            //metto il like alla review
            review.setLikes(review.getLikes() + 1);
            review.setMyLike(true);
            ServerManager.like(review.getMovie().getId(), review.getUser().getIdUser(), null, null);
        }

        reviewAdapter.notifyDataSetChanged();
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
