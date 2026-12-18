package ca.hccis.osrsapplication.controllers.rest;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Controller responsible for retrieving Old School RuneScape
 * Grand Exchange pricing information from the OSRS Wiki API.
 *
 * Provides REST and GraphQL functionality for searching items
 * and retrieving their latest available prices.
 *
 * API responses are cached in memory for five minutes to
 * reduce unnecessary external API requests and improve
 * application performance.
 *
 * Google Gson is used to parse and process JSON responses
 * received from the external API.
 *
 * @author RB
 * @date 17/12/2026
 */
@RestController
@RequestMapping("/api/osrs")
public class OsrsPriceController {

    // -----------------------------------------------------
    // API configuration and instance variables
    // -----------------------------------------------------

    /**
     * Base URL for the external OSRS Wiki pricing API.
     */
    private static final String API_URL =
            "https://prices.runescape.wiki/api/v2/osrs";

    /**
     * Length of time that API responses remain cached.
     *
     * Measured in milliseconds.
     * 300,000 milliseconds is equivalent to five minutes.
     */
    private static final long CACHE_DURATION = 300_000;

    /**
     * REST client used to communicate with the external API.
     *
     * The User-Agent header identifies the application
     * making requests to the OSRS Wiki.
     */
    private final RestClient restClient = RestClient.builder()
            .baseUrl(API_URL)
            .defaultHeader(
                    "User-Agent",
                    "OSRSGoldManagement/1.0 (Student Project)"
            )
            .build();

    /**
     * Stores the most recently downloaded API data in memory.
     *
     * The volatile keyword ensures that changes to the cached
     * reference are visible to other application threads.
     */
    private volatile CachedPriceData cachedData;


    // -----------------------------------------------------
    // External API communication
    // -----------------------------------------------------

