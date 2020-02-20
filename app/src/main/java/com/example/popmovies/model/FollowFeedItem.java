package com.example.popmovies.model;

import org.json.JSONException;
import org.json.JSONObject;

public class FollowFeedItem extends FeedItem {
    private UserItem userFollowing;
    private UserItem userFollowed;

    public FollowFeedItem(UserItem userFollowing, UserItem userFollowed){
        this.userFollowing = userFollowing;
        this.userFollowed = userFollowed;
    }

    public static FollowFeedItem fromJsonFeed(JSONObject json) throws JSONException {
        UserItem follower = new UserItem(json.getInt("userId"), json.getString("name"), json.getString("avatar"), null);
        UserItem followed = new UserItem(json.getInt("followedId"), json.getString("followedName"), "", null);
        return new FollowFeedItem(follower, followed);
    }

    public UserItem getUserFollowing() {
        return userFollowing;
    }

    public void setUserFollowing(UserItem userFollowing) {
        this.userFollowing = userFollowing;
    }

    public UserItem getUserFollowed() {
        return userFollowed;
    }

    public void setUserFollowed(UserItem userFollowed) {
        this.userFollowed = userFollowed;
    }
}
