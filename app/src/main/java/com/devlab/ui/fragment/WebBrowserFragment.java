package com.devlab.ui.fragment;

import android.content.Context;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.devlab.R;
import com.devlab.adapter.SuggestionAdapter;
import com.devlab.databinding.FragmentWebBrowserBinding;
import com.devlab.preference.SettingsPreference;
import com.devlab.ui.popup.browserSettings;
import com.devlab.utils.browser.SuggestionHelper;
import com.devlab.utils.browser.Browser;
import com.devlab.ui.popup.ManageEngine;

public class WebBrowserFragment extends Fragment {

    private FragmentWebBrowserBinding binding;
    private Browser browser;
    private SuggestionAdapter suggestionAdapter;
    private boolean settingText = false;
    private static final String HOME_URL = "file:///android_asset/homepage.html";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentWebBrowserBinding.inflate(inflater, container, false);
        String engine = new SettingsPreference(requireContext()).getSearchType();
        setEngineIcon(engine);
        return binding.getRoot();
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initializeBrowser();
        binding.webView.setVisibility(View.VISIBLE);
        binding.webHome.setAlpha(0.6f);
        browser.loadUrl(HOME_URL);
        setupSuggestions();
        setupSearchInput();
        setupReload();
        setupBackButton();
        binding.engineIcon.setOnClickListener(v -> changeEngine(view));

