package com.example.popmovies.model;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.Calendar;

public class UserItem {
    private int idUser;

    private String name, image, thumbnail, email;

    public UserItem(int idUser,String name, String image,String thumbnail) {

        this.idUser = idUser;
        this.name = name;
        this.image = image;
        this.thumbnail = thumbnail;
    }

    public UserItem(){}

    //region Getter

    public int getIdUser() { return idUser; }

    public String getName() { return name; }

    public String getImage() { return image; }

    public String getThumbnail() { return thumbnail; }

    public String getEmail() { return email; }

    //endregion

    //region Setters

    public void setIdUser(int idUser) { this.idUser = idUser; }

    public void setName(String name) { this.name = name; }

    public void setImage(String image) { this.image = image; }

    public void setThumbnail(String thumbnail) { this.thumbnail = thumbnail; }

    public void setEmail(String email) { this.email = email; }

    //endregion
}
