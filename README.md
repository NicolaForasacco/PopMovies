# PopMovies

Social Android application for tracking, rating, and sharing the movies you watch and want to see.

Developed between **2019 and 2020** as the Android App Development course project at the **University of Trento (UniTN)**.

> Watch the app presentation on [YouTube](https://youtu.be/y2tPQuEh7mU).

---

## Features

- **Authentication**: Sign in with **Google** or **Facebook**.
- **Social Feed**: Paginated feed displaying followed users' activities (new reviews, watchlist additions, and new follows) with support for liking reviews.
- **Watchlist & Seen Movies**: Manage your personal watchlist and mark movies as seen, with customizable grid dimensions.
- **Movie Details & Reviews**: View plot, runtime, cast, external ratings (IMDb, Metacritic, Rotten Tomatoes), PopScore, and community reviews (including best/worst highlights and full review list).
- **Search & Trending**: Discover trending films and search globally across movies and users.
- **User Profiles & Social Graph**: View and edit your profile (avatar and bio), follow/unfollow users, browse followers/following lists, and share movie or user deep links.
- **Push & Location Notifications**:
  - Real-time push notifications for new followers and review likes via **Firebase Cloud Messaging (FCM)**.
  - Optional geofencing-based reminders when dwelling near cinemas using **Google Play Services Location**.
- **Localization**: Available in **English** and **Italian** (`values` and `values-it`).

---

## Tech Stack

- **Language**: Java (Android SDK `minSdk 16`, `compileSdk 28`, `targetSdk 28`)
- **UI & Architecture**: AndroidX (`AppCompat`, `RecyclerView`, `ConstraintLayout`, `Navigation`, `Preference`), Material Components, `ViewPager` + `TabLayout`, `DrawerLayout`, `FlexboxLayout`, `CircleImageView`
- **Networking & Local Persistence**: `Volley` REST client + `SQLiteOpenHelper` (`SQLiteHandler`) & `SharedPreferences` (`PreferencesManager`)
- **Auth & Services**: Google Sign-In (`play-services-auth`), Facebook Login SDK, Google Location & Geofencing (`play-services-location`), Firebase Cloud Messaging (`firebase-messaging`)

---

## Project Structure

```text
app/src/main/java/com/example/popmovies/
├── activity/     # App screens (Main, Login, Movie, User, Search, Reviews, Settings, ...)
├── adapter/      # RecyclerView & ViewPager adapters
├── fragment/     # Feed, Watchlist, Search tabs, Settings, Review & Option dialogs
├── helper/       # Local SQLite database handler & SharedPreferences manager
├── Interfaces/   # Click & dialog callback interfaces
├── model/        # Data models (MovieItem, UserItem, ReviewItem, FeedItem, CastItem, ...)
└── utils/        # ServerManager, LoginManager, FCM service, Geofencing & notification helpers
```

---

## Configuration

Before building and running the app against your own backend and OAuth/Firebase setup:

1. **Firebase**:
   Copy [`app/google-services.json.example`](app/google-services.json.example) to `app/google-services.json` and fill in your Firebase project configuration.
   *(If `app/google-services.json` is not present, the `com.google.gms.google-services` Gradle plugin is skipped automatically.)*
2. **Backend & OAuth placeholders**:
   Update the following entries in [`app/src/main/res/values/strings.xml`](app/src/main/res/values/strings.xml):
   - `server` — base URL of your PopMovies backend API
   - `server_client_id` — Google OAuth 2.0 Web Client ID
   - `facebook_app_id` and `fb_login_protocol_scheme` — Facebook App ID and login scheme (`fb<APP_ID>`)

---

## Authors

- **Nicola Forasacco** — [GitHub](https://github.com/NicolaForasacco)
- **Niccolò Marcon** — [GitHub](https://github.com/niccolomarcon)
