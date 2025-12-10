package com.hm.hustmedia;

import android.app.Activity;
import android.os.Handler;
import android.view.View;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;

public class ads_banner {
    private Activity activity;
    private int adViewId;
    private AdView mAdView;
    private Handler handler;
    private Runnable delayedLoad;

    // Thử bind lại nếu cần
    private void bindAdView() {
        if (mAdView == null) {
            mAdView = activity.findViewById(adViewId);
        }
    }
    /**
     * Khởi tạo MobileAds (gọi 1 lần ở Activity chính hoặc Application)
     */
    public static void initializeAds(final Activity activity) {
        MobileAds.initialize(activity, new OnInitializationCompleteListener() {
            @Override
            public void onInitializationComplete(InitializationStatus initializationStatus) {
                // SDK đã sẵn sàng
            }
        });
    }

    /**
     * Constructor: truyền vào Activity và ID của AdView,
     * đồng thời tự động load quảng cáo.
     * @param activity  Activity chứa banner
     * @param adViewId  R.id của AdView trong layout
     */
    public ads_banner(Activity activity, int adViewId) {
        mAdView = activity.findViewById(adViewId);
        handler = new Handler();
        // Tự động tải banner ngay khi khởi tạo
        loadBanner();
    }

    /**
     * Tải banner với cấu hình mặc định
     */
    public void loadBanner() {
        bindAdView();
        if (mAdView != null) {
            AdRequest adRequest = new AdRequest.Builder().build();
            mAdView.loadAd(adRequest);
        }
    }

    /**
     * Ẩn banner (nếu muốn)
     */
    public void hide() {
        bindAdView();
        if (mAdView == null) return;
        // Đảm bảo chạy trên UI thread
        mAdView.post(() -> {
            mAdView.setVisibility(View.GONE);
            // Hủy nếu đang hẹn load lại
            if (delayedLoad != null) {
                handler.removeCallbacks(delayedLoad);
                delayedLoad = null;
            }
        });
    }

    /**
     * Hiện banner (nếu muốn ngay), và sau 30s tự động tải lại
     */
    public void show() {
        bindAdView();
        mAdView.setVisibility(View.VISIBLE);
        // Tải ngay banner mới
        loadBanner();
        // Hủy callback cũ nếu có
        if (delayedLoad != null) {
            handler.removeCallbacks(delayedLoad);
        }
        // Lên lịch load lại sau 30 giây
        delayedLoad = () -> loadBanner();
        handler.postDelayed(delayedLoad, 30000L);
    }

    /**
     * Alias cho hide()
     */
    public void hideAdView() {
        hide();
    }

    /**
     * Alias cho show()
     */
    public void showAdView() {
        show();
    }

    /**
     * Hủy AdView khi Activity bị destroy
     */
    public void destroy() {
        if (mAdView != null) {
            mAdView.destroy();
        }
        if (delayedLoad != null) handler.removeCallbacks(delayedLoad);
    }
}
