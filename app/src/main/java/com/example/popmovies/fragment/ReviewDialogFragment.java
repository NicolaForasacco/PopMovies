package com.example.popmovies.fragment;

import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.example.popmovies.R;
import com.example.popmovies.model.ReviewItem;

public class ReviewDialogFragment extends DialogFragment {

    private boolean isProgressBarShowingAtStart = false;
    private LinearLayout score1Btn, score2Btn, score3Btn, score4Btn;
    private float alpha = 0.4f;
    private ReviewItem review;
    private View progressBar, reviewLyt;

    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        // Get the layout inflater
        LayoutInflater inflater = requireActivity().getLayoutInflater();

        // Inflate and set the layout for the dialog
        // Pass null as the parent view because its going in the dialog layout
        View dialogView = inflater.inflate(R.layout.fragment_dialog_review, null);
        builder.setView(dialogView)
                // Add action buttons
                .setPositiveButton(getContext().getString(R.string.done), null)
                .setNegativeButton(getContext().getString(R.string.back), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        listener.onDialogNegativeClick(ReviewDialogFragment.this);
                    }
                }).setTitle(getContext().getString(R.string.reviewDialogTitle));


        final Dialog d = builder.create();

        d.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {

                Button button = ((AlertDialog) d).getButton(AlertDialog.BUTTON_POSITIVE);
                button.setOnClickListener(new View.OnClickListener() {

                    @Override
                    public void onClick(View view) {
                        listener.onDialogPositiveClick(ReviewDialogFragment.this);
                    }
                });

                if(isProgressBarShowingAtStart) {
                    ((AlertDialog) d).getButton(AlertDialog.BUTTON_POSITIVE).setVisibility(View.GONE);
                    ((AlertDialog) d).getButton(AlertDialog.BUTTON_NEGATIVE).setVisibility(View.GONE);
                }
            }
        });

        onViewCreated(dialogView, savedInstanceState);
        return d;
    }

    public ReviewDialogFragment(ReviewItem reviewItem, boolean isProgressBarShowingAtStart){

        this.review = (reviewItem != null) ? reviewItem : new ReviewItem();
        this.isProgressBarShowingAtStart = isProgressBarShowingAtStart;
    }

    public void setListener(NoticeDialogListener listener){
        this.listener = listener;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        reviewLyt = view.findViewById(R.id.reviewLyt);
        progressBar = view.findViewById(R.id.progress_loader);

        if(isProgressBarShowingAtStart)
            showProgressBar();

        score1Btn = view.findViewById(R.id.score1);
        score2Btn = view.findViewById(R.id.score2);
        score3Btn = view.findViewById(R.id.score3);
        score4Btn = view.findViewById(R.id.score4);

        score1Btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                review.setPopScore(ReviewItem.PopScore.AWFUL);
                setPopScoreAlpha(review.getPopScore());
            }
        });

        score2Btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                review.setPopScore(ReviewItem.PopScore.MEH);
                setPopScoreAlpha(review.getPopScore());
            }
        });

        score3Btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                review.setPopScore(ReviewItem.PopScore.GOOD);
                setPopScoreAlpha(review.getPopScore());
            }
        });

        score4Btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                review.setPopScore(ReviewItem.PopScore.BEAUTIFUL);
                setPopScoreAlpha(review.getPopScore());
            }
        });

        if(review != null) {
            setPopScoreAlpha(review.getPopScore());
            ((EditText) view.findViewById(R.id.reviewEdit)).setText(review.getReview());
        }
    }

    private void setPopScoreAlpha(ReviewItem.PopScore score){
        switch (score){
            case AWFUL:
                score1Btn.setAlpha(1);
                score2Btn.setAlpha(alpha);
                score3Btn.setAlpha(alpha);
                score4Btn.setAlpha(alpha);
                break;
            case MEH:
                score1Btn.setAlpha(alpha);
                score2Btn.setAlpha(1f);
                score3Btn.setAlpha(alpha);
                score4Btn.setAlpha(alpha);
                break;
            case GOOD:
                score1Btn.setAlpha(alpha);
                score2Btn.setAlpha(alpha);
                score3Btn.setAlpha(1f);
                score4Btn.setAlpha(alpha);
                break;
            case BEAUTIFUL:
                score1Btn.setAlpha(alpha);
                score2Btn.setAlpha(alpha);
                score3Btn.setAlpha(alpha);
                score4Btn.setAlpha(1f);
                break;
            default:
                score1Btn.setAlpha(alpha);
                score2Btn.setAlpha(alpha);
                score3Btn.setAlpha(alpha);
                score4Btn.setAlpha(alpha);
                break;
        }
        return;
    }

    public ReviewItem getReview(){
        return review;
    }

    /* The activity that creates an instance of this dialog fragment must
     * implement this interface in order to receive event callbacks.
     * Each method passes the DialogFragment in case the host needs to query it. */
    public interface NoticeDialogListener {
        public void onDialogPositiveClick(DialogFragment dialog);
        public void onDialogNegativeClick(DialogFragment dialog);
    }

    // Use this instance of the interface to deliver action events
    NoticeDialogListener listener;

    public void showProgressBar(){
        reviewLyt.setVisibility(View.GONE);
        progressBar.setVisibility(View.VISIBLE);

        AlertDialog dialog = (AlertDialog) getDialog();

        if(dialog != null) {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setVisibility(View.GONE);
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setVisibility(View.GONE);
        }
    }

    public void hideProgressBar(){
        reviewLyt.setVisibility(View.VISIBLE);
        progressBar.setVisibility(View.GONE);

        AlertDialog dialog = (AlertDialog) getDialog();

        if(dialog != null) {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setVisibility(View.VISIBLE);
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setVisibility(View.VISIBLE);
        }
    }
}
