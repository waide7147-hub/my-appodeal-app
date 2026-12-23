package com.sir.racing.stunttruckracingsimulator

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.appodeal.ads.Appodeal
import com.appodeal.ads.RewardedVideoCallbacks
import com.appodeal.ads.initializing.ApdInitializationCallback
import com.appodeal.ads.initializing.ApdInitializationError

class MainActivity : AppCompatActivity() {

    private val appKey = "8e45c24c34e83b51735ec9a5278a2fed6322ad6e5dd2f78c"
    private var coins = 0
    private lateinit var tvStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        Thread.setDefaultUncaughtExceptionHandler { _, throwable ->
            val crashText = android.util.Log.getStackTraceString(throwable)
            Handler(Looper.getMainLooper()).post {
                val tv = TextView(this).apply {
                    text = "CRASH LOG:\n$crashText"
                    setPadding(32, 32, 32, 32)
                    setTextIsSelectable(true)
                }
                setContentView(ScrollView(this).apply { addView(tv) })
            }
        }

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)
        val btnInterstitial = findViewById<Button>(R.id.btnShowInterstitial)
        val btnRewarded = findViewById<Button>(R.id.btnShowRewarded)

        updateStatus("Starting SDK...")

        Handler(Looper.getMainLooper()).postDelayed({
            initAppodeal()
        }, 1000)

        btnInterstitial.setOnClickListener {
            if (Appodeal.isLoaded(Appodeal.INTERSTITIAL)) {
                Appodeal.show(this, Appodeal.INTERSTITIAL)
            } else {
                Toast.makeText(this, "Interstitial still loading...", Toast.LENGTH_SHORT).show()
            }
        }

        btnRewarded.setOnClickListener {
            if (Appodeal.isLoaded(Appodeal.REWARDED_VIDEO)) {
                Appodeal.show(this, Appodeal.REWARDED_VIDEO)
            } else {
                Toast.makeText(this, "Rewarded ad still loading...", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun initAppodeal() {
        try {
            if (appKey == "8e45c24c34e83b51735ec9a5278a2fed6322ad6e5dd2f78c" || appKey.isBlank()) {
                updateStatus("Set your real Appodeal App Key in MainActivity.kt")
                return
            }

            Appodeal.setTesting(true)

            val adTypes = Appodeal.BANNER or Appodeal.INTERSTITIAL or Appodeal.REWARDED_VIDEO
            Appodeal.initialize(this, appKey, adTypes, object : ApdInitializationCallback {
                override fun onInitializationFinished(errors: List<ApdInitializationError>?) {
                    runOnUiThread {
                        if (!errors.isNullOrEmpty()) {
                            updateStatus("Init warning: ${errors.joinToString()}")
                        } else {
                            updateStatus("SDK Ready!")
                        }
                        Appodeal.show(this@MainActivity, Appodeal.BANNER_BOTTOM)
                    }
                }
            })

            Appodeal.setRewardedVideoCallbacks(object : RewardedVideoCallbacks {
                override fun onRewardedVideoLoaded(isPrecache: Boolean) {}
                override fun onRewardedVideoFailedToLoad() {}
                override fun onRewardedVideoShown() {}
                override fun onRewardedVideoShowFailed() {}
                override fun onRewardedVideoClicked() {}
                override fun onRewardedVideoClosed(finished: Boolean) {}
                override fun onRewardedVideoExpired() {}

                override fun onRewardedVideoFinished(amount: Double, name: String?) {
                    runOnUiThread {
                        coins += 10
                        updateStatus("Reward earned!")
                    }
                }
            })
        } catch (t: Throwable) {
            updateStatus("Init Error: ${t.message}")
        }
    }

    private fun updateStatus(note: String) {
        tvStatus.text = "Coins: $coins | $note"
    }
}
