package com.ys.vendingif.Fragments.Idle;

import android.content.res.Configuration;
import android.graphics.SurfaceTexture;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.ys.vendingif.Adapter.BannerAdapter;
import com.ys.vendingif.DbModel.Banners;
import com.ys.vendingif.Helper.LanguageConversionHelper;
import com.ys.vendingif.Helper.OpenFragment;
import com.ys.vendingif.Helper.OpenPinPopup;
import com.ys.vendingif.R;
import com.ys.vendingif.databinding.VideoFragmentBinding;


import java.util.Locale;

public class VideoFragment extends Fragment implements LanguageConversionHelper.OnLanguageListener{

    public VideoFragment() {
        // Required empty public constructor
    }
    private VideoFragmentBinding binding;
    private MediaPlayer mediaPlayer;
    private int[] videos = {R.raw.video1, R.raw.video2};
    private int currentIndex = 0;
    private int count = 0;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = VideoFragmentBinding.inflate(inflater, container, false);
        clickedListener();
        initLanguage();
        return binding.getRoot();
    }

    private void clickedListener(){
        binding.venditBtn.setOnClickListener(view -> {
            OpenFragment.moveToProducts(false);
        });

        binding.videoTexture.setSurfaceTextureListener(new TextureView.SurfaceTextureListener() {
            @Override
            public void onSurfaceTextureAvailable(@NonNull SurfaceTexture surface, int width, int height) {
                playVideo(surface);
            }

            @Override public void onSurfaceTextureSizeChanged(@NonNull SurfaceTexture surface, int width, int height) {}
            @Override public boolean onSurfaceTextureDestroyed(@NonNull SurfaceTexture surface) { return true; }
            @Override public void onSurfaceTextureUpdated(@NonNull SurfaceTexture surface) {}
        });

        binding.configBtn.setOnClickListener(view -> {
                if (count == 7) {
                    OpenPinPopup.showPinPopup(getContext());
                    count = 0;
                } else {
                    count++;
                }
        });
    }
    private void playVideo(SurfaceTexture surfaceTexture) {
        try {
            if (mediaPlayer != null) {
                mediaPlayer.release();
            }

            mediaPlayer = new MediaPlayer();

            Uri uri = Uri.parse("android.resource://" + requireContext().getPackageName() + "/" + videos[currentIndex]);

            mediaPlayer.setDataSource(requireContext(), uri);
            mediaPlayer.setSurface(new Surface(surfaceTexture));
            mediaPlayer.setLooping(false); // IMPORTANT: we control loop manually
            mediaPlayer.setScreenOnWhilePlaying(true);

            mediaPlayer.setOnPreparedListener(mp -> mp.start());

            mediaPlayer.setOnCompletionListener(mp -> {
                currentIndex = (currentIndex + 1) % videos.length;
                playVideo(binding.videoTexture.getSurfaceTexture());
            });

            mediaPlayer.prepareAsync();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    //*******************************language conversion**************************************************
    private void initLanguage(){
        LanguageConversionHelper languageConversionHelper = new LanguageConversionHelper();
        languageConversionHelper.setLanguage(binding.getRoot());
        languageConversionHelper.setListener(this);
    }
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        binding = null;
    }

    @Override
    public void onLanguage(String language) {
        Locale locale = new Locale(language);
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.setLocale(locale);
        getActivity().getBaseContext().getResources().updateConfiguration(config, getActivity().getBaseContext().getResources().getDisplayMetrics());
        binding.venditBtn.setText(getContext().getString(R.string.vend_it));
    }
}

