package com.example.popmovies.model;

import com.example.popmovies.R;
import com.example.popmovies.utils.App;

import org.json.JSONException;
import org.json.JSONObject;

public class CastItem {
    private String name;
    private String imgUrl;

    public CastItem(String name, String imgUrl){
        this.name = name;
        this.imgUrl = imgUrl;
    }

    public CastItem(JSONObject json) throws JSONException {
        this.name = json.getString(App.getContext().getString(R.string.nameJsonKey));
        this.imgUrl = json.getString(App.getContext().getString(R.string.avatarJsonKey));
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getImgUrl() {
        return imgUrl;
    }

    public void setImgUrl(String imgUrl) {
        this.imgUrl = imgUrl;
    }
}