    /**
     * Downloads JSON data from the specified OSRS Wiki endpoint.
     *
     * Sends an HTTP GET request using Spring's RestClient
     * and retrieves the response as a String.
     *
     * @param endpoint the external API endpoint to request
     * @return the JSON response returned by the API
     * @throws ResponseStatusException if the external API
     *         request fails
     */
    private String getApiData(String endpoint) {

        try {

            // Send a GET request and retrieve the response body.
            return restClient.get()
                    .uri(endpoint)
                    .retrieve()
                    .body(String.class);

        } catch (Exception e) {

            // Return HTTP 502 if the external API request fails.
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Unable to connect to the OSRS Wiki."
            );
        }
    }


    // -----------------------------------------------------
    // API caching
    // -----------------------------------------------------

    /**
     * Retrieves cached OSRS item mapping and pricing information.
     *
     * If the cached information is less than five minutes old,
     * the existing data is returned without contacting the API.
     *
     * If the cache has expired or does not exist, fresh item
     * mapping and pricing information is downloaded.
     *
     * The synchronized keyword prevents multiple threads from
     * refreshing the cache simultaneously.
     *
     * @return the current cached item mapping and pricing data
     * @throws ResponseStatusException if the API request fails
     *         or the returned JSON data is invalid
     */
    private synchronized CachedPriceData getCachedData() {

        // Retrieve the current system time in milliseconds.
        long currentTime = System.currentTimeMillis();

        // Check whether the existing cache is still valid.
        if (cachedData != null
                && currentTime - cachedData.timestamp < CACHE_DURATION) {

            return cachedData;
        }

        // Download item information and the latest prices.
        String mappingResponse = getApiData("/mapping");
        String priceResponse = getApiData("/latest");

        try {

            // Convert the item mapping response into a JSON array.
            JsonArray mapping =
                    JsonParser.parseString(mappingResponse)
                            .getAsJsonArray();

            // Retrieve the pricing information from the data object.
            JsonObject latest =
                    JsonParser.parseString(priceResponse)
                            .getAsJsonObject()
                            .getAsJsonObject("data");

            // Ensure that the API returned pricing information.
            if (latest == null) {

                throw new IllegalStateException(
                        "Price information was missing."
                );
            }

            // Store the downloaded information and cache timestamp.
            cachedData = new CachedPriceData(
                    mapping,
                    latest,
                    currentTime
            );

            return cachedData;

        } catch (Exception e) {

            // Return HTTP 502 if the external data cannot be processed.
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "The OSRS Wiki returned invalid price data."
            );
        }
    }


    // -----------------------------------------------------
    // Item search functionality
    // -----------------------------------------------------

    /**
     * Searches for OSRS items using a full or partial item name.
     *
     * The search is case-insensitive and uses cached item
     * mapping and pricing information.
     *
     * Matching items are combined with their latest available
     * prices, membership requirements and item icon information.
     *
     * Results are sorted alphabetically and limited to
     * a maximum of 50 items.
     *
     * This method is annotated as a GraphQL query mapping
     * and is also reused by the REST search endpoint.
     *
     * @param search the full or partial item name to search for
     * @return a list containing up to 50 matching items
     * @throws ResponseStatusException if the search term is
     *         missing or the API data cannot be retrieved
     */
    @QueryMapping
    public List<ItemPrice> searchItems(
            @Argument String search) {

        // Ensure that the user has entered a search term.
        if (search == null || search.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please enter an item name."
            );
        }

        // Retrieve cached or newly downloaded API information.
        CachedPriceData data = getCachedData();

        JsonArray mapping = data.mapping;
        JsonObject latest = data.latest;

        // Create a list to store matching item results.
        List<ItemPrice> results = new ArrayList<>();

        // Remove unnecessary whitespace and ignore letter case.
        String searchText = search.trim().toLowerCase();

        // Loop through each item returned by the mapping API.
        for (JsonElement element : mapping) {

            JsonObject item = element.getAsJsonObject();

            String itemName = item.get("name").getAsString();

            // Check whether the item name contains the search term.
            if (itemName.toLowerCase().contains(searchText)) {

                // Retrieve the unique item identifier.
                int itemId = item.get("id").getAsInt();

                // Use the item ID to locate its pricing information.
                JsonObject price = latest.getAsJsonObject(
                        String.valueOf(itemId)
                );

                // Create an object to hold the matching item details.
                ItemPrice result = new ItemPrice();

                result.id = itemId;
                result.name = itemName;

                // Retrieve the icon filename if it is available.
                result.icon = item.has("icon")
                        ? item.get("icon").getAsString()
                        : "";

                // Determine whether the item requires membership.
                result.members = item.has("members")
                        && item.get("members").getAsBoolean();

                // Retrieve prices and timestamps when available.
                if (price != null) {

                    result.high = getPrice(price, "high");
                    result.low = getPrice(price, "low");

                    result.highTime = getPrice(price, "highTime");
                    result.lowTime = getPrice(price, "lowTime");
                }

                // Add the matching item to the results list.
                results.add(result);
            }
        }

        // Sort matching items alphabetically by name.
        results.sort(
                Comparator.comparing(
                        item -> item.name.toLowerCase()
                )
        );

        // Limit the number of returned results to 50 items.
        if (results.size() > 50) {

            return results.subList(0, 50);
        }

        return results;
    }

    /**
     * Retrieves a numeric price or timestamp from a JSON object.
     *
     * Some items may not have recent pricing information.
     * Missing fields and JSON null values are checked before
     * attempting to retrieve the numeric value.
     *
     * @param object the JSON object containing pricing information
     * @param field the name of the requested JSON field
     * @return the numeric value, or null if unavailable
     */
    private Long getPrice(JsonObject object, String field) {

        // Check whether the requested value exists.
        if (object == null
                || !object.has(field)
                || object.get(field).isJsonNull()) {

            return null;
        }

        // Convert the JSON value into a Long.
        return object.get(field).getAsLong();
    }


    // -----------------------------------------------------
    // Cached data class
    // -----------------------------------------------------

    /**
     * Internal class used to store downloaded API responses.
     *
     * Contains item mapping information, latest pricing
     * information and the timestamp used to determine
     * whether the cache has expired.
     */
    private static class CachedPriceData {

        /**
         * JSON array containing OSRS item information.
         */
        private final JsonArray mapping;

        /**
         * JSON object containing the latest available item prices.
         */
        private final JsonObject latest;

        /**
         * Cache timestamp measured in milliseconds.
         */
        private final long timestamp;

        /**
         * Constructs an object containing cached API information.
         *
         * @param mapping the downloaded item mapping data
         * @param latest the downloaded item pricing data
         * @param timestamp the time recorded for the cache
         */
        private CachedPriceData(
                JsonArray mapping,
                JsonObject latest,
                long timestamp) {

            this.mapping = mapping;
            this.latest = latest;
            this.timestamp = timestamp;
        }
    }


    // -----------------------------------------------------
    // Item price data class
    // -----------------------------------------------------

    /**
     * Represents an OSRS item and its latest available
     * Grand Exchange pricing information.
     *
     * Used to transfer item information to REST and GraphQL
     * consumers without returning the entire external
     * API response.
     */
    public static class ItemPrice {

        /** Unique OSRS item identifier. */
        public int id;

        /** Name of the OSRS item. */
        public String name;

        /** Filename of the item's icon. */
        public String icon;

        /** Indicates whether the item requires membership. */
        public boolean members;

        /** Latest available high price in OSRS gold. */
        public Long high;

        /** Latest available low price in OSRS gold. */
        public Long low;

        /** Unix timestamp of the latest high price. */
        public Long highTime;

        /** Unix timestamp of the latest low price. */
        public Long lowTime;
    }


    // -----------------------------------------------------
    // REST API endpoints
    // -----------------------------------------------------

    /**
     * Provides a simple test endpoint for the controller.
     *
     * Confirms that the application's OSRS REST controller
     * is accessible.
     *
     * @return a confirmation message
     */
    @GetMapping("/test")
    public String test() {

        return "OSRS API is working!";
    }

    /**
     * Searches for OSRS items through a REST API request.
     *
     * Reuses the existing item search method to avoid
     * duplicating search and pricing logic.
     *
     * @param search the full or partial item name to search for
     * @return a list of matching items and pricing information
     */
    @GetMapping("/search")
    public List<ItemPrice> searchItemsRest(
            @RequestParam(name = "search") String search) {

        return searchItems(search);
    }
}