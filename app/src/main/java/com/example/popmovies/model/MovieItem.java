package com.example.popmovies.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.example.popmovies.R;
import com.example.popmovies.utils.App;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

/**
 * Model class for the movie item
 */
public class MovieItem implements Parcelable {

    /**
     * PopScore assigned by the current user
     */
    private ReviewItem.PopScore myPopScore;

    /**
     * Number of user who have watched this movie
     */
    private int seenN;

    /**
     * Number of user who have put this movie in their watchlist
     */
    private int inWatchListN;

    /**
     * Average PopScore of the movie
     */
    private double popScore = 0;

    /**
     * Flag indicating if the current user has watched the movie
     */
    private boolean seen;

    /**
     * Flag indicating if the movie is in the watchlist of the current user
     */
    private boolean inWatchList = false;

    private String id, title, director, plot, rated, posterUrl;
    private int year, runtime, metacritic, rottenTomatoes;
    private float imdbRating;

    /**
     * List of members in the cast of the movie
     */
    private ArrayList<CastItem> cast;

    protected  MovieItem(Parcel in){
        id = in.readString();
        title = in.readString();
        posterUrl = in.readString();
        director = in.readString();
    }

    public MovieItem(){}

    public MovieItem(String id, String title, String posterUrl, String director, String plot){
        this.id = id;
        this.title = title;
        this.posterUrl = posterUrl;
        this.director = director;
        this.plot = plot;
    }

    public MovieItem(String s, String test1, String posterUrl, String director1, Object plot){} //TODO da togliere?

    /**
     * Constructor which initialize the movie item by parsing a JsonObject
     * @param json
     * @throws JSONException
     */
    public MovieItem(JSONObject json) throws JSONException {
        this.id = json.has(App.getContext().getString(R.string.movieIdJsonKey)) ? json.getString(App.getContext().getString(R.string.movieIdJsonKey)) : "";
        this.title = json.has(App.getContext().getString(R.string.titleJsonKey)) ? json.getString(App.getContext().getString(R.string.titleJsonKey)) : "";
        this.director = json.has(App.getContext().getString(R.string.directorJsonKey)) ? json.getString(App.getContext().getString(R.string.directorJsonKey)) : "";
        this.year = json.has(App.getContext().getString(R.string.yearJsonKey)) ? Integer.parseInt(json.getString(App.getContext().getString(R.string.yearJsonKey))) : 0;
        this.runtime = json.has(App.getContext().getString(R.string.runtimeJsonKey))? Integer.parseInt(json.getString(App.getContext().getString(R.string.runtimeJsonKey))) : 0;
        this.plot = json.has(App.getContext().getString(R.string.plotJsonKey))? json.getString(App.getContext().getString(R.string.plotJsonKey)) : "";
        this.imdbRating = json.has(App.getContext().getString(R.string.imdbRatingJsonKey)) ? Float.parseFloat(json.getString(App.getContext().getString(R.string.imdbRatingJsonKey))) : 0;
        this.metacritic = json.has(App.getContext().getString(R.string.metacriticJsonKey)) ? Integer.parseInt(json.getString(App.getContext().getString(R.string.metacriticJsonKey))) : 0;
        this.rottenTomatoes = json.has(App.getContext().getString(R.string.rottenTomatoesJsonKey)) ? Integer.parseInt(json.getString(App.getContext().getString(R.string.rottenTomatoesJsonKey))) : 0;
        this.posterUrl = json.has(App.getContext().getString(R.string.posterUrlJsonKey)) ? json.getString(App.getContext().getString(R.string.posterUrlJsonKey)) : "";
        this.rated = json.has(App.getContext().getString(R.string.ratedJsonKey)) ? json.getString(App.getContext().getString(R.string.ratedJsonKey)) : "";
        this.popScore = json.has(App.getContext().getString(R.string.popScoreJsonKey)) ? json.getDouble(App.getContext().getString(R.string.popScoreJsonKey)) : 0;
        this.seen = json.has(App.getContext().getString(R.string.seenJsonKey)) ? json.getBoolean(App.getContext().getString(R.string.seenJsonKey)) : false;
        this.myPopScore = this.seen ? ReviewItem.PopScore.of(json.getInt(App.getContext().getString(R.string.myPopScoreJsonKey))) : ReviewItem.PopScore.NONE;
        this.inWatchList = json.has(App.getContext().getString(R.string.inWatchListJsonKey)) ? json.getBoolean(App.getContext().getString(R.string.inWatchListJsonKey)) : false;
        this.seenN = json.has(App.getContext().getString(R.string.seenNJsonKey)) ? json.getInt(App.getContext().getString(R.string.seenNJsonKey)) : 0;
        this.inWatchListN = json.has(App.getContext().getString(R.string.inWatchListNJsonKey)) ? json.getInt(App.getContext().getString(R.string.inWatchListNJsonKey)) : 0;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(id);
        parcel.writeString(title);
        parcel.writeString(posterUrl);
        parcel.writeString(director);
    }

    public static final Parcelable.Creator<MovieItem> CREATOR = new Parcelable.Creator<MovieItem>() {
        @Override
        public MovieItem createFromParcel(Parcel in) {
            return new MovieItem(in);
        }

        @Override
        public MovieItem[] newArray(int size) {
            return new MovieItem[size];
        }
    };

    //region Getter and Setter

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public int getRuntime() {
        return runtime;
    }

    public void setRuntime(int runtime) {
        this.runtime = runtime;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDirector() {
        return director;
    }

    public void setDirector(String director) {
        this.director = director;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public void setPosterUrl(String posterUrl) {
        this.posterUrl = posterUrl;
    }

    public String getRated() {
        return rated;
    }

    public void setRated(String rated) {
        this.rated = rated;
    }

    public int getMetacritic() {
        return metacritic;
    }

    public void setMetacritic(int metacritic) {
        this.metacritic = metacritic;
    }

    public double getDoublePopScore() {
        return popScore;
    }

    public ReviewItem.PopScore getPopScore(){
        return ReviewItem.PopScore.of((int)popScore);
    }

    public void setPopScore(double popScore) {
        this.popScore = popScore;
    }

    public String getPlot() {
        return plot;
    }

    public void setPlot(String plot) {
        this.plot = plot;
    }

    public boolean isSeen() {
        return seen;
    }

    public void setSeen(boolean seen) {
        this.seen = seen;
    }

    public boolean isInWatchList() {
        return inWatchList;
    }

    public void setInWatchList(boolean inWatchList) {
        this.inWatchList = inWatchList;
    }

    public float getImdbRating() {
        return imdbRating;
    }

    public void setImdbRating(float imdbRating) {
        this.imdbRating = imdbRating;
    }

    public int getRottenTomatoes() {
        return rottenTomatoes;
    }

    public void setRottenTomatoes(int rottenTomatoes) {
        this.rottenTomatoes = rottenTomatoes;
    }

    public ArrayList<CastItem> getCast() {
        return cast;
    }

    public void setCast(ArrayList<CastItem> cast) {
        this.cast = cast;
    }

    public ReviewItem.PopScore getMyPopScore() {
        return myPopScore;
    }

    public void setMyPopScore(ReviewItem.PopScore myPopScore) {
        this.myPopScore = myPopScore;
    }

    public int getSeenN() {
        return seenN;
    }

    public void setSeenN(int seenN) {
        this.seenN = seenN;
    }

    public int getInWatchListN() {
        return inWatchListN;
    }

    public void setInWatchListN(int inWatchListN) {
        this.inWatchListN = inWatchListN;
    }

    //endregion
}
