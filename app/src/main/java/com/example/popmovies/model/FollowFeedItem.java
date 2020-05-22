package com.example.popmovies.model;

import com.example.popmovies.R;
import com.example.popmovies.utils.App;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Model class for the Follow item in the feed
 */
public class FollowFeedItem extends FeedItem {

    /**
     * The user who started following
     */
    private UserItem userFollowing;

    /**
     * The user followed
     */
    private UserItem userFollowed;

    public FollowFeedItem(UserItem userFollowing, UserItem userFollowed){
        this.userFollowing = userFollowing;
        this.userFollowed = userFollowed;
    }

    /**
     * Return a FollowFeedItem parsed from a json object
     * @param json
     * @return
     * @throws JSONException
     */
    public static FollowFeedItem fromJsonFeed(JSONObject json) throws JSONException {
        UserItem follower = new UserItem(json);
        UserItem followed = new UserItem(json.getInt(App.getContext().getString(R.string.followedIdJsonKey)), json.getString(App.getContext().getString(R.string.followedNameJsonKey)), "");
        FollowFeedItem followFeedItem = new FollowFeedItem(follower,followed);
        followFeedItem.setDateFromJson(json);

        return followFeedItem;
    }

    //region Getter and Setter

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

    //endregion
}
