package com.example.popmovies.model;

import org.json.JSONException;
import org.json.JSONObject;

public class AddToWatchListFeedItem extends FeedItem {
    private UserItem user;
    private MovieItem movieItem;

    public AddToWatchListFeedItem(UserItem user, MovieItem movieItem){
        this.user = user;
        this.movieItem = movieItem;
    }

    public static AddToWatchListFeedItem fromJsonFeed(JSONObject json) throws JSONException {
        UserItem user = new UserItem(json);
        MovieItem movie = new MovieItem(json);
        AddToWatchListFeedItem addToWatchListFeedItem = new AddToWatchListFeedItem(user,movie);
        addToWatchListFeedItem.setDateFromJson(json);

        return addToWatchListFeedItem;
    }

    public UserItem getUser() {
        return user;
    }

    public void setUser(UserItem user) {
        this.user = user;
    }

    public MovieItem getMovieItem() {
        return movieItem;
    }

    public void setMovieItem(MovieItem movieItem) {
        this.movieItem = movieItem;
    }
}
