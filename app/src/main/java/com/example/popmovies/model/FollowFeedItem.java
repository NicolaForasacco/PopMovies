package com.example.popmovies.model;

public class FollowFeedItem extends FeedItem {
    private UserItem userFollowing;
    private UserItem userFollowed;

    public FollowFeedItem(UserItem userFollowing, UserItem userFollowed){
        this.userFollowing = userFollowing;
        this.userFollowed = userFollowed;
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
