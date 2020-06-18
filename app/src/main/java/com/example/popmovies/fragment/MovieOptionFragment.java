package com.example.popmovies.fragment;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.popmovies.Interfaces.OnCancelListener;
import com.example.popmovies.R;
import com.example.popmovies.helper.PreferencesManager;
import com.example.popmovies.helper.SQLiteHandler;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.model.ReviewItem;
import com.example.popmovies.utils.App;
import com.example.popmovies.utils.ResourceManager;
import com.example.popmovies.utils.ServerManager;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Fragment containing the quick option menu for the movies
 */
public class MovieOptionFragment extends BottomSheetDialogFragment implements ReviewDialogFragment.NoticeDialogListener{

    private MovieItem movie;
    private SQLiteHandler db;
    private PreferencesManager pref;
    private ImageView watchListBtn, seenBtn;
    private View optionsLyt, progressBar;
    private OnCancelListener onCancelListener;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dialog_movie_option, container, false);
    }

    public MovieOptionFragment(MovieItem movieItem, Context context){
        this.movie = movieItem;
        db = new SQLiteHandler(context);
        pref = new PreferencesManager(context);
        onCancelListener = null;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        watchListBtn = view.findViewById(R.id.watchlistButton);
        seenBtn = view.findViewById(R.id.seenButton);

        optionsLyt = view.findViewById(R.id.optionsLyt);
        progressBar = view.findViewById(R.id.progress_loader);

        watchListBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                showProgressBar();

                if(movie.isInWatchList())
                    deleteMovieFromWatchlist();
                else
                    putMovieInWatchlist();
            }
        });

        watchListBtn.setImageDrawable(ResourceManager.getInWatchListImage(movie.isInWatchList()));

        if(movie.isInWatchList())
            ((TextView)view.findViewById(R.id.watchListTxt)).setText(getString(R.string.in_watchlist));
        else
            ((TextView)view.findViewById(R.id.watchListTxt)).setText(getString(R.string.add_to_watchlist));


        seenBtn.setImageDrawable(ResourceManager.getSeenImage(movie.isSeen()));

        if(movie.isSeen())
            ((TextView)view.findViewById(R.id.seenTxt)).setText(getString(R.string.seen));
        else
            ((TextView)view.findViewById(R.id.seenTxt)).setText(getString(R.string.not_seen));


        seenBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showProgressBar();
                if (!movie.isSeen()) {
                    if(pref.skipReview())
                        sendEmptyReview();
                    else
                        showReviewForm(null);
                }else
                    removeReview(pref.loggedUser());
            }
        });
    }

    /**
     * Delete the movie from the watchlist in the client and server db
     */
    private void deleteMovieFromWatchlist(){
        ServerManager.deleteFromWatchlist(movie.getId(), new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                movie.setInWatchList(false);
                db.removeFromWatchList(pref.loggedUser(), movie.getId());
                safeCloseDialog(getDialog());
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                hideProgressBar();
                App.showGeneralErrorMessage(null);
            }
        });
    }

    /**
     * Put the movie in watchlist in the client and server db
     */
    private void putMovieInWatchlist(){

        ServerManager.putInWatchlist(movie.getId(), new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                movie.setInWatchList(true);
                db.addMovie(movie);
                db.addMovieToWatchList(pref.loggedUser(), movie.getId());
                safeCloseDialog(getDialog());

            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                hideProgressBar();
                App.showGeneralErrorMessage(null);
            }
        });
    }

    /**
     * Show the review fragment
     * @param review
     */
    private void showReviewForm(ReviewItem review){
        ReviewDialogFragment reviewDialog;

        if(review != null)
            reviewDialog = new ReviewDialogFragment(review,false);
        else
            reviewDialog = new ReviewDialogFragment(null,false);

        reviewDialog.setListener(this);
        reviewDialog.show(getFragmentManager(),"ReviewDialog");
    }

    /**
     * Delete the review of the movie made by the user
     * @param userId
     */
    private void removeReview(final int userId){
        ServerManager.unSeen(movie.getId(), new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {

                if(db.isMovieSeen(pref.loggedUser(), movie.getId()))
                    db.removeReview(movie.getId(), userId);

                movie.setSeen(false);
                safeCloseDialog(getDialog());
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                hideProgressBar();
                App.showGeneralErrorMessage(null);

            }
        });
    }

    /**
     * Send a new review made by the user to the server
     * @param review
     * @param dialog
     */
    private void sendReview(final ReviewItem review, final ReviewDialogFragment dialog){

        try {
            ServerManager.setSeen(movie.getId(), review, new Response.Listener<JSONObject>() {
                @Override
                public void onResponse(JSONObject response) {

                    if(movie.isInWatchList()) {
                        movie.setInWatchList(false);
                        db.removeFromWatchList(pref.loggedUser(), movie.getId());
                    }

                    if(db.isMovieSeen(pref.loggedUser(), movie.getId()))
                        db.updateReview(review);
                    else
                        db.addReview(review);

                    movie.setSeen(true);
                    movie.setMyPopScore(review.getPopScore());

                    safeCloseDialog(dialog);
                    safeCloseDialog(getDialog());
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    hideProgressBar();
                    App.showGeneralErrorMessage(null);

                }
            });
        } catch (JSONException e) {
            e.printStackTrace();
            App.showGeneralErrorMessage(null);

        }
    }


    /**
     * Send an empty review to the server in order to check the movie as seen
     */
    private void sendEmptyReview(){

        ReviewDialogFragment emptyDialog = new ReviewDialogFragment(null,true);
        emptyDialog.show(getFragmentManager(),"ReviewDialog");

        if(!movie.isSeen() && movie.isInWatchList())
            deleteMovieFromWatchlist();

        ReviewItem myReview = new ReviewItem(db.getUserDetails(pref.loggedUser()), movie, "", ReviewItem.PopScore.NONE, 0);
        sendReview(myReview, emptyDialog);
    }

    /**
     * Callback for a click on the positive button in the reviewdialogfragment
     * @param dialog
     */
    @Override
    public void onDialogPositiveClick(DialogFragment dialog) {

        ReviewDialogFragment dialogFragment = (ReviewDialogFragment)dialog;

        if(!movie.isSeen() && movie.isInWatchList())
            deleteMovieFromWatchlist();

        ReviewItem myReview = new ReviewItem(db.getUserDetails(pref.loggedUser()),
                movie,
                ((EditText)dialog.getDialog().findViewById(R.id.reviewEdit)).getText().toString(),
                dialogFragment.getReview().getPopScore(),
                dialogFragment.getReview().getLikes());

        sendReview(myReview, dialogFragment);
    }

    /**
     * Callback for a click on the negative button in the reviewdialogfragment
     * @param dialog
     */
    @Override
    public void onDialogNegativeClick(DialogFragment dialog) {
        safeCloseDialog(dialog);
        hideProgressBar();
    }

    private void showProgressBar(){
        optionsLyt.setVisibility(View.GONE);
        progressBar.setVisibility(View.VISIBLE);
    }

    private void hideProgressBar(){
        optionsLyt.setVisibility(View.VISIBLE);
        progressBar.setVisibility(View.GONE);
    }

    /**
     * Close and cancel the dialog fragment passed
     * @param dialog
     */
    private void safeCloseDialog(DialogFragment dialog){
        if(dialog != null && dialog.getDialog() != null)
            dialog.getDialog().cancel();
    }

    /**
     * Cancel the dialog passed
     * @param dialog
     */
    private void safeCloseDialog(Dialog dialog){
        if(dialog != null)
            dialog.cancel();
    }

    public void setOnCancelListener(OnCancelListener listener) {
        onCancelListener = listener;
    }

    @Override
    public void onCancel(DialogInterface dialog) {
        super.onCancel(dialog);
        if (onCancelListener != null)
            onCancelListener.onCancel(dialog);
    }
}
