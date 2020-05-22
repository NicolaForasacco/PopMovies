package com.example.popmovies.model;

import com.example.popmovies.R;
import com.example.popmovies.utils.App;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Model class for the review item
 */
public class ReviewItem extends FeedItem {

    /**
     * Enumeration of all the possible PopScores
     */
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

    /**
     * The user who submitted the review
     */
    private UserItem user;

    /**
     * The movie to whom the review refer
     */
    private MovieItem movie;

    /**
     * The text of the review
     */
    private String review;

    /**
     * The popScore assigned by the user. Default = NONE
     */
    private PopScore popScore = PopScore.NONE;

    private int likes = 0;

    /**
     * Flag indicating if the current user liked this review
     */
    private boolean myLike = false;

    public ReviewItem(){}

    public ReviewItem(UserItem user, MovieItem movieReviewed, String review, PopScore popScore, int likes){
        this.user = user;
        this.movie = movieReviewed;
        this.review = review;
        this.popScore = popScore;
        this.likes = likes;
    }

    /**
     * Set the details of the review by parsing a JsonObject
     * @param json
     * @throws JSONException
     */
    public void setReviewDataFromJson(JSONObject json) throws JSONException{
        this.review = json.getString(App.getContext().getString(R.string.reviewJsonKey));
        this.popScore = PopScore.of(json.getInt(App.getContext().getString(R.string.popScoreJsonKey)));
        this.likes = json.getInt(App.getContext().getString(R.string.likesJsonKey));
        this.myLike = json.getBoolean(App.getContext().getString(R.string.myLikeJsonKey));
    }

    /**
     * Create a ReviewItem by parsing a JsonObject
     * @param json
     * @return
     * @throws JSONException
     */
    public static ReviewItem fromJsonFeed(JSONObject json) throws JSONException {

        UserItem user = new UserItem(json);
        MovieItem movie = new MovieItem(json);

        ReviewItem review = new ReviewItem();
        review.setUser(user);
        review.setMovie(movie);
        review.setReviewDataFromJson(json);
        review.setDateFromJson(json);

        return review;
    }

    /**
     * Create a JsonObject from the item properties
     * @return
     * @throws JSONException
     */
    public JSONObject toJson() throws JSONException {
        JSONObject json = new JSONObject();
        json.put(App.getContext().getString(R.string.popScoreJsonKey), this.popScore.getId());
        json.put(App.getContext().getString(R.string.reviewJsonKey), this.review);
        json.put(App.getContext().getString(R.string.userIdJsonKey), this.user.getIdUser());
        json.put(App.getContext().getString(R.string.movieIdJsonKey), this.movie.getId());
        json.put(App.getContext().getString(R.string.likesJsonKey), this.likes);
        json.put(App.getContext().getString(R.string.myLikeJsonKey), this.myLike);
        return json;
    }

    //region Getter and Setter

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

    //endregion
}
