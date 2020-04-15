package com.example.popmovies.utils;

import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.Toast;

import com.example.popmovies.R;
import com.example.popmovies.activity.MovieActivity;
import com.example.popmovies.activity.ReviewsActivity;
import com.example.popmovies.activity.UserActivity;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.model.UserItem;
import com.google.android.material.snackbar.Snackbar;

import static android.content.Intent.FLAG_ACTIVITY_NEW_TASK;

public class App extends Application {
    private static App mInstance;

    public static App getInstance() {
        return mInstance;
    }

    public static Context getContext(){
        return mInstance;
    }

    @Override
    public void onCreate() {
        mInstance = this;
        super.onCreate();
    }

    public static void openUserActivity(UserItem user){
        Intent intent = new Intent(mInstance, UserActivity.class);
        intent.setFlags(FLAG_ACTIVITY_NEW_TASK);
        intent.putExtra(mInstance.getString(R.string.user), user);
        mInstance.startActivity(intent);
    }

    public static void openMovieActivity(MovieItem movie){
        Intent intent = new Intent(mInstance, MovieActivity.class);
        intent.setFlags(FLAG_ACTIVITY_NEW_TASK);
        intent.putExtra(mInstance.getString(R.string.movie), movie);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        mInstance.startActivity(intent);
    }

    public static void openReviewsActivity(MovieItem movieItem){
        Intent intent = new Intent(mInstance, ReviewsActivity.class);
        intent.setFlags(FLAG_ACTIVITY_NEW_TASK);
        intent.putExtra(mInstance.getString(R.string.movie), movieItem);
        mInstance.startActivity(intent);
    }

    public static void showGeneralErrorMessage(View parentView){

        if(parentView != null){
            try {
                Snackbar mySnackbar = Snackbar.make(parentView, getContext().getString(R.string.general_error_msg), Snackbar.LENGTH_LONG);
                mySnackbar.show();

            }catch (Exception e){
                //android non ha trovato un coordinatorlayout tra i parenti della view passata quindi non può mostrare una snackbar
                Toast.makeText(getContext(), getContext().getString(R.string.general_error_msg), Toast.LENGTH_LONG).show();
            }
        }else
            Toast.makeText(getContext(), getContext().getString(R.string.general_error_msg), Toast.LENGTH_LONG).show();
    }
}
