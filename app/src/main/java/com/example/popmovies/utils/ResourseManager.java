package com.example.popmovies.utils;

import android.content.Context;
import android.graphics.drawable.Drawable;

import com.example.popmovies.R;
import com.example.popmovies.model.ReviewItem;

public class ResourseManager {

    public static Drawable getPopScoreImage(ReviewItem.PopScore popScore, Context context){
        Drawable image;
        switch (popScore){
            case AWFUL:
                image = context.getResources().getDrawable(R.drawable.bleah);
                break;
            case MEH:
                image = context.getResources().getDrawable(R.drawable.meh);
                break;
            case GOOD:
                image = context.getResources().getDrawable(R.drawable.happy);
                break;
            case BEAUTIFUL:
                image = context.getResources().getDrawable(R.drawable.love);
                break;
            default:
                image = context.getResources().getDrawable(R.drawable.happy);
                break;
        }
        return image;
    }
}
