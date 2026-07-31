package com.ys.vendingif.Service

import android.app.Application
import android.content.Context
import com.android.volley.RequestQueue
import com.android.volley.toolbox.Volley
import com.ys.libvending.YsVendingIF
import com.ys.vendingif.Helper.LocalDataManager
import com.ys.vendingif.Logger.TopExceptionHandler
import com.ys.vendingif.constant.YsAidlKey

class VMRequest : Application() {
    private var requestQueue: RequestQueue? = null

    companion object {
        @Volatile
        private var instance: VMRequest? = null

        lateinit var context: Context

        fun getInstance(): VMRequest {
            return instance!!
        }
    }
    override fun onCreate() {
        super.onCreate()
        context = this
        LocalDataManager.createInstance(this)
        instance = this
        Thread.setDefaultUncaughtExceptionHandler(TopExceptionHandler(instance))
        requestQueue = Volley.newRequestQueue(applicationContext)

        val mapInit = mutableMapOf<String,Any>()
        //Fill in your own package name  applicationId "com.ys.vendingif"
        mapInit.put("PkgName","com.ys.vendingif")
        mapInit.put(YsAidlKey.KEY_DEVICE_SERIPATH_1,"/dev/ttyS1")  //配置主板串口，配置之后，重启生效
        YsVendingIF.getInstance().initialize(applicationContext,mapInit)
    }

    fun getRequestQueue(): RequestQueue {
        return requestQueue!!
    }
}