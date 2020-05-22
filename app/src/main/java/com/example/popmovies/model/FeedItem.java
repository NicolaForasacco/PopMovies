package com.example.popmovies.model;

import com.example.popmovies.R;
import com.example.popmovies.utils.App;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.DateFormatSymbols;
import java.util.Calendar;
import java.util.Date;

/**
 * Base class for a feed item
 */
public class FeedItem {

    /**
     * The date of the action
     */
    protected Date date;

    public Date getDate() {
        return date;
    }

    /**
     * Return a formatted string indicating how much time passed from the date
     * @return
     */
    public String getDateStringFromNow(){
        Date now = new Date();

        long millDifference = now.getTime() - date.getTime();

        long millPerSecond = 1000;
        long millPerMinute = millPerSecond * 60;
        long millPerHour = millPerMinute * 60;
        long millPerDay = millPerHour * 24;
        long millPerYear = millPerDay * 365;

        int diffYear = (int) (millDifference / millPerYear);
        millDifference = millDifference - diffYear * millPerYear;

        int diffDays = (int) (millDifference/millPerDay);
        millDifference = millDifference - diffDays * millPerDay;

        int diffHours = (int) (millDifference/millPerHour);
        millDifference = millDifference - diffHours*millPerHour;

        int diffMinute = (int) (millDifference/millPerMinute);
        millDifference = millDifference - diffMinute*millPerMinute;

        int diffSeconds = (int) (millDifference/millPerSecond);

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);

        String res = "";

        if(diffDays > 7) {
            res = calendar.get(Calendar.DAY_OF_MONTH) + " " + new DateFormatSymbols().getMonths()[calendar.get(Calendar.MONTH)];
            res += (diffYear > 0) ? (" " + calendar.get(Calendar.YEAR)) : "";

        } else {

            if(diffDays > 0)
                res = (diffDays == 1) ? diffDays + " " + App.getContext().getString(R.string.dayAgo) : diffDays + " " + App.getContext().getString(R.string.daysAgo);
            else if(diffHours > 0)
                res = (diffHours == 1) ? diffHours + " " + App.getContext().getString(R.string.hourAgo) : diffHours + " " + App.getContext().getString(R.string.hoursAgo);
            else if(diffMinute > 0)
                res = (diffMinute == 1) ? diffMinute + " " + App.getContext().getString(R.string.minuteAgo) : diffMinute + " " + App.getContext().getString(R.string.minutesAgo);
            else if(diffSeconds > 0)
                res = (diffSeconds == 1) ? diffSeconds + " " + App.getContext().getString(R.string.secondAgo) : diffSeconds + " " + App.getContext().getString(R.string.secondsAgo);
        }

        return res;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    /**
     * Parse the date from the json object
     * @param json
     * @throws JSONException
     */
    public void setDateFromJson(JSONObject json) throws JSONException {
        this.date = new Date(json.getLong("date"));
    }
}
