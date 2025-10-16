package dogapi;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.*;

public class DogApiBreedFetcher implements BreedFetcher {
    private final OkHttpClient client = new OkHttpClient();

    @Override
    public List<String> getSubBreeds(String breed) throws BreedNotFoundException {
        if (breed == null || breed.isBlank()) {
            throw new BreedNotFoundException("Breed is null or blank");
        }

        String url = "https://dog.ceo/api/breed/"
                + breed.toLowerCase(Locale.ROOT)
                + "/list";

        Request request = new Request.Builder().url(url).get().build();

        try (Response response = client.newCall(request).execute()) {
            if (response.body() == null || !response.isSuccessful()) {
                throw new BreedNotFoundException("API call failed with status " + response.code());
            }

            String body = response.body().string();
            JSONObject json = new JSONObject(body);

            String status = json.optString("status", "error");
            if (!"success".equalsIgnoreCase(status)) {
                String msg = json.optString("message", "Unknown error from API");
                throw new BreedNotFoundException("Breed not found: " + msg);
            }

            JSONArray arr = json.optJSONArray("message");
            if (arr == null) return Collections.emptyList();

            List<String> subBreeds = new ArrayList<>(arr.length());
            for (int i = 0; i < arr.length(); i++) subBreeds.add(arr.getString(i));
            return subBreeds;

        } catch (IOException | RuntimeException e) {
            throw new BreedNotFoundException("Failed to fetch sub-breeds for '" + breed + "'", e);
        }
    }
}
