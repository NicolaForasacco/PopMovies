package com.example.popmovies.utils;

import android.graphics.drawable.Drawable;

import com.example.popmovies.R;
import com.example.popmovies.model.ReviewItem;

public class ResourceManager {

    public static Drawable getPopScoreImage(ReviewItem.PopScore popScore){
        int id;
        switch (popScore){
            case AWFUL:
                id = R.drawable.bleah;
                break;
            case MEH:
                id = R.drawable.meh;
                break;
            case GOOD:
                id = R.drawable.happy;
                break;
            case BEAUTIFUL:
                id = R.drawable.love;
                break;
            case NONE: default:
                id = R.drawable.ic_seen_colored_24dp;
                break;
        }
        return App.getContext().getResources().getDrawable(id);
    }

    public static Drawable getSeenImage(boolean seen){
        int id = (seen) ? R.drawable.ic_seen_colored_24dp : R.drawable.ic_not_seen_black_24dp;
        return App.getContext().getResources().getDrawable(id);
    }

    public static Drawable getInWatchListImage(boolean inWatchList){
        int id = (inWatchList)? R.drawable.ic_watchlist_add_colored_24dp : R.drawable.ic_watchlist_add_black_24dp;
        return App.getContext().getResources().getDrawable(id);
    }

    public static  Drawable getLikeThumb(boolean like){
        int id = (like) ? R.drawable.ic_thumb_up_colored_24dp : R.drawable.ic_thumb_up_black_24dp;
        return App.getContext().getResources().getDrawable(id);
    }
}
