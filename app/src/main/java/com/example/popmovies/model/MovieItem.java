package com.example.popmovies.model;

import android.os.Parcel;
import android.os.Parcelable;

public class MovieItem implements Parcelable {

    private String title;
    private String posterUrl;
    private int id;
    private String director;
    private byte[] poster;

    private int year, runtime;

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
}
