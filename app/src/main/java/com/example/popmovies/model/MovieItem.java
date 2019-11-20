package com.example.popmovies.model;

public class MovieItem {

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    private String title;

    public String getPosterUrl() {
        return posterUrl;
    }

    public void setPosterUrl(String posterUrl) {
        this.posterUrl = posterUrl;
    }

    private String posterUrl;

    public MovieItem(String title, String posterUrl){
        this.title = title;
        this.posterUrl = posterUrl;
    }


}
