package com.example.popmovies.model;

public class AddToWatchListFeedItem extends FeedItem {
    private UserItem user;
    private MovieItem movieItem;

    public AddToWatchListFeedItem(UserItem user, MovieItem movieItem){
        this.user = user;
        this.movieItem = movieItem;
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
