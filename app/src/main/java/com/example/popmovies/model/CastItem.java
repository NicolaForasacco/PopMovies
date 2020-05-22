package com.example.popmovies.model;

import com.example.popmovies.R;
import com.example.popmovies.utils.App;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Item class referring to a member of the cast of a movie
 */
public class CastItem {

    /**
     * The name of the member
     */
    private String name;

    /**
     * The image url of the member photo
     */
    private String imgUrl;

    public CastItem(String name, String imgUrl){
        this.name = name;
        this.imgUrl = imgUrl;
    }

    public CastItem(JSONObject json) throws JSONException {
        this.name = json.getString(App.getContext().getString(R.string.nameJsonKey));
        this.imgUrl = json.getString(App.getContext().getString(R.string.avatarJsonKey));
    }

    //region Getter and Setter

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

    //endregion
}
