package com.example.popmovies.adapter;

import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.popmovies.R;
import com.example.popmovies.model.ReviewItem;
import com.example.popmovies.utils.App;
import com.example.popmovies.utils.ResourceManager;
import com.example.popmovies.utils.ServerManager;

import java.util.ArrayList;

/**
 * Adapter that bind review data to the view
 */
public class ListReviewAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    /**
     * Listener notified when the user click on the like button
     */
    private final LikeClickListener likeListener;

    private ArrayList<ReviewItem> items = new ArrayList<ReviewItem>();

    @Override
    public int getItemViewType(int position) {
        return super.getItemViewType(position);
    }

    /**
     * Parent activity will implement this method to respond to click events on the like button
     */
    public interface LikeClickListener {

        void onClick(View view, int position);
    }

    /**
     * View holder of each single review item in the list
     */
    public static class NewReviewViewHolder extends RecyclerView.ViewHolder {

        private final RelativeLayout likeLyt;
        public TextView userTxt, reviewTxt, likeTxt;
        public ImageView popScoreImg, userImg, likeImg;

        private Context context;
        private LikeClickListener likeListener;

        public NewReviewViewHolder(View v, Context context, LikeClickListener listener) {
            super(v);

            userTxt = v.findViewById(R.id.userName);
            reviewTxt = v.findViewById(R.id.reviewTxt);
            popScoreImg = v.findViewById(R.id.popScore);
            userImg = v.findViewById(R.id.userImage);
            likeLyt = v.findViewById(R.id.likesLyt);
            likeTxt = v.findViewById(R.id.likesTxt);
            likeImg = v.findViewById(R.id.likesImg);

            this.likeListener = listener;
            this.context = context;
        }

        /**
         * Setup the view using the review details
         * @param review
         */
        public void setDetails(final ReviewItem review){

            userTxt.setText(review.getUser().getName());
            reviewTxt.setText(review.getReview());

            // on the user click the text of the review is shown completely
            reviewTxt.setOnClickListener(new View.OnClickListener() {
                boolean fullShowed = false;
                @Override
                public void onClick(View view) {

                    if(!fullShowed) {
                        reviewTxt.setMaxLines(Integer.MAX_VALUE);
                        reviewTxt.setEllipsize(null);
                    }else {

                        reviewTxt.setMaxLines(context.getResources().getInteger(R.integer.maxTextLinesSmall));
                        reviewTxt.setEllipsize(TextUtils.TruncateAt.END);
                    }

                    fullShowed = !fullShowed;
                }
            });

            ServerManager.getImage(review.getUser().getImageUrl(), userImg, R.drawable.avatar_placeholder);

            popScoreImg.setImageDrawable(ResourceManager.getPopScoreImage(review.getPopScore()));

            View.OnClickListener userClick = new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    App.openUserActivity((review).getUser());
                }
            };

            userTxt.setOnClickListener(userClick);
            userImg.setOnClickListener(userClick);

            likeLyt.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    likeListener.onClick(view, getAdapterPosition());
                }
            });

            likeImg.setImageDrawable(ResourceManager.getLikeThumb(review.isMyLike()));

            if(review.getLikes() > 0) {
                likeTxt.setVisibility(View.VISIBLE);
                likeTxt.setText(String.valueOf(review.getLikes()));

                if(review.isMyLike())
                    likeTxt.setTextColor(context.getResources().getColor(R.color.colorAccent));
                else
                    likeTxt.setTextColor(Color.BLACK);

            }else {
                likeTxt.setTextColor(Color.BLACK);
                likeTxt.setVisibility(View.GONE);
            }
        }
    }


    public ListReviewAdapter(ArrayList<ReviewItem> items, LikeClickListener listener) {
        this.items = items;
        this.likeListener = listener;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent,
                                                      int viewType) {
        View view;
        RecyclerView.ViewHolder viewHolder;
        view = LayoutInflater.from(parent.getContext()).inflate(R.layout.review_nomovie_layout, parent, false);
        viewHolder = new NewReviewViewHolder(view, parent.getContext(), likeListener);

        return  viewHolder;
    }
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int position) {
        ((NewReviewViewHolder) viewHolder).setDetails(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public ArrayList<ReviewItem> getItems() {
        return items;
    }
}

