package com.ys.vendingif.Fragments

import android.R
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.NavOptions
import com.bumptech.glide.Glide
import com.ys.vendingif.Activities.VenditMainActivity.navController
import com.ys.vendingif.Fragments.Base.BaseFragment
import com.ys.vendingif.databinding.ItemDispensingFragmentBinding


class ItemDispensingFragment : BaseFragment() {
    lateinit var binding: ItemDispensingFragmentBinding
    lateinit var handler : Handler
    lateinit var runnable : Runnable
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = ItemDispensingFragmentBinding.inflate(inflater)
        initView()
        clickedListener()
        return binding.root
    }
    private fun initView(){
        Glide.with(this)
            .asGif()
            .load(com.ys.vendingif.R.drawable.dispense_img_gf)
            .skipMemoryCache(true)
            .into(binding.dispenseImg);
    }
    private fun clickedListener(){
        handler = Handler(Looper.getMainLooper());
        runnable = Runnable {
            moveFragment()
        }
        handler.postDelayed(runnable,8000)
    }
    private fun moveFragment() {
        val navOptions: NavOptions = NavOptions.Builder()
            .setEnterAnim(com.ys.vendingif.R.anim.slide_from_right_to_left)
            .setPopUpTo(com.ys.vendingif.R.id.itemDispensingFragment, true) // remove current fragment
            .build()
        navController.navigate(com.ys.vendingif.R.id.thankYouFragment, null, navOptions)
    }
    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(runnable);
        Glide.with(this).clear(binding.dispenseImg);
    }
}