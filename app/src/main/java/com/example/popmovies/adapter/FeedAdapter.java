package com.example.popmovies.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.popmovies.R;
import com.example.popmovies.model.AddToWatchListFeedItem;
import com.example.popmovies.model.FeedItem;
import com.example.popmovies.model.FollowFeedItem;
import com.example.popmovies.model.ReviewItem;
import com.example.popmovies.utils.App;
import com.example.popmovies.utils.ResourceManager;
import com.example.popmovies.utils.ServerManager;

import java.text.BreakIterator;
import java.util.ArrayList;

public class FeedAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private final LikeClickListener likeListener;
    private ArrayList<FeedItem> items;

    private final static int TYPE_FOLLOW = 1,
            TYPE_NEW_REVIEW = 2,
            TYPE_ADD_TO_WATCHLIST = 3;

    @Override
    public int getItemViewType(int position) {
        if(items.get(position) instanceof FollowFeedItem)
            return TYPE_FOLLOW;
        else if(items.get(position) instanceof ReviewItem)
            return TYPE_NEW_REVIEW;
        else if(items.get(position) instanceof AddToWatchListFeedItem)
            return TYPE_ADD_TO_WATCHLIST;
        else
            return super.getItemViewType(position);
    }

    // Provide a reference to the views for each data item
    // Complex data items may need more than one view per item, and
    // you provide access to all the views for a data item in a view holder
    public static class FollowViewHolder extends RecyclerView.ViewHolder {

        // each data item is just a string in this case
        public TextView followerTxt, followedTxt, dateTxt;
        public ImageView followerImage;

        public FollowViewHolder(View v) {
            super(v);
            followerTxt = v.findViewById(R.id.user1);
            followedTxt = v.findViewById(R.id.user2);
            followerImage = v.findViewById(R.id.user1Image);
            dateTxt = v.findViewById(R.id.date);
        }

        public void setDetails(final FeedItem item){
            final FollowFeedItem followFeedItem = (FollowFeedItem)item;

            followerTxt.setText(followFeedItem.getUserFollowing().getName());
            followedTxt.setText(followFeedItem.getUserFollowed().getName());
            dateTxt.setText(followFeedItem.getDateStringFromNow());

            ServerManager.getImage(followFeedItem.getUserFollowing().getImageUrl(), followerImage, R.drawable.avatar_placeholder);

            View.OnClickListener userFollowingClick = new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    App.openUserActivity(followFeedItem.getUserFollowing());
                }
            };

            followerTxt.setOnClickListener(userFollowingClick);
            followerImage.setOnClickListener(userFollowingClick);

            followedTxt.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    App.openUserActivity(followFeedItem.getUserFollowed());
                }
            });
        }
    }

    public interface LikeClickListener {

        void onClick(View view, int position);
    }

    public static class NewReviewViewHolder extends RecyclerView.ViewHolder {

        private final LinearLayout likeLyt;

        // each data item is just a string in this case
        public TextView userTxt, movieTitleTxt, reviewTxt, likeTxt, dateTxt;
        public ImageView posterImg, popScoreImg, userImg, likeImg;

        private Context context;
        private LikeClickListener likeListener;

        public NewReviewViewHolder(View v, Context context, LikeClickListener listener) {
            super(v);

            userTxt = v.findViewById(R.id.user1);
            movieTitleTxt = v.findViewById(R.id.movieTitle);
            reviewTxt = v.findViewById(R.id.review);
            popScoreImg = v.findViewById(R.id.popScore);
            posterImg = v.findViewById(R.id.moviePoster);
            userImg = v.findViewById(R.id.userImage);
            likeLyt = v.findViewById(R.id.likesLyt);
            likeTxt = v.findViewById(R.id.likesTxt);
            likeImg = v.findViewById(R.id.likesImg);
            dateTxt = v.findViewById(R.id.date);

            this.likeListener = listener;
            this.context = context;
        }

        public void setDetails(final FeedItem item){

            final ReviewItem review = (ReviewItem) item;

            userTxt.setText(review.getUser().getName());
            movieTitleTxt.setText(review.getMovie().getTitle());
            reviewTxt.setText(review.getReview().equals("") ? review.getMovie().getPlot() : review.getReview());
            dateTxt.setText(review.getDateStringFromNow());

            ServerManager.getImage(review.getUser().getImageUrl(), userImg, R.drawable.avatar_placeholder);
            ServerManager.getImage(review.getMovie().getPosterUrl(), posterImg, R.drawable.poster_placeholder);

            popScoreImg.setImageDrawable(ResourceManager.getPopScoreImage(review.getPopScore()));

            View.OnClickListener movieClick = new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    App.openMovieActivity(((ReviewItem) item).getMovie());
                }
            };

            movieTitleTxt.setOnClickListener(movieClick);
            posterImg.setOnClickListener(movieClick);

            View.OnClickListener userClick = new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    App.openUserActivity(((ReviewItem) item).getUser());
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

            if(review.getLikes() > 0) {
                likeTxt.setVisibility(View.VISIBLE);
                likeTxt.setText(String.valueOf(review.getLikes()));

                if(review.isMyLike()){
                    likeTxt.setTextColor(context.getResources().getColor(R.color.colorAccent));
                    likeImg.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_thumb_up_colored_24dp));
                }else {
                    likeTxt.setTextColor(Color.BLACK);
                    likeImg.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_thumb_up_black_24dp));
                }
            }else {
                likeTxt.setTextColor(Color.BLACK);
                likeImg.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_thumb_up_black_24dp));
                likeTxt.setVisibility(View.GONE);
            }
        }
    }

    public static class AddToWatchlistViewHolder extends RecyclerView.ViewHolder {
        // each data item is just a string in this case
        public TextView userTxt, movieTitleTxt, plotTxt, dateTxt;
        public ImageView posterImg, userImg;

        public AddToWatchlistViewHolder(View v) {
            super(v);

            userTxt = v.findViewById(R.id.user1);
            movieTitleTxt = v.findViewById(R.id.movieTitle);
            plotTxt = v.findViewById(R.id.moviePlot);
            posterImg = v.findViewById(R.id.moviePoster);
            userImg = v.findViewById(R.id.userImage);
            dateTxt = v.findViewById(R.id.date);
        }

        public void setDetails(final FeedItem item){

            AddToWatchListFeedItem review = (AddToWatchListFeedItem) item;

            userTxt.setText(review.getUser().getName());
            movieTitleTxt.setText(review.getMovieItem().getTitle());
            plotTxt.setText(review.getMovieItem().getPlot());
            dateTxt.setText(review.getDateStringFromNow());

            ServerManager.getImage(review.getUser().getImageUrl(), userImg, R.drawable.avatar_placeholder);
            ServerManager.getImage(review.getMovieItem().getPosterUrl(), posterImg, R.drawable.poster_placeholder);

            View.OnClickListener movieClick = new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    App.openMovieActivity(((AddToWatchListFeedItem) item).getMovieItem());
                }
            };

            movieTitleTxt.setOnClickListener(movieClick);
            plotTxt.setOnClickListener(movieClick);
            posterImg.setOnClickListener(movieClick);

            View.OnClickListener userClick = new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    App.openUserActivity(((AddToWatchListFeedItem) item).getUser());
                }
            };

            userTxt.setOnClickListener(userClick);
            userImg.setOnClickListener(userClick);
        }
    }

    public FeedAdapter(ArrayList<FeedItem> items, LikeClickListener listener) {
        this.items = items;
        this.likeListener = listener;
    }

    // Create new views (invoked by the layout manager)
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent,
                                                      int viewType) {
        View view;
        RecyclerView.ViewHolder viewHolder;
        switch (viewType){
            case TYPE_FOLLOW:

                view = LayoutInflater.from(parent.getContext()).inflate(R.layout.itemlist_newfollow_layout, parent, false);
                viewHolder = new FollowViewHolder(view);
                break;
            case TYPE_NEW_REVIEW:

                view = LayoutInflater.from(parent.getContext()).inflate(R.layout.itemlist_newreview_layout, parent, false);
                viewHolder = new NewReviewViewHolder(view, parent.getContext(), likeListener);
                break;
            case TYPE_ADD_TO_WATCHLIST:
            default:

                view = LayoutInflater.from(parent.getContext()).inflate(R.layout.itemlist_newaddtowatchlist_layout, parent, false);
                viewHolder = new AddToWatchlistViewHolder(view);
                break;
        }
        return  viewHolder;
    }
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int position) {
        if (getItemViewType(position) == TYPE_FOLLOW) {
            ((FollowViewHolder) viewHolder).setDetails(items.get(position));
        } else if(getItemViewType(position) == TYPE_NEW_REVIEW){
            ((NewReviewViewHolder) viewHolder).setDetails(items.get(position));
        } else {
            ((AddToWatchlistViewHolder) viewHolder).setDetails(items.get(position));
        }
    }

    // Return the size of your dataset (invoked by the layout manager)
    @Override
    public int getItemCount() {
        return items.size();
    }

    public ArrayList<FeedItem> getItems() {
        return items;
    }
}
