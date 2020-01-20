package com.example.popmovies.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.android.volley.toolbox.ImageLoader;
import com.example.popmovies.R;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.RequestController;

import java.util.ArrayList;

public class GridUserAdapter extends BaseAdapter {
    private Context context;
    private ArrayList<UserItem> users;

    public GridUserAdapter(Context context, ArrayList<UserItem> users){
        this.context = context;
        this.users = users;
    }
    @Override
    public int getCount() {
        return users.size();
    }

    @Override
    public UserItem getItem(int i) {
        return users.get(i);
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }

    @Override
    public View getView(int position, View view, ViewGroup viewGroup) {
        final UserItem user = users.get(position);

        if (view == null) {
            final LayoutInflater layoutInflater = LayoutInflater.from(context);
            view = layoutInflater.inflate(R.layout.griduser_layout, null);
        }

        TextView name = view.findViewById(R.id.userName);
        ImageView image = view.findViewById(R.id.userImage);

        name.setText(user.getName());
        RequestController.getInstance(context).getImageLoader()
                .get(user.getImageUrl(),
                        ImageLoader.getImageListener(image, R.drawable.tomatoes, R.drawable.tomatoes));

        return view;
    }
}
