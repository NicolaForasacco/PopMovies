package com.example.popmovies.model;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Base64;

import com.example.popmovies.R;
import com.example.popmovies.utils.App;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Model class for the user item
 */
public class UserItem implements Parcelable {

    private int idUser;
    private String name, email, imageUrl = "", bio = "", firebase = "";

    /**
     * Number of followers of the user
     */
    private int followerN;

    /**
     * Number of users followed by the user
     */
    private int followedN;

    /**
     * Number of movies seen by the user
     */
    private int seenN;

    /**
     * Number of movies put in watchlist by the user
     */
    private int inWatchListN;

    private byte[] image;

    /**
     * Flag indicating if the logged user is following this user
     */
    private boolean following;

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

    /**
     * Constructor which initialize the user item by parsing a JsonObject
     * @param json
     * @throws JSONException
     */
    public UserItem(JSONObject json) throws JSONException {
        this.idUser = json.getInt(App.getContext().getString(R.string.userIdJsonKey));
        this.name = json.getString(App.getContext().getString(R.string.nameJsonKey));
        this.imageUrl = json.getString(App.getContext().getString(R.string.avatarJsonKey));
        this.email = json.has(App.getContext().getString(R.string.emailJsonKey)) ? json.getString(App.getContext().getString(R.string.emailJsonKey)) : "";
        this.bio = json.has(App.getContext().getString(R.string.bioJsonKey)) ? json.getString(App.getContext().getString(R.string.bioJsonKey)): "";
        this.followerN = json.has(App.getContext().getString(R.string.followerNJsonKey)) ? json.getInt(App.getContext().getString(R.string.followerNJsonKey)) : 0;
        this.followedN = json.has(App.getContext().getString(R.string.followedNJsonKey)) ? json.getInt(App.getContext().getString(R.string.followedNJsonKey)) : 0;
        this.following = json.has(App.getContext().getString(R.string.followJsonKey)) ? json.getBoolean(App.getContext().getString(R.string.followJsonKey)) : false;
        this.seenN = json.has(App.getContext().getString(R.string.seenNJsonKey)) ? json.getInt(App.getContext().getString(R.string.seenNJsonKey)) : 0;
        this.inWatchListN = json.has(App.getContext().getString(R.string.inWatchListNJsonKey)) ? json.getInt(App.getContext().getString(R.string.inWatchListNJsonKey)) : 0;
     }

    public UserItem(){}

    /**
     * Create a JsonObject from the item properties
     * @return
     * @throws JSONException
     */
    public JSONObject toJson() throws JSONException {
        JSONObject json = new JSONObject();
        json.put(App.getContext().getString(R.string.userIdJsonKey), idUser);
        json.put(App.getContext().getString(R.string.nameJsonKey), name);
        json.put(App.getContext().getString(R.string.emailJsonKey), email);
        json.put(App.getContext().getString(R.string.bioJsonKey), bio);
        json.put(App.getContext().getString(R.string.firebaseJsonKey), firebase);

        if (image != null)
            json.put(App.getContext().getString(R.string.avatarJsonKey), Base64.encodeToString(image, Base64.DEFAULT));

        return json;
    }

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

    //region Getter and Setter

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

    public String getHeaderValue(int i) {
        throw new UnsupportedOperationException();
    }

    public String getHeaderName(int i) {
        throw new UnsupportedOperationException();
    }

    public int headersNumber() {
        throw new UnsupportedOperationException();
    }

    public int getFollowerN() {
        return followerN;
    }

    public void setFollowerN(int followerN) {
        this.followerN = followerN;
    }

    public int getFollowedN() {
        return followedN;
    }

    public void setFollowedN(int followedN) {
        this.followedN = followedN;
    }

    public boolean isFollowing() {
        return following;
    }

    public void setFollowing(boolean following) {
        this.following = following;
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

    public void setFirebaseToken(String token) {
        this.firebase = token;
    }

    //endregion
}
