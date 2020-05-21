package com.example.popmovies.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.popmovies.Interfaces.ItemClickListener;
import com.example.popmovies.R;
import com.example.popmovies.adapter.GridUserAdapter;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.App;

import java.util.ArrayList;

/**
 * Fragment containing the grid view for the searched users
 */
public class UserSearchFragment extends Fragment implements ItemClickListener {

    /**
     * the recyclerview (grid) which show the users
     */
    private RecyclerView gridUser;

    private ArrayList<UserItem> users = new ArrayList<UserItem>();

    /**
     * Adapter for the user grid
     */
    private GridUserAdapter gridUserAdapter;

    /**
     * Progress bar showed during the http request
     */
    private ProgressBar progressBar;

    public UserSearchFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_user_search, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        gridUser = getView().findViewById(R.id.gridView);
        gridUser.setLayoutManager(new GridLayoutManager(getContext(),3));
        gridUserAdapter = new GridUserAdapter(getContext(), users);
        gridUser.setAdapter(gridUserAdapter);
        gridUserAdapter.setClickListener(this);

        progressBar = getView().findViewById(R.id.progress_loader);
    }

    /**
     * Add all the users passed to the user list and update the adapter to show them
     * @param users
     */
    public void showUsers(ArrayList<UserItem> users) {

        this.users.clear();
        this.users.addAll(users);
        gridUserAdapter.notifyDataSetChanged();
    }

    /**
     * Callback that open the user activity when it's detected a click on a user
     * @param view
     * @param position
     */
    @Override
    public void onItemClick(View view, int position) {
        App.openUserActivity(gridUserAdapter.getItem(position));
    }

    @Override
    public void onItemLongClick(View view, int position) {

    }

    public void showProgressBar() {
        progressBar.setVisibility(View.VISIBLE);
    }

    public void hideProgressBar() {
        progressBar.setVisibility(View.GONE);
    }
}
