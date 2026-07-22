package com.example.booksexplorer.network;

import android.net.Uri;
import android.os.AsyncTask;

import com.example.booksexplorer.model.Book;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;


public class FetchBooksTask extends AsyncTask<Void, Void, FetchBooksTask.Result> {

    private static final String BASE_URL = "https://openlibrary.org/search.json";
    private static final String FIELDS = "key,title,author_name,first_publish_year,cover_i," +
            "subject,publisher,number_of_pages_median,ratings_average,ratings_count,language";

    public static class Result {
        public List<Book> books;
        public String errorMessage;

        public static Result success(List<Book> books) {
            Result r = new Result();
            r.books = books;
            return r;
        }

        public static Result error(String message) {
            Result r = new Result();
            r.errorMessage = message;
            return r;
        }
    }

    public interface Callback {
        void onSuccess(List<Book> books);
        void onError(String message);
    }

    private final String query;
    private final String sortOrder;
    private final Callback callback;

    public FetchBooksTask(String query, String sortOrder, Callback callback) {
        this.query = query;
        this.sortOrder = sortOrder;
        this.callback = callback;
    }

    @Override
    protected Result doInBackground(Void... voids) {
        HttpURLConnection connection = null;
        try {
            Uri.Builder uriBuilder = Uri.parse(BASE_URL).buildUpon()
                    .appendQueryParameter("q", query)
                    .appendQueryParameter("limit", "20")
                    .appendQueryParameter("fields", FIELDS);

            if ("newest".equals(sortOrder)) {
                uriBuilder.appendQueryParameter("sort", "new");
            }

            URL url = new URL(uriBuilder.build().toString());
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);

            int responseCode = connection.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                return Result.error("HTTP Error: " + responseCode);
            }

            InputStream in = connection.getInputStream();
            String json = readStream(in);
            List<Book> books = parseBooks(json);
            return Result.success(books);

        } catch (Exception e) {
            return Result.error(e.getMessage() != null ? e.getMessage() : "حدث خطأ أثناء التحميل");
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    @Override
    protected void onPostExecute(Result result) {
        if (isCancelled()) return;
        if (result.errorMessage != null) {
            callback.onError(result.errorMessage);
        } else {
            callback.onSuccess(result.books);
        }
    }

    private String readStream(InputStream in) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        reader.close();
        return sb.toString();
    }

    private List<Book> parseBooks(String json) throws Exception {
        List<Book> result = new ArrayList<>();
        JSONObject root = new JSONObject(json);
        JSONArray docs = root.optJSONArray("docs");
        if (docs == null) return result;

        for (int i = 0; i < docs.length(); i++) {
            JSONObject doc = docs.getJSONObject(i);
            if (!doc.has("key") || !doc.has("title")) continue;

            Book book = new Book();
            book.setKey(doc.optString("key"));
            book.setTitle(doc.optString("title"));
            book.setAuthorNames(toStringList(doc.optJSONArray("author_name")));
            book.setSubjects(toStringList(doc.optJSONArray("subject")));
            book.setPublishers(toStringList(doc.optJSONArray("publisher")));
            book.setLanguages(toStringList(doc.optJSONArray("language")));

            if (doc.has("first_publish_year")) {
                book.setFirstPublishYear(doc.optInt("first_publish_year"));
            }
            if (doc.has("cover_i")) {
                book.setCoverId(doc.optInt("cover_i"));
            }
            if (doc.has("number_of_pages_median")) {
                book.setNumberOfPagesMedian(doc.optInt("number_of_pages_median"));
            }
            if (doc.has("ratings_average")) {
                book.setRatingsAverage(doc.optDouble("ratings_average"));
            }
            if (doc.has("ratings_count")) {
                book.setRatingsCount(doc.optInt("ratings_count"));
            }

            result.add(book);
        }
        return result;
    }

    private List<String> toStringList(JSONArray array) {
        List<String> list = new ArrayList<>();
        if (array == null) return list;
        for (int i = 0; i < array.length(); i++) {
            list.add(array.optString(i));
        }
        return list;
    }
}
