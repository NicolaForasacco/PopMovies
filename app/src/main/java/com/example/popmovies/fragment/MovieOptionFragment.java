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
import com.example.popmovies.R;
import com.example.popmovies.helper.PreferencesManager;
import com.example.popmovies.helper.SQLiteHandler;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.model.ReviewItem;
import com.example.popmovies.utils.App;
import com.example.popmovies.utils.ServerManager;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import org.json.JSONException;
import org.json.JSONObject;

public class MovieOptionFragment extends BottomSheetDialogFragment implements ReviewDialogFragment.NoticeDialogListener{

    private MovieItem movie;
    private SQLiteHandler db;
    private PreferencesManager pref;
    private ImageView watchListBtn, seenBtn;
    private View optionsLyt, progressBar;

    /*@Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        // Get the layout inflater
        LayoutInflater inflater = requireActivity().getLayoutInflater();

        // Inflate and set the layout for the dialog
        // Pass null as the parent view because its going in the dialog layout
        View dialogView = inflater.inflate(R.layout.fragment_dialog_movie_option, null);
        builder.setView(dialogView).setNegativeButton(getContext().getString(R.string.back), new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int id) {
                dialog.cancel();
            }
        });

        Dialog d = builder.create();
        onViewCreated(dialogView, savedInstanceState);
        return d;
    }*/

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dialog_movie_option, container, false);
    }

    public MovieOptionFragment(MovieItem movieItem, Context context){
        this.movie = movieItem;
        db = new SQLiteHandler(context);
        pref = new PreferencesManager(context);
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

        if(movie.isInWatchList()) {
            watchListBtn.setImageDrawable(getResources().getDrawable(R.drawable.ic_watchlist_add_colored_24dp));
            ((TextView)view.findViewById(R.id.watchListTxt)).setText(getString(R.string.in_watchlist));
        }else {
            watchListBtn.setImageDrawable(getResources().getDrawable(R.drawable.ic_watchlist_add_black_24dp));
            ((TextView)view.findViewById(R.id.watchListTxt)).setText(getString(R.string.add_to_watchlist));
        }

        if(movie.isSeen()) {
            ((TextView)view.findViewById(R.id.seenTxt)).setText(getString(R.string.seen));
            seenBtn.setImageDrawable(getResources().getDrawable(R.drawable.ic_seen_colored_24dp));
        }else {
            ((TextView)view.findViewById(R.id.seenTxt)).setText(getString(R.string.not_seen));
            seenBtn.setImageDrawable(getResources().getDrawable(R.drawable.ic_not_seen_black_24dp));
        }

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
                Toast.makeText(App.getContext(), "Error with the request", Toast.LENGTH_LONG);
            }
        });
    }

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
                Toast.makeText(App.getContext(), "Error with the request", Toast.LENGTH_LONG);
            }
        });
    }

    private void showReviewForm(ReviewItem review){
        ReviewDialogFragment reviewDialog;

        if(review != null)
            reviewDialog = new ReviewDialogFragment(review,false);
        else
            reviewDialog = new ReviewDialogFragment(null,false);

        reviewDialog.setListener(this);
        reviewDialog.show(getFragmentManager(),"ReviewDialog");
    }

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
                Toast.makeText(App.getContext(), "Something went wrong", Toast.LENGTH_LONG);
            }
        });
    }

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

                    safeCloseDialog(dialog);
                    safeCloseDialog(getDialog());
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    hideProgressBar();
                    Toast.makeText(App.getContext(), "Error with the request", Toast.LENGTH_LONG);
                }
            });
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(App.getContext(), "Error with the json", Toast.LENGTH_LONG);
        }
    }


    private void sendEmptyReview(){

        ReviewDialogFragment emptyDialog = new ReviewDialogFragment(null,true);
        emptyDialog.show(getFragmentManager(),"ReviewDialog");

        if(!movie.isSeen() && movie.isInWatchList())
            deleteMovieFromWatchlist();

        ReviewItem myReview = new ReviewItem(db.getUserDetails(pref.loggedUser()), movie, "", ReviewItem.PopScore.NONE, 0);
        sendReview(myReview, emptyDialog);
    }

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

    private void safeCloseDialog(DialogFragment dialog){
        if(dialog != null && dialog.getDialog() != null)
            dialog.getDialog().cancel();
    }

    private void safeCloseDialog(Dialog dialog){
        if(dialog != null)
            dialog.cancel();
    }
}
