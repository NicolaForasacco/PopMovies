package com.example.popmovies.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.android.volley.toolbox.ByteArrayPool;
import com.example.popmovies.R;
import com.example.popmovies.utils.App;
import com.example.popmovies.utils.DbBitmapUtility;

import org.json.JSONException;
import org.json.JSONObject;

public class UserItem implements Parcelable {

    private int idUser;

    private String name;
    private String email;
    private String imageUrl = "";
    private String bio = "";
    private byte[] image;

    public UserItem(int idUser, String name, String imageUrl) {

        this.idUser = idUser;
        this.imageUrl = imageUrl;
        this.name = name;
    }

    protected UserItem(Parcel in){
        this.idUser = in.readInt();
        this.name = in.readString();
        this.imageUrl = in.readString();
        this.email = in.readString();
        this.bio = in.readString();
    }


    public UserItem(JSONObject json) throws JSONException {
        this.idUser = json.getInt(App.getContext().getString(R.string.userIdJsonKey));
        this.name = json.getString(App.getContext().getString(R.string.nameJsonKey));
        this.imageUrl = json.getString(App.getContext().getString(R.string.avatarJsonKey));
        this.email = json.has(App.getContext().getString(R.string.emailJsonKey)) ? json.getString(App.getContext().getString(R.string.emailJsonKey)) : "";
        this.bio = json.has(App.getContext().getString(R.string.bioJsonKey)) ? json.getString(App.getContext().getString(R.string.bioJsonKey)): "";
    }

    public UserItem(){}

    public JSONObject toJson() throws JSONException {
        JSONObject json = new JSONObject();
        json.put(App.getContext().getString(R.string.userIdJsonKey), idUser);
        json.put(App.getContext().getString(R.string.nameJsonKey), name);
        json.put(App.getContext().getString(R.string.emailJsonKey), email);
        json.put(App.getContext().getString(R.string.bioJsonKey), bio);
        return json;
    }

    //region Getter

    public int getIdUser() { return idUser; }

    public String getName() { return name; }

    public byte[] getImage() { return image; }

    public String getEmail() { return email; }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getBio() {
        return bio;
    }

    //endregion

    //region Setters

    public void setIdUser(int idUser) { this.idUser = idUser; }

    public void setName(String name) { this.name = name; }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public void setImage(byte[] image) { this.image = image; }

    public void setEmail(String email) { this.email = email; }

    public void setBio(String bio) {
        this.bio = bio;
    }

    //endregion

    @Override
    public int describeContents() {
        return 0;
    }
    @Override
    public void writeToParcel(Parcel parcel, int i) {

        parcel.writeInt(idUser);
        parcel.writeString(name);
        parcel.writeString(imageUrl);
        parcel.writeString(email);
        parcel.writeString(bio);
    }

    public static final Parcelable.Creator<UserItem> CREATOR = new Parcelable.Creator<UserItem>() {
        @Override
        public UserItem createFromParcel(Parcel in) {
            return new UserItem(in);
        }

        @Override
        public UserItem[] newArray(int size) {
            return new UserItem[size];
        }
    };

    public String getHeaderValue(int i) {
        throw new UnsupportedOperationException();
    }

    public String getHeaderName(int i) {
        throw new UnsupportedOperationException();
    }

    public int headersNumber() {
        throw new UnsupportedOperationException();
    }
}
