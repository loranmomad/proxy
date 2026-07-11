package com.example.myproxy
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.*
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.InetSocketAddress
import java.net.Proxy
import java.util.concurrent.TimeUnit
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val etHost = findViewById<EditText>(R.id.etHost)
        val etPort = findViewById<EditText>(R.id.etPort)
        val etUrl = findViewById<EditText>(R.id.etUrl)
        val btn = findViewById<Button>(R.id.btnTest)
        val tv = findViewById<TextView>(R.id.tvStatus)
        btn.setOnClickListener {
            val host = etHost.text.toString().trim()
            val port = etPort.text.toString().toIntOrNull()
            val url = etUrl.text.toString().trim()
            if (host.isEmpty() || port == null) { Toast.makeText(this,"Fill host/port",Toast.LENGTH_SHORT).show(); return@setOnClickListener }
            tv.text = "Connecting via $host:$port ..."
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val proxy = Proxy(Proxy.Type.HTTP, InetSocketAddress(host, port))
                    val client = OkHttpClient.Builder().proxy(proxy).connectTimeout(10,TimeUnit.SECONDS).readTimeout(10,TimeUnit.SECONDS).build()
                    val resp = client.newCall(Request.Builder().url(url).build()).execute()
                    val body = resp.body?.string()?.take(2000) ?: "No body"
                    withContext(Dispatchers.Main){ tv.text = "Code ${resp.code}\n$body" }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main){ tv.text = "Failed: ${e.message}" }
                }
            }
        }
    }
}
