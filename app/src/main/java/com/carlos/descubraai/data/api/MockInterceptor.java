package com.carlos.descubraai.data.api;

import android.content.Context;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

public class MockInterceptor implements Interceptor {
    private final Context context;
    public MockInterceptor(Context context) { this.context = context.getApplicationContext(); }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        String json = readAsset("events.json");
        return new Response.Builder()
                .code(200)
                .message(json)
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .body(ResponseBody.create(json, MediaType.get("application/json")))
                .build();
    }

    private String readAsset(String name) throws IOException {
        InputStream is = context.getAssets().open(name);
        BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) sb.append(line);
        br.close();
        return sb.toString();
    }
}