        binding.webHome.setOnClickListener(v -> {
            if (binding.webHome.getAlpha()==1.0f){
                binding.reloadPage.setVisibility(View.INVISIBLE);
                binding.suggestionCard.setVisibility(View.GONE);
                binding.searchInput.setText("Search Anything");
                binding.searchInput.clearFocus();
                binding.searchInput.setGravity(Gravity.CENTER);
                // Hide the keyboard
                InputMethodManager imm = (InputMethodManager) requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(binding.searchInput.getWindowToken(), 0);
                browser.loadUrl(HOME_URL);
                binding.webHome.setAlpha(0.6f);
            }
        });
        binding.webSettings.setOnClickListener(v -> webSettingMenu(view));
    }

    // -----------------------------------------
    // Browser initialization
    // -----------------------------------------
    private void initializeBrowser() {
        binding.webView.setVisibility(View.GONE);
        binding.suggestionCard.setVisibility(View.GONE);
        binding.reloadPage.setVisibility(View.INVISIBLE);
        browser = new Browser(binding.webView, requireContext());
        browser.setListener(new Browser.BrowserListener() {
            @Override
            public void onPageStarted(String url) {
                binding.webView.setVisibility(View.VISIBLE);
                binding.reloadPage.setVisibility(View.VISIBLE);
                if (!binding.searchInput.hasFocus()) showPageUrl(url);
            }
            @Override
            public void onPageFinished(String url) {
                binding.webView.setVisibility(View.VISIBLE);
                binding.reloadPage.setVisibility(View.VISIBLE);
                if (!binding.searchInput.hasFocus()) showPageUrl(url);
                binding.webHome.setAlpha(HOME_URL.equals(url) ? 0.6f : 1.0f);
            }
            @Override
            public void onProgressChanged(int progress) {
                // Progress indicator can be added later.
            }
            @Override
            public void onError(String message) {
                // Error handling can be added later.
                Toast.makeText(requireContext(), "Page could not be loaded, Try Again",Toast.LENGTH_LONG).show();
            }
        });
    }

    // -----------------------------------------
    // Engine Change Popup
    // -----------------------------------------
    private void changeEngine(View anchor){
        ManageEngine.show(requireContext(), anchor, () -> {
            String engine = new SettingsPreference(requireContext()).getSearchType();
            setEngineIcon(engine);
        });
    }
    private void setEngineIcon(String engine){
        switch (engine) {
            case "Bing":
                binding.engineIcon.setImageResource(R.drawable.bing_icon);
                break;

            case "Google":
                binding.engineIcon.setImageResource(R.drawable.google_icon);
                break;

            case "DuckDuckGo":
                binding.engineIcon.setImageResource(R.drawable.duckduckgo_logo);
                break;

            case "Yandex":
                binding.engineIcon.setImageResource(R.drawable.yandex_en);
                break;

            case "Yahoo":
                binding.engineIcon.setImageResource(R.drawable.yahoo_logo);
                break;
        }
    }



    private void webSettingMenu(View anchor){
        browserSettings.show(requireContext(), anchor, ()->{

        });
    }



    // -----------------------------------------
    // Search suggestions
    // -----------------------------------------
    private void setupSuggestions() {

        LinearLayoutManager layoutManager = new LinearLayoutManager(requireContext());
        layoutManager.setReverseLayout(true);
        binding.suggestionList.setLayoutManager(layoutManager);
        suggestionAdapter = new SuggestionAdapter(new SuggestionAdapter.Listener() {
                    @Override
                    public void onSearch(String text) {
                        performSearch(text);
                    }
                    @Override
                    public void onFill(String text) {
                        settingText = true;
                        binding.searchInput.setText(text);
                        binding.searchInput.setSelection(text.length());
                        settingText = false;
                    }
                }
        );
        binding.suggestionList.setAdapter(suggestionAdapter);
    }

    // -----------------------------------------
    // Search input
    // -----------------------------------------
    private void setupSearchInput() {
        //on text change and search suggestion
        binding.searchInput.addTextChangedListener(new android.text.TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {}
                    @Override
                    public void afterTextChanged(android.text.Editable editable) {
                        if (settingText || !binding.searchInput.hasFocus()) return;
                        String text = editable.toString().trim();
                        if (text.isEmpty()) {
                            binding.suggestionCard.setVisibility(View.GONE);
                            return;
                        }
                        String engine = new SettingsPreference(requireContext()).getSearchType();
                        SuggestionHelper.fetch(engine, text, list -> {
                                    if (!isAdded() || binding == null || !binding.searchInput.hasFocus() || !text.equals(binding.searchInput.getText().toString().trim())) return;
                                    suggestionAdapter.submit(list);
                                    binding.suggestionCard.setVisibility(list.isEmpty() ? View.GONE : View.VISIBLE);
                                }
                        );
                    }
                });

        // Focus behavior
        binding.searchInput.setOnFocusChangeListener((v, hasFocus) -> {
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) binding.searchInput.getLayoutParams();
            if (hasFocus) {
                // Move text to the left on focus
                binding.searchInput.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
                // Add left margin
                params.setMarginStart((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 10, requireContext().getResources().getDisplayMetrics()));
                // Display full URL
                String url = browser.getCurrentUrl();
                if (url != null && !url.equals("about:blank")) {
                    settingText = true;
                    binding.searchInput.setText(url);
                    settingText = false;
                    // Select entire URL
                    binding.searchInput.post(() -> binding.searchInput.selectAll());
                }
            } else {
                // Center text
                binding.searchInput.setGravity(Gravity.CENTER);
                params.setMarginStart(0);
                binding.suggestionCard.setVisibility(View.GONE);
                // Hide keyboard
                InputMethodManager imm = (InputMethodManager) requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) {imm.hideSoftInputFromWindow(binding.searchInput.getWindowToken(), 0);}
                // Display hostname
                showPageUrl(browser.getCurrentUrl());
            }
            binding.searchInput.setLayoutParams(params);
        });

        // Submit search
        binding.searchInput.setOnEditorActionListener((tv, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_DOWN)) {
                performSearch(binding.searchInput.getText().toString().trim());
                return true;
            }
            return false;
        });
    }

    // -----------------------------------------
    // Perform search
    // -----------------------------------------
    private void performSearch(String text) {
        if (text == null || text.trim().isEmpty()) return;
        text = text.trim();
        binding.suggestionCard.setVisibility(View.GONE);
        binding.webView.setVisibility(View.VISIBLE);
        binding.reloadPage.setVisibility(View.VISIBLE);
        binding.searchInput.clearFocus();
        browser.load(text);
    }

    // -----------------------------------------
    // Display hostname
    // -----------------------------------------
    private void showPageUrl(String url) {
        if (!isAdded() || binding == null || binding.searchInput.hasFocus()) return;
        if (url == null || url.isEmpty() || url.equals("about:blank")) {
            settingText = true;
            binding.searchInput.setText("");
            settingText = false;
            return;
        }
        String host = Uri.parse(url).getHost();
        if (host != null) {
            if (host.startsWith("www.")) host = host.substring(4);
            settingText = true;
            binding.searchInput.setText(host);
            settingText = false;
        }
    }

    // -----------------------------------------
    // Reload
    // -----------------------------------------
    private void setupReload() {
        binding.reloadPage.setOnClickListener(v -> {if (browser != null) browser.reload();});
    }

    // -----------------------------------------
    // Device back button
    // -----------------------------------------
    private void setupBackButton() {
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        if (!browser.goBack()) {
                            setEnabled(false);
                            requireActivity().getOnBackPressedDispatcher().onBackPressed();
                        }
                    }
                }
        );
    }

    // -----------------------------------------
    // Lifecycle
    // -----------------------------------------
    @Override
    public void onDestroyView() {
        if (browser != null) {
            browser.destroy();
            browser = null;
        }
        binding = null;
        super.onDestroyView();
    }
}

