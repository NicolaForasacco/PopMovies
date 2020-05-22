package com.example.popmovies.utils;

import android.graphics.drawable.Drawable;

import com.example.popmovies.R;
import com.example.popmovies.model.ReviewItem;

/**
 * Helper class for different app resources
 */
public class ResourceManager {

    /**
     * Get the correct popscore icon drawable related to the popScore passed
     * @param popScore
     * @return
     */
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

    /**
     * Get the correct movie seen icon drawable according to the seen state of the movie
     * @param seen
     * @return
     */
    public static Drawable getSeenImage(boolean seen){
        int id = (seen) ? R.drawable.ic_seen_colored_24dp : R.drawable.ic_not_seen_black_24dp;
        return App.getContext().getResources().getDrawable(id);
    }

    /**
     * Get the correct movie in watchlist icon drawable according to the watchlist state of the movie
     * @param inWatchList
     * @return
     */
    public static Drawable getInWatchListImage(boolean inWatchList){
        int id = (inWatchList)? R.drawable.ic_watchlist_add_colored_24dp : R.drawable.ic_watchlist_add_black_24dp;
        return App.getContext().getResources().getDrawable(id);
    }

    /**
     * Get the like drawble according to the like state
     * @param like
     * @return
     */
    public static  Drawable getLikeThumb(boolean like){
        int id = (like) ? R.drawable.ic_thumb_up_colored_24dp : R.drawable.ic_thumb_up_black_24dp;
        return App.getContext().getResources().getDrawable(id);
    }
}
