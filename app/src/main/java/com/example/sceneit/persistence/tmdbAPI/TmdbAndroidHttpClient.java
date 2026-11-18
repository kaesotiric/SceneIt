package com.example.sceneit.persistence.tmdbAPI;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import uk.co.conoregan.themoviedbapi.model.core.responses.TmdbResponseException;
import uk.co.conoregan.themoviedbapi.tools.TmdbException;
import uk.co.conoregan.themoviedbapi.tools.TmdbRequest;
import uk.co.conoregan.themoviedbapi.tools.TmdbRequestExecutor;
import uk.co.conoregan.themoviedbapi.tools.TmdbResponse;

// sends requests with HttpURLConnection, which android has.
// the library's default client uses java.net.http, which only exists on desktop java and crashes on android.
public class TmdbAndroidHttpClient implements TmdbRequestExecutor {
    private static final int CONNECT_TIMEOUT_MS = 10_000; // same limits as the library's own client
    private static final int READ_TIMEOUT_MS = 30_000;

    private final String apiKey;

    public TmdbAndroidHttpClient(String apiKey){
        this.apiKey = apiKey;
    }

    // sends one request to tmdb and hands back the status code and json body
    @Override
    public TmdbResponse execute(TmdbRequest request) throws TmdbException{
        HttpURLConnection connection = null;
        try{
            connection = (HttpURLConnection) new URL(request.url()).openConnection();
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setRequestMethod(request.requestType().name()); //GET for everything we do

            //same headers the library's client sends: our token, and "reply in json"
            connection.setRequestProperty("Authorization", "Bearer " + apiKey);
            connection.setRequestProperty("Accept", "application/json");

            int status = connection.getResponseCode();
            //a failed request puts its reply on the error system instead of the normal one
            InputStream stream = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
            return new TmdbResponse(status, readBody(stream));

        }catch (IOException e){
            //no internet, timeout and so on. reported the same way the library's client does.
            throw new TmdbResponseException(e);
        }finally {
            if (connection != null){
                connection.disconnect();
            }
        }
    }

    // reads the whole reply into one string. some error replies have no body, so the stream can be null.
    private String readBody(InputStream stream) throws IOException {
        if (stream == null) {
            return "";
        }
        StringBuilder body = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                body.append(line);
            }
        }
        return body.toString();
    }
}
