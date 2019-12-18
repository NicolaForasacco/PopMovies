package com.example.popmovies.model;

public class ReviewItem extends FeedItem {

    private UserItem user;
    private MovieItem movieReviewed;
    private String review;

    public ReviewItem(UserItem user, MovieItem movieReviewed, String review){
        this.user = user;
        this.movieReviewed = movieReviewed;
        this.review = review;
    }

    public UserItem getUser() {
        return user;
    }

    public void setUser(UserItem user) {
        this.user = user;
    }

    public MovieItem getMovieReviewed() {
        return movieReviewed;
    }

    public void setMovieReviewed(MovieItem movieReviewed) {
        this.movieReviewed = movieReviewed;
    }

    public String getReview() {
        return review;
    }

    public void setReview(String review) {
        this.review = review;
    }
}
