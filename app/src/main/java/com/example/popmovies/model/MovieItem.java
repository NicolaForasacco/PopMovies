package com.example.popmovies.model;

import android.os.Parcel;
import android.os.Parcelable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class MovieItem implements Parcelable {

    private ReviewItem.PopScore myPopScore;
    private int year, runtime, metacritic, rottenTomatoes;
    private ReviewItem.PopScore popScore = ReviewItem.PopScore.NONE;
    private String id, title, director, plot, rated, posterUrl;
    private float imdbRating;

    private byte[] poster;

    private boolean seen, inWatchList = false;

    private ArrayList<CastItem> cast;

    protected  MovieItem(Parcel in){
        id = in.readString();
        title = in.readString();
        posterUrl = in.readString();
        director = in.readString();
    }

    public MovieItem(String id, String title, String posterUrl, String director, String plot){
        this.id = id;
        this.title = title;
        this.posterUrl = posterUrl;
        this.director = director;
        this.plot = plot;
    }

    public MovieItem(String s, String test1, String posterUrl, String director1, Object plot){}

    public MovieItem(JSONObject json) throws JSONException {
        this.id = json.getString("id");
        this.title = json.getString("title");
        this.director = json.getString("director");
        this.year = Integer.parseInt(json.getString("year"));
        this.runtime = Integer.parseInt(json.getString("runtime"));
        this.plot = json.getString("plot");
        this.imdbRating = Float.parseFloat(json.getString("imdbRating"));
        this.metacritic = Integer.parseInt(json.getString("metacritic"));
        this.rottenTomatoes = Integer.parseInt(json.getString("rottenTomatoes"));
        this.posterUrl = json.getString("posterImg");
        this.rated = json.getString("rated");
        this.popScore = ReviewItem.PopScore.of(json.getInt("popScoreImg"));
        this.seen = json.getBoolean("seen");
        this.myPopScore = this.seen ? ReviewItem.PopScore.of(json.getInt("myPopScore")) : ReviewItem.PopScore.NONE;
        this.inWatchList = json.getBoolean("inWatchlist");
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

    public byte[] getPoster() {
        return poster;
    }

    public void setPoster(byte[] poster) {
        this.poster = poster;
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

    public ReviewItem.PopScore getPopScore() {
        return popScore;
    }

    public void setPopScore(ReviewItem.PopScore popScore) {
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
}
