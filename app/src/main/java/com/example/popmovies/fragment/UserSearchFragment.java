package com.example.popmovies.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.GridView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.popmovies.R;
import com.example.popmovies.activity.MovieActivity;
import com.example.popmovies.activity.UserActivity;
import com.example.popmovies.adapter.GridMovieAdapter;
import com.example.popmovies.adapter.GridUserAdapter;
import com.example.popmovies.helper.SQLiteHandler;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.model.UserItem;

import java.util.ArrayList;

public class UserSearchFragment extends Fragment implements AdapterView.OnItemClickListener{

    private GridView gridUser;
    private ArrayList<UserItem> users = new ArrayList<UserItem>();
    private GridUserAdapter gridUserAdapter;


    public UserSearchFragment() {

    }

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
        gridUserAdapter = new GridUserAdapter(getContext(), users);
        gridUser.setAdapter(gridUserAdapter);
        gridUser.setOnItemClickListener(this);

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
    public void onItemClick(AdapterView<?> adapterView, View view, int position, long l) {
        Intent intent = new Intent(getContext(), UserActivity.class);
        intent.putExtra("user", gridUserAdapter.getItem(position));
        startActivity(intent);

    }
}
