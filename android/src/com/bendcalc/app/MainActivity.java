package com.bendcalc.app;

import android.app.Activity;
import android.content.ClipData;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Self-contained offline Android host for Bend Angle Calculator.
 * Tuned for Samsung Galaxy Z Fold 7 (seamless cover/main fold & unfold without reload,
 * native Android Share Sheet + Downloads saving for JPG/ZIP, and Camera/Photo Picker support).
 */
public class MainActivity extends Activity {
    private static final int REQ_FILE_CHOOSER = 1001;

    private WebView webView;
    private ValueCallback<Uri[]> filePathCallback;
    private Uri pendingCameraUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#0b1219"));
        root.setFitsSystemWindows(true);

        webView = new WebView(this);
        webView.setBackgroundColor(Color.parseColor("#0b1219"));
        webView.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        s.setAllowFileAccessFromFileURLs(true);
        s.setAllowUniversalAccessFromFileURLs(true);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        s.setMediaPlaybackRequiresUserGesture(false);

        webView.addJavascriptInterface(new AndroidBridge(), "AndroidBridge");
        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (filePathCallback != null) {
                    filePathCallback.onReceiveValue(null);
                }
                filePathCallback = callback;
                pendingCameraUri = null;

                List<Intent> extraIntents = new ArrayList<>();
                boolean wantCapture = params != null && params.isCaptureEnabled();
                try {
                    File camDir = new File(getCacheDir(), "camera");
                    if (!camDir.exists()) camDir.mkdirs();
                    String name = "photo_" + System.currentTimeMillis() + ".jpg";
                    File photoFile = new File(camDir, name);
                    if (!photoFile.exists()) photoFile.createNewFile();
                    Uri camUri = new Uri.Builder()
                            .scheme("content")
                            .authority(ExportFileProvider.AUTHORITY)
                            .appendPath("camera")
                            .appendPath(name)
                            .build();
                    Intent camIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                    camIntent.putExtra(MediaStore.EXTRA_OUTPUT, camUri);
                    camIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                    if (camIntent.resolveActivity(getPackageManager()) != null) {
                        pendingCameraUri = camUri;
                        if (wantCapture) {
                            startActivityForResult(camIntent, REQ_FILE_CHOOSER);
                            return true;
                        }
                        extraIntents.add(camIntent);
                    }
                } catch (Exception ignored) {
                }

                Intent pickIntent = new Intent(Intent.ACTION_GET_CONTENT);
                pickIntent.addCategory(Intent.CATEGORY_OPENABLE);
                pickIntent.setType("image/*");
                pickIntent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);

                Intent chooser = Intent.createChooser(pickIntent, "Select Field Photo");
                if (!extraIntents.isEmpty()) {
                    chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, extraIntents.toArray(new Intent[0]));
                }
                try {
                    startActivityForResult(chooser, REQ_FILE_CHOOSER);
                    return true;
                } catch (Exception e) {
                    filePathCallback = null;
                    return false;
                }
            }
        });

        root.addView(webView);
        setContentView(root);
        webView.loadUrl("file:///android_asset/www/index.html");
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQ_FILE_CHOOSER || filePathCallback == null) return;

        Uri[] results = null;
        if (resultCode == Activity.RESULT_OK) {
            if (data != null && data.getClipData() != null) {
                ClipData clip = data.getClipData();
                results = new Uri[clip.getItemCount()];
                for (int i = 0; i < clip.getItemCount(); i++) {
                    results[i] = clip.getItemAt(i).getUri();
                }
            } else if (data != null && data.getData() != null) {
                results = new Uri[]{data.getData()};
            } else if (pendingCameraUri != null) {
                results = new Uri[]{pendingCameraUri};
            }
        }
        filePathCallback.onReceiveValue(results);
        filePathCallback = null;
        pendingCameraUri = null;
    }

    @Override
    public void onBackPressed() {
        if (webView != null) {
            webView.evaluateJavascript(
                    "(function(){var m=document.getElementById('fsModal');if(m&&!m.hidden){m.hidden=true;return 'closed';}return 'pass';})()",
                    value -> {
                        if (value == null || !value.contains("closed")) {
                            MainActivity.super.onBackPressed();
                        }
                    });
        } else {
            super.onBackPressed();
        }
    }

    private class AndroidBridge {
        @JavascriptInterface
        public void shareBase64(final String base64Data, final String rawFilename, final String mimeType, final String title) {
            runOnUiThread(() -> {
                try {
                    byte[] bytes = Base64.decode(base64Data, Base64.DEFAULT);
                    String safeName = (rawFilename == null || rawFilename.trim().isEmpty())
                            ? "bend-export.bin"
                            : rawFilename.replaceAll("[^A-Za-z0-9._-]", "_");
                    String mime = (mimeType == null || mimeType.trim().isEmpty())
                            ? "application/octet-stream"
                            : mimeType;

                    // 1. Save a persistent copy to Android Downloads/BendAngleCalculator (API 29+)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        try {
                            ContentValues cv = new ContentValues();
                            cv.put(MediaStore.Downloads.DISPLAY_NAME, safeName);
                            cv.put(MediaStore.Downloads.MIME_TYPE, mime);
                            cv.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/BendAngleCalculator");
                            ContentResolver cr = getContentResolver();
                            Uri dlUri = cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                            if (dlUri != null) {
                                try (OutputStream os = cr.openOutputStream(dlUri)) {
                                    if (os != null) os.write(bytes);
                                }
                            }
                        } catch (Exception ignored) {
                        }
                    }

                    // 2. Write to cache/exports and open native Android Share Sheet
                    File expDir = new File(getCacheDir(), "exports");
                    if (!expDir.exists()) expDir.mkdirs();
                    File outFile = new File(expDir, safeName);
                    try (FileOutputStream fos = new FileOutputStream(outFile)) {
                        fos.write(bytes);
                    }

                    Uri contentUri = new Uri.Builder()
                            .scheme("content")
                            .authority(ExportFileProvider.AUTHORITY)
                            .appendPath("exports")
                            .appendPath(safeName)
                            .build();

                    Intent send = new Intent(Intent.ACTION_SEND);
                    send.setType(mime);
                    send.putExtra(Intent.EXTRA_STREAM, contentUri);
                    send.putExtra(Intent.EXTRA_SUBJECT, title != null ? title : safeName);
                    send.setClipData(ClipData.newRawUri(safeName, contentUri));
                    send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    startActivity(Intent.createChooser(send, title != null ? title : "Share " + safeName));
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "Export failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        }
    }
}
