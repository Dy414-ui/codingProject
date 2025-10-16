package dogapi;

import java.util.List;

public class Main {

    public static void main(String[] args) {
        String breed = "hound";
        BreedFetcher breedFetcher = new CachingBreedFetcher(new BreedFetcherForLocalTesting());
        int result = getNumberOfSubBreeds(breed, breedFetcher);
        System.out.println(breed + " has " + result + " sub breeds");

        breed = "cat";
        result = getNumberOfSubBreeds(breed, breedFetcher);
        System.out.println(breed + " has " + result + " sub breeds");
    }

    /**
     * Return the number of sub breeds that the given dog breed has according to the
     * provided fetcher.
     * If the breed cannot be found, 0 should be returned instead of throwing an error.
     *
     * @param breed the name of the dog breed
     * @param breedFetcher the breedFetcher to use
     * @return the number of sub breeds.
     *         Zero should be returned if there are no sub breeds
     *         or if the breed is not found.
     */
    public static int getNumberOfSubBreeds(String breed, BreedFetcher breedFetcher) {
        try {
            List<String> subBreeds = breedFetcher.getSubBreeds(breed);
            // Defensive: handle null list just in case
            return (subBreeds == null) ? 0 : subBreeds.size();
        } catch (BreedFetcher.BreedNotFoundException e) {
            // The API or fetcher couldn't find this breed → treat as 0 sub-breeds
            return 0;
        }
    }
}
