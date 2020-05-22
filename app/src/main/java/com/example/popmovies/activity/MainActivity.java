package com.example.popmovies.activity;

import android.content.Intent;
import android.os.Bundle;

import com.example.popmovies.R;
import com.example.popmovies.adapter.FeedAdapter;
import com.example.popmovies.adapter.MainFragmentPagerAdapter;
import com.example.popmovies.fragment.FeedFragment;
import com.example.popmovies.fragment.WatchListFragment;
import com.example.popmovies.helper.PreferencesManager;
import com.example.popmovies.helper.SQLiteHandler;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.App;
import com.example.popmovies.utils.LocationNotificationManager;
import com.example.popmovies.utils.LoginManager;
import com.example.popmovies.utils.MyFirebaseMessagingService;
import com.example.popmovies.utils.ServerManager;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;

import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;

import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.messaging.FirebaseMessagingService;

import androidx.drawerlayout.widget.DrawerLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.viewpager.widget.ViewPager;

import android.view.Menu;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import static com.example.popmovies.utils.App.getContext;

/**
 * Main activity containing the feed and the watchlist
 */
public class MainActivity extends AppCompatActivity {

    private PreferencesManager pref;
    private SQLiteHandler db;

    /**
     * UserItem of the user logged in
     */
    private UserItem user;
    private MainFragmentPagerAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        pref = new PreferencesManager(getApplicationContext());
        db = new SQLiteHandler(getApplicationContext());

        if(!LoginManager.logged() || !pref.isLoggedIn()){

            // If the user didn't log in
            startActivity(new Intent(getApplicationContext(), LoginActivity.class));
            finish();
        } else {
            user = db.getUserDetails(pref.loggedUser());
            userInterfaceInit();
            if (pref.wantsLocationNotifications()) LocationNotificationManager.init();
        }
    }


    /**
     * Setup of the interface elements of the current activity
     */
    private void userInterfaceInit(){

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationIcon(R.drawable.ic_menu_white_24dp);

        setUpDrawer(toolbar);

        adapter = new MainFragmentPagerAdapter(this, getSupportFragmentManager());

        ViewPager viewPager = findViewById(R.id.viewPager);

        viewPager.setAdapter(adapter);

        TabLayout tabLayout = findViewById(R.id.tab_slides);
        tabLayout.setupWithViewPager(viewPager);
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {}

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

                // if the user click on the tab the corresponding lists will scroll to top
                if(tab.getPosition() == 0)
                    ((FeedFragment)adapter.getItem(tab.getPosition())).scrollToTop();
                else
                    ((WatchListFragment)adapter.getItem(tab.getPosition())).scrollToTop();
            }
        });
    }

    /**
     * Setup of the side menu
     * @param toolbar
     */
    private void setUpDrawer(Toolbar toolbar){

        final DrawerLayout drawer = findViewById(R.id.drawer_layout);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();

        final NavigationView navigationView = findViewById(R.id.nav_view);

        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();
                switch (id) {
                    case R.id.nav_home:

                        drawer.closeDrawers();
                        break;
                    case R.id.profile:
                        drawer.closeDrawers();
                        App.openUserActivity(user);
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
                        drawer.closeDrawers();
                        startActivity(new Intent(getApplicationContext(), SettingsActivity.class));
                        break;
                    case R.id.myMovies:
                        drawer.closeDrawers();
                        Intent intent = new Intent(getContext(), AllMoviesActivity.class);
                        intent.putExtra(getString(R.string.user), user);
                        startActivity(intent);
                    default:
                        return true;
                }

                return true;

            }
        });

        ((TextView)navigationView.getHeaderView(0).findViewById(R.id.userNameNav)).setText(user.getName());
        ImageView userImageView = navigationView.getHeaderView(0).findViewById(R.id.userImageNav);

        /*if(user.getImage()!= null)
            userImageView.setImageBitmap(DbBitmapUtility.getImage(user.getImage()));*/
        if(user.getImageUrl() != null)
            ServerManager.getImage(user.getImageUrl(), userImageView, R.drawable.avatar_placeholder);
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
                return super.onOptionsItemSelected(item);

        }
    }
}
