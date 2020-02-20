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
        UserItem user = new UserItem(json.getInt("userId"), json.getString("name"), json.getString("avatar"), null);
        MovieItem movie = new MovieItem(json.getString("movieId"), json.getString("title"), json.getString("poster"), "Director", json.getString("plot"));
        return new AddToWatchListFeedItem(user, movie);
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
