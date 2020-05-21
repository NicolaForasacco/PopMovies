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
import android.widget.Toast;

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
import com.example.popmovies.utils.App;
import com.example.popmovies.utils.RequestController;
import com.example.popmovies.utils.ServerManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;


/**
 * Fragment containing the feed
 */
public class FeedFragment extends Fragment implements FeedAdapter.LikeClickListener{

    /**
     * the recyclerview (grid) which show the feed items
     */
    private RecyclerView feedList;

    private ArrayList<FeedItem> feedItems = new ArrayList<FeedItem>();

    /**
     * Adapter for the feed items
     */
    private FeedAdapter feedAdapter;

    private PreferencesManager pref;
    private SwipeRefreshLayout refreshLayout;

    public FeedFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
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
                updateFeed();
            }
        });

        updateFeed();
    }

    /**
     * Update the feed doing a request to the server and notifying the adapter with the results
     */
    public void updateFeed(){

        Response.Listener<JSONObject> success = new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                feedItems.clear();
                feedItems.addAll(parseFeedItemsFromJson(response));
                feedAdapter.notifyDataSetChanged();
                refreshLayout.setRefreshing(false);
            }
        };
        
        Response.ErrorListener error = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                refreshLayout.setRefreshing(false);
                App.showGeneralErrorMessage(null);
            }
        };

        refreshLayout.setRefreshing(true);

        ServerManager.feed(1, success, error);
    }

    /**
     * Parse the possible json results of the server request
     * @param response
     * @return
     */
    private ArrayList<FeedItem> parseFeedItemsFromJson(JSONObject response){

        ArrayList<FeedItem> items = new ArrayList<FeedItem>();
        try {
            JSONArray feedPage = response.getJSONArray(getString(R.string.results));
            for (int i = 0; i < feedPage.length(); i++) {
                JSONObject item = feedPage.getJSONObject(i);
                switch (item.getString("type")) {
                    case "follow":
                        items.add(FollowFeedItem.fromJsonFeed(item));
                        break;
                    case "seen":
                        items.add(ReviewItem.fromJsonFeed(item));
                        break;
                    case "watchlater":
                        items.add(AddToWatchListFeedItem.fromJsonFeed(item));
                        break;
                }
            }
        } catch (JSONException e) {
            App.showGeneralErrorMessage(null);
        }
        return  items;
    }

    @Override
    public void onClick(View view, int position) {
        ReviewItem review = (ReviewItem) feedAdapter.getItems().get(position);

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

        feedAdapter.notifyDataSetChanged();
    }
}
