package com.example.microbrowser;

import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class MainActivity extends Activity {

    private EditText urlEditText;
    private WebView webView;
    private Button backButton;
    private Button nextButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        urlEditText = findViewById(R.id.urlEditText);
        webView = findViewById(R.id.webView);
        backButton = findViewById(R.id.backButton);
        nextButton = findViewById(R.id.nextButton);
        Button goButton = findViewById(R.id.goButton);

        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return false; // Відкривати посилання у цьому WebView
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                urlEditText.setText(url);
                updateNavigationButtons();
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                urlEditText.setText(url);
                updateNavigationButtons();
            }
        });
        webView.setWebChromeClient(new WebChromeClient());

        goButton.setOnClickListener(v -> openEnteredUrl());
        backButton.setOnClickListener(v -> {
            if (webView.canGoBack()) {
                webView.goBack();
            }
            updateNavigationButtons();
        });
        nextButton.setOnClickListener(v -> {
            if (webView.canGoForward()) {
                webView.goForward();
            }
            updateNavigationButtons();
        });

        urlEditText.setOnEditorActionListener((v, actionId, event) -> {
            boolean enterPressed = actionId == EditorInfo.IME_ACTION_GO
                    || actionId == EditorInfo.IME_ACTION_DONE
                    || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN);
            if (enterPressed) {
                openEnteredUrl();
                return true;
            }
            return false;
        });

        // Початкова сторінка
        urlEditText.setText("https://www.google.com");
        webView.loadUrl("https://www.google.com");
        updateNavigationButtons();
    }

    private void openEnteredUrl() {
        String address = urlEditText.getText().toString().trim();

        if (address.isEmpty()) {
            Toast.makeText(this, "Введіть адресу сайту", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!address.startsWith("http://") && !address.startsWith("https://")) {
            address = "https://" + address;
        }

        Uri uri = Uri.parse(address);
        if (uri.getHost() == null) {
            Toast.makeText(this, "Перевірте правильність URL", Toast.LENGTH_SHORT).show();
            return;
        }

        hideKeyboard();
        webView.loadUrl(address);
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(urlEditText.getWindowToken(), 0);
        }
        urlEditText.clearFocus();
    }

    private void updateNavigationButtons() {
        if (webView == null) return;
        backButton.setEnabled(webView.canGoBack());
        nextButton.setEnabled(webView.canGoForward());
        backButton.setAlpha(backButton.isEnabled() ? 1.0f : 0.45f);
        nextButton.setAlpha(nextButton.isEnabled() ? 1.0f : 0.45f);
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
            updateNavigationButtons();
        } else {
            super.onBackPressed();
        }
    }
}
