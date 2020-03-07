package com.example.popmovies.model;

import com.example.popmovies.R;
import com.example.popmovies.utils.App;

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
        UserItem follower = new UserItem(json);
        UserItem followed = new UserItem(json.getInt(App.getContext().getString(R.string.followedIdJsonKey)), json.getString(App.getContext().getString(R.string.followedNameJsonKey)), "");
        FollowFeedItem followFeedItem = new FollowFeedItem(follower,followed);
        followFeedItem.setDateFromJson(json);

        return followFeedItem;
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
