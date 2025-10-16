package dogapi;

import java.util.*;

public class CachingBreedFetcher implements BreedFetcher {
    private final BreedFetcher fetcher;
    private final Map<String, List<String>> cache = new HashMap<>();
    private int callsMade = 0;

    public CachingBreedFetcher(BreedFetcher fetcher) {
        if (fetcher == null) throw new IllegalArgumentException("fetcher cannot be null");
        this.fetcher = fetcher;
    }

    @Override
    public List<String> getSubBreeds(String breed) throws BreedNotFoundException {
        String key = (breed == null) ? null : breed.toLowerCase(Locale.ROOT);

        if (cache.containsKey(key)) {
            return new ArrayList<>(cache.get(key)); // defensive copy
        }

        callsMade++;
        try {
            List<String> result = fetcher.getSubBreeds(breed); // may throw checked exception
            List<String> cached = Collections.unmodifiableList(new ArrayList<>(result));
            cache.put(key, cached);
            return new ArrayList<>(cached);
        } catch (BreedNotFoundException e) {
            // Do NOT cache failures
            throw e;
        }
    }

    public int getCallsMade() { return callsMade; }
}
