package com.example.spotifyconnectonlegacy;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Build;
import android.util.Base64;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.concurrent.TimeUnit;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLHandshakeException;
import okhttp3.Cache;
import okhttp3.CipherSuite;
import okhttp3.ConnectionSpec;
import okhttp3.TlsVersion;
import java.io.InputStreamReader;
import java.security.KeyStore;
import java.security.Provider;
import java.security.cert.CertificateFactory;
import java.util.Collections;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;
import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import org.conscrypt.Conscrypt;

/** Downloads covers for the activity, queue and playback notification. */
final class ArtworkRequest extends AsyncTask<Void, Void, Bitmap> {
    interface Listener { void finished(Bitmap image, String error); }

    private static OkHttpClient client;
    private static OkHttpClient rsaClient;
    private volatile HttpsURLConnection froyoConnection;
    private final Context context;
    private final String url;
    private final int sampleSize;
    private final Listener listener;
    private volatile Call call;
    private String error;

    private ArtworkRequest(Context context, String url, int sampleSize, Listener listener) {
        this.context = context.getApplicationContext();
        this.url = url;
        this.sampleSize = sampleSize;
        this.listener = listener;
    }

    static ArtworkRequest start(Context context, String url, int sampleSize, Listener listener) {
        ArtworkRequest request = new ArtworkRequest(context, url, sampleSize, listener);
        if (Build.VERSION.SDK_INT >= 11) {
            Api11.execute(request);
        } else {
            request.execute();
        }
        return request;
    }

    private static synchronized OkHttpClient client(Context context) throws Exception {
        if (client != null) return client;
        OkHttpClient.Builder builder = new OkHttpClient.Builder().followSslRedirects(false);
        if (Build.VERSION.SDK_INT < 21) {
            // The receiver uses the same bundled CA roots for its Linux HTTPS connections.
            KeyStore roots = KeyStore.getInstance(KeyStore.getDefaultType());
            roots.load(null, null);
            Provider provider = Conscrypt.newProvider();
            CertificateFactory certificates = CertificateFactory.getInstance("X.509", provider);
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                    context.getAssets().open("cacert.pem"), "US-ASCII"))) {
                String line;
                StringBuilder pem = null;
                int count = 0;
                while ((line = reader.readLine()) != null) {
                    if ("-----BEGIN CERTIFICATE-----".equals(line)) pem = new StringBuilder();
                    else if (pem != null && "-----END CERTIFICATE-----".equals(line)) {
                        byte[] der = Base64.decode(pem.toString(), Base64.DEFAULT);
                        roots.setCertificateEntry("ca-" + count++, certificates.generateCertificate(
                                new ByteArrayInputStream(der)));
                        pem = null;
                    } else if (pem != null) pem.append(line);
                }
                if (count == 0) throw new IOException("앨범 아트 인증서 목록이 비어 있습니다.");
            }
            TrustManagerFactory factory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            factory.init(roots);
            X509TrustManager trust = (X509TrustManager) factory.getTrustManagers()[0];
            SSLContext tls = SSLContext.getInstance("TLS", provider);
            tls.init(null, new TrustManager[]{trust}, null);
            builder.sslSocketFactory(tls.getSocketFactory(), trust);
            builder.protocols(Collections.singletonList(Protocol.HTTP_1_1));
        }
        // All artwork consumers share the HTTP cache and its freshness rules.
        File cache = context.getCacheDir();
        if (cache != null) {
            int mib = Build.VERSION.SDK_INT < 16 ? 4 : 12;
            builder.cache(new Cache(new File(cache, "album-art"), mib * 1024L * 1024L));
        }
        client = builder.callTimeout(15, TimeUnit.SECONDS).build();
        return client;
    }

    @android.annotation.TargetApi(11)
    private static final class Api11 {
        static void execute(ArtworkRequest request) {
            request.executeOnExecutor(THREAD_POOL_EXECUTOR);
        }
    }

    // Ask dual-certificate CDNs for an RSA chain on older Android validators.
    // Both clients use the same CA store, hostname checks and HTTP cache.
    private static synchronized OkHttpClient rsaClient(OkHttpClient base) {
        if (rsaClient == null) {
            ConnectionSpec spec = new ConnectionSpec.Builder(ConnectionSpec.MODERN_TLS)
                    .tlsVersions(TlsVersion.TLS_1_2)
                    .cipherSuites(CipherSuite.TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256,
                            CipherSuite.TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384)
                    .build();
            rsaClient = base.newBuilder().connectionSpecs(Collections.singletonList(spec)).build();
        }
        return rsaClient;
    }

    @Override protected Bitmap doInBackground(Void... ignored) {
        try {
            if (!url.startsWith("https://") || isCancelled()) return null;
            int sdk = Build.VERSION.SDK_INT;
            if (sdk < 9) return downloadFroyo();
            OkHttpClient base = client(context);
            if (sdk >= 21) return download(base);
            boolean rsaFirst = sdk < 16;
            try {
                return download(rsaFirst ? rsaClient(base) : base);
            } catch (SSLHandshakeException failed) {
                if (isCancelled()) return null;
                return download(rsaFirst ? base : rsaClient(base));
            }
        } catch (Exception | LinkageError failure) {
            error = failure.getMessage();
            if (error == null) error = failure.getClass().getSimpleName();
            return null;
        }
    }

    private Bitmap download(OkHttpClient http) throws IOException {
        call = http.newCall(new Request.Builder().url(url).build());
        if (isCancelled()) return null;
        try (Response response = call.execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new IOException("HTTP " + response.code());
            }
            return decode(response.body().byteStream());
        }
    }

    // OkHttp 3 requires API 9. Never follow a redirect to cleartext on Froyo.
    private Bitmap downloadFroyo() throws IOException {
        HttpsURLConnection connection = (HttpsURLConnection) new URL(url).openConnection();
        froyoConnection = connection;
        try {
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(8000);
            connection.setReadTimeout(10000);
            if (isCancelled()) return null;
            int status = connection.getResponseCode();
            if (status != 200) throw new IOException("HTTP " + status);
            try (InputStream in = connection.getInputStream()) {
                return decode(in);
            }
        } finally {
            froyoConnection = null;
            connection.disconnect();
        }
    }

    private Bitmap decode(InputStream stream) throws IOException {
        if (isCancelled()) return null;
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sampleSize;
        if (Build.VERSION.SDK_INT < 16) options.inPreferredConfig = Bitmap.Config.RGB_565;
        Bitmap bitmap = BitmapFactory.decodeStream(stream, null, options);
        if (bitmap == null) throw new IOException("Invalid artwork image");
        return bitmap;
    }

    @Override protected void onPostExecute(Bitmap bitmap) { listener.finished(bitmap, error); }

    void stop() {
        cancel(true);
        Call pending = call;
        if (pending != null) pending.cancel();
        HttpsURLConnection connection = froyoConnection;
        if (connection != null) connection.disconnect();
    }
}
