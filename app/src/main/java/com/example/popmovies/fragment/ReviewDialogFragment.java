package com.example.popmovies.fragment;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.example.popmovies.R;

public class ReviewDialogFragment extends DialogFragment {

    private LinearLayout score1Btn;
    private LinearLayout score2Btn;
    private LinearLayout score3Btn;
    private LinearLayout score4Btn;
    private int popScore = 0;

    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        // Get the layout inflater
        LayoutInflater inflater = requireActivity().getLayoutInflater();

        // Inflate and set the layout for the dialog
        // Pass null as the parent view because its going in the dialog layout
        View dialogView = inflater.inflate(R.layout.dialog_review, null);
        builder.setView(dialogView)
                // Add action buttons
                .setPositiveButton("Done", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int id) {
                        listener.onDialogPositiveClick(ReviewDialogFragment.this);
                    }
                })
                .setNegativeButton("Back", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        listener.onDialogNegativeClick(ReviewDialogFragment.this);
                    }
                });
        Dialog d = builder.create();
        onViewCreated(dialogView, savedInstanceState);
        return d;
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        score1Btn = view.findViewById(R.id.score1);
        score2Btn = view.findViewById(R.id.score2);
        score3Btn = view.findViewById(R.id.score3);
        score4Btn = view.findViewById(R.id.score4);

        score1Btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                score1Btn.setAlpha(1);
                score2Btn.setAlpha(0.4f);
                score3Btn.setAlpha(0.4f);
                score4Btn.setAlpha(0.4f);
                popScore = 1;
            }
        });

        score2Btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                score1Btn.setAlpha(0.4f);
                score2Btn.setAlpha(1f);
                score3Btn.setAlpha(0.4f);
                score4Btn.setAlpha(0.4f);
                popScore = 2;
            }
        });

        score3Btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                score1Btn.setAlpha(0.4f);
                score2Btn.setAlpha(0.4f);
                score3Btn.setAlpha(1f);
                score4Btn.setAlpha(0.4f);
                popScore = 3;
            }
        });

        score4Btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                score1Btn.setAlpha(0.4f);
                score2Btn.setAlpha(0.4f);
                score3Btn.setAlpha(0.4f);
                score4Btn.setAlpha(1f);
                popScore = 4;
            }
        });

    }

    public int getPopScore(){
        return popScore;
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

    // Override the Fragment.onAttach() method to instantiate the NoticeDialogListener
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        // Verify that the host activity implements the callback interface
        try {
            // Instantiate the NoticeDialogListener so we can send events to the host
            listener = (NoticeDialogListener) context;
        } catch (ClassCastException e) {
            // The activity doesn't implement the interface, throw exception
            throw new ClassCastException("must implement NoticeDialogListener");
        }
    }

}
