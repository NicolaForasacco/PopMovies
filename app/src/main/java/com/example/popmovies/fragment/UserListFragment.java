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
import com.example.popmovies.Interfaces.ItemClickListener;
import com.example.popmovies.R;
import com.example.popmovies.adapter.ListUserAdapter;
import com.example.popmovies.helper.PreferencesManager;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.App;
import com.example.popmovies.utils.ServerManager;

import org.json.JSONObject;

import java.util.ArrayList;

import static com.facebook.FacebookSdk.getApplicationContext;

/**
 * Fragment containing a list of user
 */
public class UserListFragment extends DialogFragment implements ItemClickListener {

    /**
     * Recyclerview which will show the list of users
     */
    private RecyclerView mRecyclerView;

    private ListUserAdapter adapter;

    private ArrayList<UserItem> userItems  = new ArrayList<UserItem>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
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

    /**
     * Remove all the user item from the list and notify the adapter
     */
    public void cleanList(){
        this.userItems.clear();
        if(adapter != null)
            adapter.notifyDataSetChanged();
    }

    /**
     * Show the passed users item in the list
     * @param users
     */
    public void showUsers(ArrayList<UserItem> users) {

        this.userItems.clear();
        this.userItems.addAll(users);
        adapter.notifyDataSetChanged();
    }

    /**
     * Callback called when the user click on a follow/unfollow button
     * @param view
     * @param position
     */
    @Override
    public void onItemClick(View view, final int position) {
        UserItem userItem = adapter.getItems().get(position);

        Response.Listener<JSONObject> success = new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {

                //change the follow/unfollow state of the user selected and notify the change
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

    @Override
    public void onItemLongClick(View view, int position) {

    }
}
