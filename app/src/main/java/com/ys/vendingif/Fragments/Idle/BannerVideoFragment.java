package com.ys.vendingif.Fragments.Idle;

import android.content.res.Configuration;
import android.graphics.SurfaceTexture;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ys.vendingif.Adapter.BannerAdapter;
import com.ys.vendingif.DbModel.Banners;
import com.ys.vendingif.Helper.LanguageConversionHelper;
import com.ys.vendingif.Helper.OpenFragment;
import com.ys.vendingif.Helper.OpenPinPopup;
import com.ys.vendingif.R;
import com.ys.vendingif.databinding.BannerFragmentBinding;
import com.ys.vendingif.databinding.BannerVideoFragmentBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


public class BannerVideoFragment extends Fragment implements LanguageConversionHelper.OnLanguageListener{

    public BannerVideoFragment() {
        // Required empty public constructor
    }
    private BannerVideoFragmentBinding binding;

    Handler handler;
    Runnable runnable;
    private MediaPlayer mediaPlayer;
    private int[] videos = {R.raw.video1, R.raw.video2};
    private int currentIndex = 0;

    private int count = 0;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = BannerVideoFragmentBinding.inflate(inflater, container, false);

        clickedListener();
        imagesSliderPlay();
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
    private void imagesSliderPlay() {
        if (!isAdded() || getActivity() == null) return;

//        List<Banners> banners = dbHandler.getBannersByLayoutName("banner");
        List<Banners> banners = new ArrayList<>();
        Banners banners1 = new Banners();
        banners1.setImageUrl(R.drawable.banner_demo);
        banners.add(banners1);
//        if (banners == null || banners.isEmpty()) {
//            recBanner.setVisibility(View.GONE);
//            return;
//        }

        binding.recBanner.setVisibility(View.VISIBLE);

        LinearLayoutManager layoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.HORIZONTAL, false);
        binding.recBanner.setLayoutManager(layoutManager);

        BannerAdapter adapter = new BannerAdapter(getActivity(), banners);
        binding.recBanner.setAdapter(adapter);


        // Optional: Smooth auto-scroll
        startAutoScroll( binding.recBanner, banners.size());

    }

    private void startAutoScroll(RecyclerView recyclerView, int itemCount) {
        final int scrollInterval = 2000; // 2 seconds
        handler = new Handler(Looper.getMainLooper());
        final LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();

        runnable = new Runnable() {
            int currentPosition = 0;
            boolean resetting = false;

            @Override
            public void run() {
                if (itemCount == 0 || layoutManager == null) return;

                currentPosition = layoutManager.findFirstVisibleItemPosition();

                if (currentPosition == RecyclerView.NO_POSITION) {
                    handler.postDelayed(this, scrollInterval);
                    return;
                }

                // Move to next item normally
                int nextPosition = currentPosition + 1;

                if (nextPosition < itemCount) {
                    recyclerView.smoothScrollToPosition(nextPosition);
                } else {
                    resetting = true;
                    recyclerView.scrollToPosition(0);
                }

                handler.postDelayed(this, scrollInterval);
            }
        };

        handler.postDelayed(runnable, scrollInterval);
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
        handler.removeCallbacks(runnable);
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

