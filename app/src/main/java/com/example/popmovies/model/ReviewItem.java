package com.example.popmovies.model;

import org.json.JSONException;
import org.json.JSONObject;

public class ReviewItem extends FeedItem {



    public enum PopScore{
        NONE(0), AWFUL(1), MEH(2), GOOD(3), BEAUTIFUL(4);

        private final int id;
        
        PopScore(int id){
            this.id = id;
        }

        public static PopScore of(int id) {
            for (PopScore e : values()) {
                if (id == e.id) {
                    return e;
                }
            }
            return null;
        }

        public int getId(){
            return id;
        }
    }

    private UserItem user;
    private MovieItem movie;
    private String review;
    private PopScore popScore = PopScore.NONE;
    private int likes = 0;
    private boolean myLike = false;

    public ReviewItem(){}

    public ReviewItem(UserItem user, MovieItem movieReviewed, String review, PopScore popScore, int likes){
        this.user = user;
        this.movie = movieReviewed;
        this.review = review;
        this.popScore = popScore;
        this.likes = likes;
    }

    public JSONObject toJson() throws JSONException {
        JSONObject json = new JSONObject();
        json.put("score", this.popScore.getId());
        json.put("review", this.review);
        json.put("user", this.user.getIdUser());
        json.put("movie", this.movie.getId());
        json.put("likes", this.likes);
        json.put("myLike", this.myLike);
        return json;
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

    public PopScore getPopScore() {
        return popScore;
    }

    public void setPopScore(PopScore popScore) {
        this.popScore = popScore;
    }

    public int getLikes() {
        return likes;
    }

    public void setLikes(int likes) {
        this.likes = likes;
    }

    public boolean isMyLike() {
        return myLike;
    }

    public void setMyLike(boolean myLike) {
        this.myLike = myLike;
    }
}
