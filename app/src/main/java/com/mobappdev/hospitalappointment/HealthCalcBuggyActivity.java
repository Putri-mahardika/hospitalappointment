package com.mobappdev.hospitalappointment;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.mobappdev.hospitalappointment.databinding.ActivityHealthCalcBuggyBinding;

public class HealthCalcBuggyActivity extends AppCompatActivity {

    private ActivityHealthCalcBuggyBinding binding;
    // CODE SMELL 1: Unused private field
    private String unusedDebugMessage = "Debug 123";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHealthCalcBuggyBinding.inflate(getLayoutInflater());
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
        
        // SECURITY FLAW: Enabling dangerous file access setting
        webSettings.setAllowFileAccessFromFileURLs(true);

        binding.webView.setWebViewClient(new WebViewClient());
        binding.webView.addJavascriptInterface(new WebAppInterface(this), "Android");
        binding.webView.loadUrl("file:///android_asset/health_calc_buggy.html");
    }

    public static class WebAppInterface {
        private final Context mContext;

        WebAppInterface(Context c) {
            mContext = c;
        }

        @JavascriptInterface
        public void showToast(String toast) {
            // THREADING BUG: JavascriptInterface is called on a background thread (JavaBridge).
            // Calling Toast or Activity UI modification directly without runOnUiThread can cause unexpected crashes or UI bugs on some Android versions.
            Toast.makeText(mContext, toast, Toast.LENGTH_SHORT).show();
        }

        @JavascriptInterface
        public void closePage() {
            // THREADING BUG: Calling finish() on background thread without checking if mContext is an Activity on main thread
            if (mContext instanceof Activity) {
                ((Activity) mContext).finish();
            }
        }
    }
}
