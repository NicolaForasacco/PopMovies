package com.example.popmovies.model;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Model class for the AddToWatchList item in the feed
 */
public class AddToWatchListFeedItem extends FeedItem {

    /**
     * The user that added the movie to his watchlist
     */
    private UserItem user;

    /**
     * The movie added to the watchlist
     */
    private MovieItem movieItem;

    public AddToWatchListFeedItem(UserItem user, MovieItem movieItem){
        this.user = user;
        this.movieItem = movieItem;
    }

    /**
     * Return a AddToWatchListFeedItem parsed a json object
     * @param json
     * @return
     * @throws JSONException
     */
    public static AddToWatchListFeedItem fromJsonFeed(JSONObject json) throws JSONException {
        UserItem user = new UserItem(json);
        MovieItem movie = new MovieItem(json);
        AddToWatchListFeedItem addToWatchListFeedItem = new AddToWatchListFeedItem(user,movie);
        addToWatchListFeedItem.setDateFromJson(json);

        return addToWatchListFeedItem;
    }

    //region Getter and Setter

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

    //endregion
}
