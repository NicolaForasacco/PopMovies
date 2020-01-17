package com.example.popmovies.fragment;


import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.popmovies.R;
import com.example.popmovies.adapter.FeedAdapter;
import com.example.popmovies.helper.PreferencesManager;
import com.example.popmovies.helper.SQLiteHandler;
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
public class FeedFragment extends Fragment {

    private RecyclerView feedList;
    private ArrayList<FeedItem> feedItems = new ArrayList<FeedItem>();
    private FeedAdapter feedAdapter;
    private PreferencesManager pref;
    private SQLiteHandler db;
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
        db = new SQLiteHandler(getContext());

        feedList = getView().findViewById(R.id.feedList);
        //feedList.addItemDecoration(new DividerItemDecoration(getContext(), DividerItemDecoration.VERTICAL));

        refreshLayout = getView().findViewById(R.id.refreshLayout);

        feedAdapter = new FeedAdapter(feedItems);
        feedList.setAdapter(feedAdapter);

        refreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                updateFeed(db.getUserDetails(pref.loggedUser()));
            }
        });

        updateFeed(db.getUserDetails(pref.loggedUser()));
    }

    public void updateFeed(UserItem user){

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

        //TODO tutto da fare

        ArrayList<FeedItem> items = new ArrayList<FeedItem>();
        items.clear();
        items.add(new FollowFeedItem( new UserItem(2,"luca","https://image.tmdb.org/t/p/w500/cA3ncPFv1oFZYx4AaiQDbHSDy9e.jpg",null),
                new UserItem(2,"nico","",null)));

        items.add(new ReviewItem(new UserItem(2,"gian","https://image.tmdb.org/t/p/w500/cA3ncPFv1oFZYx4AaiQDbHSDy9e.jpg",null),
                new MovieItem(3,"film1","https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg",""),
                "molto bello",
                4,
                10));

        items.add(new ReviewItem(new UserItem(2,"gian","https://image.tmdb.org/t/p/w500/cA3ncPFv1oFZYx4AaiQDbHSDy9e.jpg",null),
                new MovieItem(4,"film4","https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg",""),
                "molto bello",
                4,
                10));

        items.add(new ReviewItem(new UserItem(2,"gian","https://image.tmdb.org/t/p/w500/cA3ncPFv1oFZYx4AaiQDbHSDy9e.jpg",null),
                new MovieItem(3,"film1","https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg",""),
                "molto bello molto bello molto bello molto bello molto bello molto bello molto bello molto bello molto bello molto bello",
                4,
                50));

        items.add(new FollowFeedItem( new UserItem(2,"enrico","https://image.tmdb.org/t/p/w500/cA3ncPFv1oFZYx4AaiQDbHSDy9e.jpg",null),
                new UserItem(2,"nico","",null)));

        items.add(new FollowFeedItem( new UserItem(2,"silvio","https://image.tmdb.org/t/p/w500/cA3ncPFv1oFZYx4AaiQDbHSDy9e.jpg",null),
                new UserItem(2,"nico","",null)));

        return  items;
    }
}
