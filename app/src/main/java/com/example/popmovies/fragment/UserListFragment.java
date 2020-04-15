package com.example.popmovies.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.popmovies.R;
import com.example.popmovies.adapter.ListUserAdapter;
import com.example.popmovies.helper.PreferencesManager;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.App;
import com.example.popmovies.utils.ServerManager;

import org.json.JSONObject;

import java.util.ArrayList;

import static com.facebook.FacebookSdk.getApplicationContext;

public class UserListFragment extends DialogFragment implements ListUserAdapter.ClickListener{

    private RecyclerView mRecyclerView;
    private ListUserAdapter adapter;
    private ArrayList<UserItem> userItems  = new ArrayList<UserItem>();

    // this method create view for your Dialog
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        //inflate layout with recycler view
        return inflater.inflate(R.layout.fragment_userlist, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mRecyclerView = (RecyclerView) view.findViewById(R.id.userList);
        mRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new ListUserAdapter(userItems,this, new PreferencesManager(getApplicationContext()).loggedUser());
        mRecyclerView.setAdapter(adapter);
    }

    public void cleanList(){
        this.userItems.clear();
        if(adapter != null)
            adapter.notifyDataSetChanged();
    }

    public void showUsers(ArrayList<UserItem> users) {

        this.userItems.clear();
        this.userItems.addAll(users);
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onClick(View view, final int position) {
        UserItem userItem = adapter.getItems().get(position);

        Response.Listener<JSONObject> success = new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {

                adapter.getItems().get(position).setFollowing(!adapter.getItems().get(position).isFollowing());
                adapter.notifyDataSetChanged();
            }
        };

        Response.ErrorListener error = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                App.showGeneralErrorMessage(null);

            }
        };

        if (!userItem.isFollowing())
            ServerManager.follow(userItem.getIdUser(), success, error);
        else
            ServerManager.unfollow(userItem.getIdUser(), success, error);
    }
}
