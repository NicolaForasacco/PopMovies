package com.example.popmovies.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.toolbox.ImageLoader;
import com.example.popmovies.R;
import com.example.popmovies.model.CastItem;
import com.example.popmovies.utils.RequestController;

import java.util.ArrayList;

public class CastAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private ArrayList<CastItem> cast;

    public static class CastHolder extends RecyclerView.ViewHolder {

        private final TextView name;
        private final ImageView image;
        private Context context;

        public CastHolder(View v, Context context) {
            super(v);
            name = (TextView) v.findViewById(R.id.castName);
            image = v.findViewById(R.id.castImage);
            this.context = context;
        }

        public void setDetails(final CastItem item){

            name.setText(item.getName());
            RequestController.getInstance(context).getImageLoader()
                    .get(item.getImgUrl(),
                            ImageLoader.getImageListener(image, R.drawable.tomatoes, R.drawable.tomatoes));

            //new DownloadImage(image).execute(item.getImgUrl());
        }
    }

    // Provide a suitable constructor (depends on the kind of dataset)
    public CastAdapter(ArrayList<CastItem> cast) {
        this.cast = cast;
    }

    // Create new views (invoked by the layout manager)
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent,
                                                      int viewType) {

        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.castitem_layout, parent, false);
        RecyclerView.ViewHolder viewHolder = new CastAdapter.CastHolder(view, parent.getContext());

        return  viewHolder;
    }
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int position) {
        ((CastAdapter.CastHolder) viewHolder).setDetails(cast.get(position));
    }

    // Return the size of your dataset (invoked by the layout manager)
    @Override
    public int getItemCount() {
        return cast.size();
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }
}

