package com.sir.racing.stunttruckracingsimulator

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.appodeal.ads.Appodeal
import com.appodeal.ads.BannerCallbacks
import com.appodeal.ads.InterstitialCallbacks
import com.appodeal.ads.RewardedVideoCallbacks
import com.appodeal.ads.initializing.ApdInitializationCallback
import com.appodeal.ads.initializing.ApdInitializationError

class MainActivity : AppCompatActivity() {

    private val appKey = "8e45c24c34e83b51735e63384a0b857e6163434565584785"
    private var coins = 0
    private lateinit var tvStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)
        val btnInterstitial = findViewById<Button>(R.id.btnShowInterstitial)
        val btnRewarded = findViewById<Button>(R.id.btnShowRewarded)

        updateStatus("Starting SDK...")

        Handler(Looper.getMainLooper()).postDelayed({
            initAppodeal()
        }, 800)

        btnInterstitial.setOnClickListener {
            if (Appodeal.isLoaded(Appodeal.INTERSTITIAL)) {
                Appodeal.show(this, Appodeal.INTERSTITIAL)
            } else {
                Toast.makeText(this, "Interstitial not loaded yet", Toast.LENGTH_SHORT).show()
            }
        }

        btnRewarded.setOnClickListener {
            if (Appodeal.isLoaded(Appodeal.REWARDED_VIDEO)) {
                Appodeal.show(this, Appodeal.REWARDED_VIDEO)
            } else {
                Toast.makeText(this, "Rewarded not loaded yet", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun initAppodeal() {
        Appodeal.setTesting(true)

        Appodeal.setBannerCallbacks(object : BannerCallbacks {
            override fun onBannerLoaded(height: Int, isPrecache: Boolean) {
                runOnUiThread {
                    updateStatus("Banner Loaded!")
                    Appodeal.show(this@MainActivity, Appodeal.BANNER_BOTTOM)
                }
            }
            override fun onBannerFailedToLoad() {
                runOnUiThread { updateStatus("Banner Failed to Load") }
            }
            override fun onBannerShown() {}
            override fun onBannerShowFailed() {}
            override fun onBannerClicked() {}
            override fun onBannerExpired() {}
        })

        Appodeal.setInterstitialCallbacks(object : InterstitialCallbacks {
            override fun onInterstitialLoaded(isPrecache: Boolean) {
                runOnUiThread { updateStatus("Interstitial Ready!") }
            }
            override fun onInterstitialFailedToLoad() {
                runOnUiThread { updateStatus("Interstitial Failed to Load") }
            }
            override fun onInterstitialShown() {}
            override fun onInterstitialShowFailed() {}
            override fun onInterstitialClicked() {}
            override fun onInterstitialClosed() {}
            override fun onInterstitialExpired() {}
        })

        Appodeal.setRewardedVideoCallbacks(object : RewardedVideoCallbacks {
            override fun onRewardedVideoLoaded(isPrecache: Boolean) {
                runOnUiThread { updateStatus("Rewarded Video Ready!") }
            }
            override fun onRewardedVideoFailedToLoad() {
                runOnUiThread { updateStatus("Rewarded Failed to Load") }
            }
            override fun onRewardedVideoShown() {}
            override fun onRewardedVideoShowFailed() {}
            override fun onRewardedVideoClicked() {}
            override fun onRewardedVideoClosed(finished: Boolean) {}
            override fun onRewardedVideoExpired() {}
            override fun onRewardedVideoFinished(amount: Double, currency: String) {
                runOnUiThread {
                    coins += 10
                    updateStatus("Reward earned!")
                }
            }
        })

        val adTypes = Appodeal.BANNER or Appodeal.INTERSTITIAL or Appodeal.REWARDED_VIDEO
        Appodeal.initialize(this, appKey, adTypes, object : ApdInitializationCallback {
            override fun onInitializationFinished(errors: List<ApdInitializationError>?) {
                runOnUiThread {
                    if (!errors.isNullOrEmpty()) {
                        updateStatus("Init Error: ${errors.joinToString()}")
                    } else {
                        updateStatus("SDK Ready! Requesting ads...")
                    }
                }
            }
        })
    }

    private fun updateStatus(note: String) {
        tvStatus.text = "Coins: $coins | $note"
    }
}
