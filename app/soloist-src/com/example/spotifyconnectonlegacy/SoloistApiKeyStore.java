package com.example.spotifyconnectonlegacy;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Base64;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;

/** Stores the user's Soloist API key in app-private storage, encrypted with Android Keystore on API 23+. */
public final class SoloistApiKeyStore {
    private static final String PREFERENCES = "soloist_credentials";
    private static final String KEY_CIPHERTEXT = "api_key_ciphertext";
    private static final String KEY_LEGACY = "api_key_private";

    private SoloistApiKeyStore() { }

    public static boolean hasSavedKey(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
        return preferences.contains(Build.VERSION.SDK_INT >= 23 ? KEY_CIPHERTEXT : KEY_LEGACY);
    }

    public static String read(Context context) throws Exception {
        SharedPreferences preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
        if (Build.VERSION.SDK_INT < 23) return preferences.getString(KEY_LEGACY, "");
        String encoded = preferences.getString(KEY_CIPHERTEXT, "");
        return encoded.length() == 0 ? "" : Api23Crypto.decrypt(encoded);
    }

    public static void save(Context context, String apiKey) throws Exception {
        SharedPreferences preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
        boolean saved;
        if (Build.VERSION.SDK_INT < 23) {
            saved = preferences.edit().putString(KEY_LEGACY, apiKey).commit();
        } else {
            saved = preferences.edit()
                    .putString(KEY_CIPHERTEXT, Api23Crypto.encrypt(apiKey))
                    .commit();
        }
        if (!saved) throw new java.io.IOException("API 키를 앱 저장소에 기록하지 못했습니다.");
    }

    public static void clear(Context context) throws Exception {
        SharedPreferences preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
        if (!preferences.edit().remove(KEY_CIPHERTEXT).remove(KEY_LEGACY).commit()) {
            throw new java.io.IOException("저장된 API 키를 삭제하지 못했습니다.");
        }
        if (Build.VERSION.SDK_INT >= 23) Api23Crypto.deleteKey();
    }

    @TargetApi(23)
    private static final class Api23Crypto {
        private static final String KEYSTORE_ALIAS = "spotify_soloist_api_key";
        private static final String ANDROID_KEYSTORE = "AndroidKeyStore";

        static String encrypt(String value) throws Exception {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey());
            byte[] iv = cipher.getIV();
            byte[] ciphertext = cipher.doFinal(value.getBytes(StandardCharsets.UTF_8));
            ByteArrayOutputStream payload = new ByteArrayOutputStream(iv.length + ciphertext.length);
            payload.write(iv);
            payload.write(ciphertext);
            return Base64.encodeToString(payload.toByteArray(), Base64.NO_WRAP);
        }

        static String decrypt(String encoded) throws Exception {
            byte[] payload = Base64.decode(encoded, Base64.NO_WRAP);
            if (payload.length <= 12) throw new IllegalStateException("저장된 API 키 데이터가 손상되었습니다.");

            byte[] iv = new byte[12];
            byte[] ciphertext = new byte[payload.length - iv.length];
            System.arraycopy(payload, 0, iv, 0, iv.length);
            System.arraycopy(payload, iv.length, ciphertext, 0, ciphertext.length);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), new GCMParameterSpec(128, iv));
            return new String(cipher.doFinal(ciphertext), StandardCharsets.UTF_8);
        }

        static void deleteKey() throws Exception {
            KeyStore keyStore = KeyStore.getInstance(ANDROID_KEYSTORE);
            keyStore.load(null);
            if (keyStore.containsAlias(KEYSTORE_ALIAS)) keyStore.deleteEntry(KEYSTORE_ALIAS);
        }

        private static SecretKey getOrCreateKey() throws Exception {
            KeyStore keyStore = KeyStore.getInstance(ANDROID_KEYSTORE);
            keyStore.load(null);
            if (keyStore.containsAlias(KEYSTORE_ALIAS)) {
                return (SecretKey) keyStore.getKey(KEYSTORE_ALIAS, null);
            }

            KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE);
            KeyGenParameterSpec specification = new KeyGenParameterSpec.Builder(
                    KEYSTORE_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setRandomizedEncryptionRequired(true)
                    .build();
            generator.init(specification);
            return generator.generateKey();
        }
    }
}
