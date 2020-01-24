package com.example.popmovies.fragment;


import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.popmovies.R;
import com.example.popmovies.adapter.FeedAdapter;
import com.example.popmovies.helper.PreferencesManager;
import com.example.popmovies.model.AddToWatchListFeedItem;
import com.example.popmovies.model.FeedItem;
import com.example.popmovies.model.FollowFeedItem;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.model.ReviewItem;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.RequestController;

import org.json.JSONObject;
import java.util.ArrayList;


/**
 * A simple {@link Fragment} subclass.
 */
public class FeedFragment extends Fragment implements FeedAdapter.LikeClickListener{

    private RecyclerView feedList;
    private ArrayList<FeedItem> feedItems = new ArrayList<FeedItem>();
    private FeedAdapter feedAdapter;
    private PreferencesManager pref;
    private SwipeRefreshLayout refreshLayout;

    public FeedFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment

        return inflater.inflate(R.layout.fragment_feed, container, false);
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        pref = new PreferencesManager(getContext());

        feedList = getView().findViewById(R.id.feedList);

        refreshLayout = getView().findViewById(R.id.refreshLayout);

        feedAdapter = new FeedAdapter(feedItems, this);
        feedList.setAdapter(feedAdapter);

        refreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                updateFeed(pref.loggedUser());
            }
        });

        updateFeed(pref.loggedUser());
    }

    public void updateFeed(int userId){

        //TODO effettuare richiesta del feed al server

        String url = "https://jsonplaceholder.typicode.com/todos/1";

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest
                (Request.Method.GET, url, null, new Response.Listener<JSONObject>() {

                    @Override
                    public void onResponse(JSONObject response) {

                        feedItems.clear();
                        feedItems.addAll(parseFeedItemsFromJson(response));
                        feedAdapter.notifyDataSetChanged();
                        refreshLayout.setRefreshing(false);

                    }
                }, new Response.ErrorListener() {

                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // TODO: Handle error
                    }
                });

        RequestController.getInstance(getContext()).addToRequestQueue(jsonObjectRequest);
    }

    private ArrayList<FeedItem> parseFeedItemsFromJson( JSONObject response){

        //TODO parser da fare

        ArrayList<FeedItem> items = new ArrayList<FeedItem>();

        UserItem gian = new UserItem(2,"Gianluca","https://image.tmdb.org/t/p/w500/cA3ncPFv1oFZYx4AaiQDbHSDy9e.jpg",null);
        UserItem enrico = new UserItem(2,"Enrico","https://image.tmdb.org/t/p/w500/kBU6oM3Olh396AkxgnT0gICiQmu.jpg",null);
        UserItem nico = new UserItem(2,"Nicola","",null);
        UserItem silvio = new UserItem(2,"Silvio","https://image.tmdb.org/t/p/w500/wTTvT0GeVjzyUQG9ydX7XaAZKNr.jpg",null);

        MovieItem film3 = new MovieItem("3","Film3","https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg",null,"film d'azione a Miami");
        MovieItem film4 = new MovieItem("4","Film4","https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg",null,"film d'azione a Miami");

        items.add(new ReviewItem(gian, film3, "molto bello", ReviewItem.PopScore.BEAUTIFUL, 10));
        items.add(new ReviewItem(gian, film4, "molto bello", ReviewItem.PopScore.BEAUTIFUL, 10));
        items.add(new ReviewItem(gian, film3,"molto bello molto bello molto bello molto bello molto bello molto bello", ReviewItem.PopScore.GOOD, 50));

        items.add(new FollowFeedItem(enrico, silvio));
        items.add(new FollowFeedItem(silvio, nico));

        items.add(new AddToWatchListFeedItem(silvio, film4));

        return  items;
    }

    @Override
    public void onClick(View view, int position) {
        ReviewItem review = (ReviewItem) feedAdapter.getItems().get(position);

        if(review.isMyLike()){
            //tolgo il like dalla review
            review.setLikes(review.getLikes() - 1);
            review.setMyLike(false);
        }else{
            //metto il like alla review
            review.setLikes(review.getLikes() + 1);
            review.setMyLike(true);
        }

        //TODO inviare like messo tolto al server
        feedAdapter.notifyDataSetChanged();

    }
}
