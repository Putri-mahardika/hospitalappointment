package com.mobappdev.hospitalappointment;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.mobappdev.hospitalappointment.databinding.ActivityFaqHealthBinding;

public class FaqHealthActivity extends AppCompatActivity {

    private ActivityFaqHealthBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFaqHealthBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        setupWebView();
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void setupWebView() {
        WebSettings webSettings = binding.webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setAllowFileAccess(true);

        binding.webView.setWebViewClient(new WebViewClient());
        binding.webView.addJavascriptInterface(new WebAppInterface(this), "Android");
        binding.webView.loadUrl("file:///android_asset/faq_health_helper.html");
    }

    public static class WebAppInterface {
        private final Context mContext;

        WebAppInterface(Context c) {
            mContext = c;
        }

        @JavascriptInterface
        @SuppressWarnings("unused")
        public void showToast(String toast) {
            Toast.makeText(mContext, toast, Toast.LENGTH_SHORT).show();
        }

        @JavascriptInterface
        @SuppressWarnings("unused")
        public void copyToClipboard(String text) {
            ClipboardManager clipboard = (ClipboardManager) mContext.getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                ClipData clip = ClipData.newPlainText("BMI Result", text);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(mContext, "Hasil berhasil disalin ke clipboard!", Toast.LENGTH_SHORT).show();
            }
        }

        @JavascriptInterface
        @SuppressWarnings("unused")
        public void closePage() {
            if (mContext instanceof Activity) {
                ((Activity) mContext).finish();
            }
        }
    }
}
