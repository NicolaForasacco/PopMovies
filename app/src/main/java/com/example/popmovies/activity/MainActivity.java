package com.example.popmovies.activity;

import android.content.Intent;
import android.os.Bundle;

import com.example.popmovies.R;
import com.example.popmovies.adapter.MainFragmentPagerAdapter;
import com.example.popmovies.helper.PreferencesManager;
import com.example.popmovies.helper.SQLiteHandler;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.App;
import com.example.popmovies.utils.DbBitmapUtility;
import com.example.popmovies.utils.LoginManager;
import com.example.popmovies.utils.ServerManager;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;

import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;

import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;

import androidx.drawerlayout.widget.DrawerLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.viewpager.widget.ViewPager;

import android.view.Menu;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    private PreferencesManager pref;
    private SQLiteHandler db;
    private UserItem user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        pref = new PreferencesManager(getApplicationContext());
        db = new SQLiteHandler(getApplicationContext());

        RobePerTestareTuttoDaCommentareModificarePerFareCoseCiaooo();

        if(!LoginManager.logged()){
            startActivity(new Intent(getApplicationContext(), LoginActivity.class));
            finish();
        }
        else {
            user = db.getUserDetails(pref.loggedUser());
            userInterfaceInit();
        }
    }

    private void RobePerTestareTuttoDaCommentareModificarePerFareCoseCiaooo(){

        /*if(pref.isLoggedIn()){

            db.addMovie(new MovieItem("1","Film1", "https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg", "director1",null));
            db.addMovie(new MovieItem("2","FIlm2","https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg","director2",null));
            db.addMovie(new MovieItem("3","Film3","https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg","director3",null));
            db.addMovie(new MovieItem("4","Film4","https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg","director4",null));

            db.addMovieToWatchList(1,"1");
            db.addMovieToWatchList(1,"3");
        }*/
    }

    private void userInterfaceInit(){

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        DrawerLayout drawer = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        ActionBarDrawerToggle t = new ActionBarDrawerToggle(this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);

        drawer.addDrawerListener(t);
        t.syncState();

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationIcon(R.drawable.ic_menu_white_24dp);

        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();
                switch (id) {
                    case R.id.profile:
                        Intent intent = new Intent(getApplicationContext(), UserActivity.class);
                        intent.putExtra("user", user);
                        startActivity(intent);
                        break;
                    case R.id.nav_logout:
                        LoginManager.logout(new OnCompleteListener() {
                            @Override
                            public void onComplete(@NonNull Task task) {
                                startActivity(new Intent(App.getContext(), LoginActivity.class));
                                finish();
                            }
                        });
                        break;
                    case R.id.nav_settings:
                        startActivity(new Intent(getApplicationContext(), SettingsActivity.class));
                        break;
                    case R.id.nav_share:
                        Toast.makeText(MainActivity.this, "share", Toast.LENGTH_SHORT).show();
                        break;
                    default:
                        return true;
                }
                return true;

            }
        });

        ((TextView)navigationView.getHeaderView(0).findViewById(R.id.userNameNav)).setText(user.getName());

        if(user.getImage()!= null)
            ((ImageView)navigationView.getHeaderView(0).findViewById(R.id.userImageNav)).setImageBitmap(DbBitmapUtility.getImage(user.getImage()));
        else if(user.getImageUrl() != null)
            ServerManager.getImage(user.getImageUrl(),(ImageView)navigationView.getHeaderView(0).findViewById(R.id.userImageNav),R.drawable.avatar_placeholder);

        ViewPager viewPager = findViewById(R.id.viewPager);

        // Create an adapter that knows which fragment should be shown on each page
        MainFragmentPagerAdapter adapter = new MainFragmentPagerAdapter(this, getSupportFragmentManager());

        // Set the adapter onto the view pager
        viewPager.setAdapter(adapter);

        // Give the TabLayout the ViewPager
        TabLayout tabLayout = findViewById(R.id.tab_slides);
        tabLayout.setupWithViewPager(viewPager);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if(!LoginManager.logged()){
            startActivity(new Intent(getApplicationContext(), LoginActivity.class));
            finish();
        }
        else {
            user = db.getUserDetails(pref.loggedUser());
            userInterfaceInit();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {

            case R.id.action_search:
                startActivity(new Intent(this, SearchActivity.class));
                return true;

            default:
                // If we got here, the user's action was not recognized.
                // Invoke the superclass to handle it.
                return super.onOptionsItemSelected(item);

        }
    }
}
