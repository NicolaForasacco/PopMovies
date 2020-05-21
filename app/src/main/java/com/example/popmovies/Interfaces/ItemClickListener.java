package com.example.popmovies.Interfaces;

import android.view.View;

/**
 * To be implemented to respond to click events on the view
 */
public interface ItemClickListener {
    void onItemClick(View view, int position);
    void onItemLongClick(View view, int position);
}
