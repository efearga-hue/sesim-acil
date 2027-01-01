package tr.sesim.acil

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.webkit.*
import android.widget.Toast
import androidx.webkit.WebViewAssetLoader

class MainActivity : Activity() {
  private lateinit var web: WebView
  override fun onCreate(state: Bundle?) {
    super.onCreate(state)
    web = WebView(this); setContentView(web)
    val assets = WebViewAssetLoader.Builder()
      .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this)).build()
    web.settings.javaScriptEnabled = true
    web.settings.domStorageEnabled = true
    web.settings.mediaPlaybackRequiresUserGesture = false
    web.addJavascriptInterface(object {
      @JavascriptInterface fun set(on: Boolean): Boolean = try {
        val cm = getSystemService(android.hardware.camera2.CameraManager::class.java)
        val id = cm.cameraIdList.first { cm.getCameraCharacteristics(it).get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE) == true }
        cm.setTorchMode(id, on); true
      } catch (e: Exception) { false }
    }, "Fener")
    web.webViewClient = object : WebViewClient() {
      override fun shouldInterceptRequest(v: WebView, r: WebResourceRequest) = assets.shouldInterceptRequest(r.url)
      override fun shouldOverrideUrlLoading(v: WebView, r: WebResourceRequest): Boolean {
        if (!r.isForMainFrame || r.url.host == "appassets.androidplatform.net") return false
        try { startActivity(Intent(Intent.ACTION_VIEW, r.url)) }
        catch (e: Exception) { Toast.makeText(this@MainActivity, "Bunu açacak uygulama yok", Toast.LENGTH_LONG).show() }
        return true
      }
    }
    web.webChromeClient = object : WebChromeClient() {
      override fun onPermissionRequest(r: PermissionRequest) = r.grant(r.resources)
      override fun onGeolocationPermissionsShowPrompt(o: String, c: GeolocationPermissions.Callback) = c.invoke(o, true, false)
    }
    requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), 1)
    web.loadUrl("https://appassets.androidplatform.net/assets/index.html")
  }
  @Deprecated("Deprecated in Java")
  override fun onBackPressed() { if (web.canGoBack()) web.goBack() else super.onBackPressed() }
}
