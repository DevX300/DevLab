package com.devlab.ui.popup;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupWindow;
import android.widget.RadioButton;

import androidx.core.content.ContextCompat;

import com.devlab.R;
import com.devlab.preference.SettingsPreference;

public class ManageEngine {
    public static void show(Context context, View anchor, Runnable onChanged) {
        View view = LayoutInflater.from(context).inflate(R.layout.sheet_engine, null);

        int width = (int) (320 * context.getResources().getDisplayMetrics().density);  //set popup window width
        PopupWindow popup = new PopupWindow(view, width, ViewGroup.LayoutParams.WRAP_CONTENT, true);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));   // no outside color
        float density = context.getResources().getDisplayMetrics().density;
        popup.setBackgroundDrawable(ContextCompat.getDrawable(context, R.drawable.popup_bg));  // rounded white
        popup.setElevation(8 * density);

        popup.setAnimationStyle(R.style.PopupAnim);

        SettingsPreference prefs = new SettingsPreference(context);
        String engine = prefs.getSearchType();
        RadioButton[] buttons = {
                view.findViewById(R.id.buttonBing),
                view.findViewById(R.id.buttonDuck),
                view.findViewById(R.id.buttonGoogle),
                view.findViewById(R.id.buttonYandex),
                view.findViewById(R.id.buttonYahoo)
        };
        for (RadioButton radioButton : buttons) {
            radioButton.setChecked(radioButton.getText().toString().equals(engine));
            radioButton.setClickable(false);                          // taps go to the row
            ((View) radioButton.getParent()).setOnClickListener(v -> {
                prefs.setSearchType(radioButton.getText().toString());
                onChanged.run();                             // lets the caller refresh its icon
                popup.dismiss();
            });
        }

        // open above the icon, because the search bar is at the bottom of the screen
        view.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
//        popup.showAsDropDown(anchor, 10, -(anchor.getHeight() + view.getMeasuredHeight()));
//        popup.showAsDropDown(anchor, 10, -view.getMeasuredHeight());
        popup.showAsDropDown(anchor, 50,-(anchor.getHeight() - view.getMeasuredHeight()));
    }
}