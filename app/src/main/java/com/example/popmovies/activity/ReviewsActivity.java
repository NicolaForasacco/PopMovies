package com.example.popmovies.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.popmovies.R;
import com.example.popmovies.adapter.FeedAdapter;
import com.example.popmovies.adapter.ListReviewAdapter;
import com.example.popmovies.model.FeedItem;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.model.ReviewItem;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.RequestController;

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

        //TODO richiesta al server per ottenere tutte le review e parse

        String url = "https://jsonplaceholder.typicode.com/todos/1";

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest
                (Request.Method.GET, url, null, new Response.Listener<JSONObject>() {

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
                    }
                });

        RequestController.getInstance(getContext()).addToRequestQueue(jsonObjectRequest);
    }

    private ArrayList<ReviewItem> parseReviewItemsFromJson(JSONObject response){

        //TODO parser da fare

        ArrayList<ReviewItem> items = new ArrayList<ReviewItem>();

        UserItem gian = new UserItem(2,"Gianluca","https://image.tmdb.org/t/p/w500/cA3ncPFv1oFZYx4AaiQDbHSDy9e.jpg",null);
        UserItem enrico = new UserItem(2,"Enrico","https://image.tmdb.org/t/p/w500/kBU6oM3Olh396AkxgnT0gICiQmu.jpg",null);
        UserItem nico = new UserItem(2,"Nicola","",null);
        UserItem silvio = new UserItem(2,"Silvio","https://image.tmdb.org/t/p/w500/wTTvT0GeVjzyUQG9ydX7XaAZKNr.jpg",null);
        
        items.add(new ReviewItem(gian, movie, "molto bello", ReviewItem.PopScore.BEAUTIFUL, 10));
        items.add(new ReviewItem(enrico, movie, "molto bello", ReviewItem.PopScore.BEAUTIFUL, 10));
        items.add(new ReviewItem(silvio, movie,"molto bello molto bello molto bello molto bello molto bello molto bello", ReviewItem.PopScore.GOOD, 50));

        items.add(new ReviewItem(gian, movie, "molto bello", ReviewItem.PopScore.BEAUTIFUL, 10));
        items.add(new ReviewItem(enrico, movie, "molto bello", ReviewItem.PopScore.BEAUTIFUL, 10));
        items.add(new ReviewItem(silvio, movie,"molto molto molto molto molto molto molto molto molto molto molto molto molto molto molto molto molto molto molto molto molto moltomolto molto brutto", ReviewItem.PopScore.GOOD, 50));

        items.add(new ReviewItem(gian, movie, "molto bello", ReviewItem.PopScore.BEAUTIFUL, 10));
        items.add(new ReviewItem(enrico, movie, "molto bello", ReviewItem.PopScore.BEAUTIFUL, 10));
        items.add(new ReviewItem(silvio, movie,"molto bello molto bello molto bello molto bello molto bello molto bello", ReviewItem.PopScore.GOOD, 50));

        return  items;
    }

    @Override
    public void onClick(View view, int position) {
        ReviewItem review = (ReviewItem) reviewAdapter.getItems().get(position);

        if(review.isMyLike()){
            //tolgo il like dalla review
            review.setLikes(review.getLikes() - 1);
            review.setMyLike(false);
        }else{
            //metto il like alla review
            review.setLikes(review.getLikes() + 1);
            review.setMyLike(true);
        }

        //TODO inviare like messo o tolto al server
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
