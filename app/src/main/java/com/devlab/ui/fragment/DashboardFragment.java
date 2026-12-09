package com.devlab.ui.fragment;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.devlab.R;
import com.devlab.databinding.FragmentDashboardBinding;

public class DashboardFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view=  inflater.inflate(R.layout.fragment_dashboard, container, false);

        FragmentDashboardBinding binding = FragmentDashboardBinding.inflate(inflater, container, false);

        binding.welcomeText.setText("Welcome, Developer");
        binding.tasksText.setText("Total tasks: 12");
        binding.notesText.setText("Total notes: 8");
        binding.backendText.setText("Backend: Not connected ");
        binding.aiText.setText("AI service: Unavailable");
        binding.versionText.setText("App version: 0.1");

        return binding.getRoot();
    }
}