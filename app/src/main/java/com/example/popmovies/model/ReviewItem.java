package com.example.popmovies.model;

public class ReviewItem extends FeedItem {

    private UserItem user;
    private MovieItem movie;
    private String review;
    private int popScore;
    private int likes;

    public ReviewItem(){}

    public ReviewItem(UserItem user, MovieItem movieReviewed, String review, int popScore, int likes){
        this.user = user;
        this.movie = movieReviewed;
        this.review = review;
        this.popScore = popScore;
        this.likes = likes;
    }

    public UserItem getUser() {
        return user;
    }

    public void setUser(UserItem user) {
        this.user = user;
    }

    public MovieItem getMovie() {
        return movie;
    }

    public void setMovie(MovieItem movie) {
        this.movie = movie;
    }

    public String getReview() {
        return review;
    }

    public void setReview(String review) {
        this.review = review;
    }

    public int getPopScore() {
        return popScore;
    }

    public void setPopScore(int popScore) {
        this.popScore = popScore;
    }

    public int getLikes() {
        return likes;
    }

    public void setLikes(int likes) {
        this.likes = likes;
    }
}
