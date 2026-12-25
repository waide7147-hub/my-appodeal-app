package bookofjokes.app

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.appodeal.ads.Appodeal
import com.appodeal.ads.BannerCallbacks
import com.appodeal.ads.InterstitialCallbacks
import com.appodeal.ads.initializing.ApdInitializationCallback
import com.appodeal.ads.initializing.ApdInitializationError

class MainActivity : AppCompatActivity() {

    private val appKey = "c643eb719e3b3556ce7e04db242b0fcfd1db78e752054bea"
    private var isAutoRefreshing = false
    private var refreshCount = 0

    // Har 15 seconds (15000 ms) mein ads refresh honge
    private val refreshIntervalMs = 15000L

    private lateinit var tvStatus: TextView
    private lateinit var btnToggleRefresh: Button
    private val refreshHandler = Handler(Looper.getMainLooper())

    private val autoRefreshRunnable = object : Runnable {
        override fun run() {
            if (!isAutoRefreshing) return

            refreshCount++
            updateStatus("Auto-Refreshing (#$refreshCount)...")

            // 1. Banner refresh karein
            Appodeal.hide(this@MainActivity, Appodeal.BANNER_BOTTOM)
            Appodeal.cache(this@MainActivity, Appodeal.BANNER)
            Appodeal.show(this@MainActivity, Appodeal.BANNER_BOTTOM)

            // 2. Interstitial ad load hai toh show karein, warna next ad cache karein
            if (Appodeal.isLoaded(Appodeal.INTERSTITIAL)) {
                Appodeal.show(this@MainActivity, Appodeal.INTERSTITIAL)
            } else {
                Appodeal.cache(this@MainActivity, Appodeal.INTERSTITIAL)
            }

            // Agla refresh 15 second baad schedule karein
            refreshHandler.postDelayed(this, refreshIntervalMs)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)
        btnToggleRefresh = findViewById(R.id.btnToggleRefresh)

        updateStatus("Starting SDK...")

        Handler(Looper.getMainLooper()).postDelayed({
            initAppodeal()
        }, 800)

        // One-Click Start / Stop Auto Refresh button
        btnToggleRefresh.setOnClickListener {
            if (!isAutoRefreshing) {
                isAutoRefreshing = true
                btnToggleRefresh.text = "Stop Auto Refresh Ads"
                refreshHandler.post(autoRefreshRunnable)
            } else {
                isAutoRefreshing = false
                btnToggleRefresh.text = "Start Auto Refresh Ads (1 Click)"
                refreshHandler.removeCallbacks(autoRefreshRunnable)
                updateStatus("Auto-Refresh Stopped")
            }
        }
    }

    private fun initAppodeal() {
        Appodeal.setTesting(false)

        Appodeal.setBannerCallbacks(object : BannerCallbacks {
            override fun onBannerLoaded(height: Int, isPrecache: Boolean) {
                runOnUiThread {
                    Appodeal.show(this@MainActivity, Appodeal.BANNER_BOTTOM)
                }
            }
            override fun onBannerFailedToLoad() {}
            override fun onBannerShown() {}
            override fun onBannerShowFailed() {}
            override fun onBannerClicked() {}
            override fun onBannerExpired() {}
        })

        Appodeal.setInterstitialCallbacks(object : InterstitialCallbacks {
            override fun onInterstitialLoaded(isPrecache: Boolean) {}
            override fun onInterstitialFailedToLoad() {}
            override fun onInterstitialShown() {}
            override fun onInterstitialShowFailed() {}
            override fun onInterstitialClicked() {}
            override fun onInterstitialClosed() {
                // Ad band hote hi agla ad turant load/cache karein
                Appodeal.cache(this@MainActivity, Appodeal.INTERSTITIAL)
            }
            override fun onInterstitialExpired() {}
        })

        val adTypes = Appodeal.BANNER or Appodeal.INTERSTITIAL
        Appodeal.initialize(this, appKey, adTypes, object : ApdInitializationCallback {
            override fun onInitializationFinished(errors: List<ApdInitializationError>?) {
                runOnUiThread {
                    if (errors.isNullOrEmpty()) {
                        updateStatus("SDK Ready! Tap button to start")
                        Appodeal.show(this@MainActivity, Appodeal.BANNER_BOTTOM)
                    } else {
                        updateStatus("Init Error: ${errors.joinToString()}")
                    }
                }
            }
        })
    }

    private fun updateStatus(note: String) {
        tvStatus.text = "Refreshes: $refreshCount | $note"
    }

    override fun onDestroy() {
        super.onDestroy()
        refreshHandler.removeCallbacks(autoRefreshRunnable)
    }
}
