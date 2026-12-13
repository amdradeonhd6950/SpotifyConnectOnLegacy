package com.example.spotifyconnectonlegacy;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Build;
import android.util.Base64;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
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
        request.executeOnExecutor(THREAD_POOL_EXECUTOR);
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
        client = builder.build();
        return client;
    }

    @Override protected Bitmap doInBackground(Void... ignored) {
        try {
            if (!url.startsWith("https://") || isCancelled()) return null;
            call = client(context).newCall(new Request.Builder().url(url).build());
            if (isCancelled()) return null;
            try (Response response = call.execute()) {
                if (!response.isSuccessful() || response.body() == null) {
                    throw new IOException("HTTP " + response.code());
                }
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inSampleSize = sampleSize;
                return BitmapFactory.decodeStream(response.body().byteStream(), null, options);
            }
        } catch (Exception | LinkageError failure) {
            error = failure.getMessage();
            return null;
        }
    }

    @Override protected void onPostExecute(Bitmap bitmap) { listener.finished(bitmap, error); }

    void stop() {
        cancel(true);
        Call pending = call;
        if (pending != null) pending.cancel();
    }
}
