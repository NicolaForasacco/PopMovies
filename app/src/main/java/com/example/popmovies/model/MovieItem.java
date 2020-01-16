package com.example.popmovies.model;

import android.os.Parcel;
import android.os.Parcelable;

public class MovieItem implements Parcelable {

    private int id;
    private String title;
    private int year, runtime;
    private String director;
    private String rated;
    private float imdbRating;
    private int metacritic;
    private int rottenTomatoes;
    private int popScore;
    private String plot;

    private String posterUrl;
    private byte[] poster;

    private boolean seen;
    private int myPopScore;
    private String myReview;
    private boolean inWatchList = false;

           /* // le due review visibili da subito, la migliore e la peggiore
            "bestReview": {
        "userId": 0,
                "name": "Mario Rossi",
                "avatar": null,
                "popScore": 4,
                "text": "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Mauris bibendum tellus lectus, vel varius est venenatis eget. Mauris nulla odio, sagittis quis lobortis quis, laoreet eu metus. Phasellus et tellus tristique, malesuada tortor ut, finibus lectus.",
                "likes": 420
    },
            "worstReview": {
        "userId": 1,
                "name": "Marco Togni",
                "avatar": null,
                "popScore": 1,
                "text": "That film is absolute shit",
                "likes": 0
    }*/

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

    public int getId() {
        return id;
    }

    public void setId(int id) {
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

    protected  MovieItem(Parcel in){
        id = in.readInt();
        title = in.readString();
        posterUrl = in.readString();
        director = in.readString();
    }

    public MovieItem(int id, String title, String posterUrl, String director){
        this.id = id;
        this.title = title;
        this.posterUrl = posterUrl;
        this.director = director;
    }

    public MovieItem(){}

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(id);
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

    public int getPopScore() {
        return popScore;
    }

    public void setPopScore(int popScore) {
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

    public int getMyPopScore() {
        return myPopScore;
    }

    public void setMyPopScore(int myPopScore) {
        this.myPopScore = myPopScore;
    }

    public String getMyReview() {
        return myReview;
    }

    public void setMyReview(String myReview) {
        this.myReview = myReview;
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
}
