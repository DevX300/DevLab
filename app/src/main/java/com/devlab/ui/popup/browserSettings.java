package com.devlab.ui.popup;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.RadioButton;

import androidx.core.content.ContextCompat;

import com.devlab.R;
import com.devlab.preference.SettingsPreference;
import com.devlab.ui.activity.ProxySettingActivity;

public class browserSettings {
    public static void show(Context context, View anchor, Runnable onChanged) {
        View view = LayoutInflater.from(context).inflate(R.layout.browser_setting_page, null);
        int width = (int) (320 * context.getResources().getDisplayMetrics().density);  //set popup window width
        PopupWindow popup = new PopupWindow(view, width, ViewGroup.LayoutParams.WRAP_CONTENT, true);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));   // no outside color
        float density = context.getResources().getDisplayMetrics().density;
        popup.setBackgroundDrawable(ContextCompat.getDrawable(context, R.drawable.popup_bg));  // rounded white
        popup.setElevation(8 * density);
        popup.setAnimationStyle(R.style.PopupAnim);

        SettingsPreference prefs = new SettingsPreference(context);

        LinearLayout settingProxy = view.findViewById(R.id.settingProxy);

        settingProxy.setOnClickListener(v -> {
            context.startActivity(new Intent(context, ProxySettingActivity.class));
            popup.dismiss();
        });



        // open above the icon, because the search bar is at the bottom of the screen
        view.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
//        popup.showAsDropDown(anchor, 10, -(anchor.getHeight() + view.getMeasuredHeight()));
//        popup.showAsDropDown(anchor, 10, -view.getMeasuredHeight());
        popup.showAsDropDown(anchor, -50,-(anchor.getHeight() + view.getMeasuredHeight()));
    }


}
