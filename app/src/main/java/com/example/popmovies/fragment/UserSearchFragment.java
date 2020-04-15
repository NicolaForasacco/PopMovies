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

import com.example.popmovies.R;
import com.example.popmovies.adapter.GridUserAdapter;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.App;

import java.util.ArrayList;

public class UserSearchFragment extends Fragment implements GridUserAdapter.ItemClickListener{

    private RecyclerView gridUser;
    private ArrayList<UserItem> users = new ArrayList<UserItem>();
    private GridUserAdapter gridUserAdapter;
    private ProgressBar progressBar;


    public UserSearchFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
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

    /*
    * Metodo utilizzato dall'esterno per aggiornare la lista di utenti da mostrare (?)
    * */
    public void showUsers(ArrayList<UserItem> users) {

        this.users.clear();
        this.users.addAll(users);
        gridUserAdapter.notifyDataSetChanged();
    }

    @Override
    public void onItemClick(View view, int position) {
        App.openUserActivity(gridUserAdapter.getItem(position));
    }

    public void showProgressBar() {
        progressBar.setVisibility(View.VISIBLE);
    }

    public void hideProgressBar() {
        progressBar.setVisibility(View.GONE);
    }
}
