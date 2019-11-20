package com.example.popmovies.model;

import android.os.Parcel;
import android.os.Parcelable;

public class MovieItem implements Parcelable {

    private String title;
    private String posterUrl;

    public String getDirector() {
        return director;
    }

    public void setDirector(String director) {
        this.director = director;
    }

    private String director;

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
        title = in.readString();
        posterUrl = in.readString();
        director = in.readString();
    }



    public MovieItem(String title, String posterUrl, String director){
        this.title = title;
        this.posterUrl = posterUrl;
        this.director = director;
    }


    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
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
}
