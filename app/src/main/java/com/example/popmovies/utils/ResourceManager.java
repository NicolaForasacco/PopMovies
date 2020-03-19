package com.example.popmovies.utils;

import android.content.Context;
import android.graphics.drawable.Drawable;

import com.example.popmovies.R;
import com.example.popmovies.model.ReviewItem;

public class ResourceManager {

    public static Drawable getPopScoreImage(ReviewItem.PopScore popScore){
        Drawable image;
        switch (popScore){
            case AWFUL:
                image = App.getContext().getResources().getDrawable(R.drawable.bleah);
                break;
            case MEH:
                image = App.getContext().getResources().getDrawable(R.drawable.meh);
                break;
            case GOOD:
                image = App.getContext().getResources().getDrawable(R.drawable.happy);
                break;
            case BEAUTIFUL:
                image = App.getContext().getResources().getDrawable(R.drawable.love);
                break;
            case NONE: default:
                image = App.getContext().getResources().getDrawable(R.drawable.ic_seen_colored_24dp);
                break;
        }
        return image;
    }
}
