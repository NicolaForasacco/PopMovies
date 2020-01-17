package com.example.popmovies.utils;

import android.content.Context;
import android.graphics.drawable.Drawable;

import com.example.popmovies.R;

public class ResourseManager {

    public static Drawable getPopScoreImage(int popScore, Context context){
        Drawable image;
        switch (popScore){
            case 1:
                image = context.getResources().getDrawable(R.drawable.bleah);
                break;
            case 2:
                image = context.getResources().getDrawable(R.drawable.meh);
                break;
            case 3:
                image = context.getResources().getDrawable(R.drawable.happy);
                break;
            case 4:
                image = context.getResources().getDrawable(R.drawable.love);
                break;
            default:
                image = context.getResources().getDrawable(R.drawable.happy);
                break;
        }
        return image;
    }
}
