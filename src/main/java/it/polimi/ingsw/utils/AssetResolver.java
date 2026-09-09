package it.polimi.ingsw.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Simple resolver for named assets defined in `assets_catalog.json`.
 * Allows code to look up texture paths, names and descriptions by a string key.
 */
public final class AssetResolver {
    private static final String RESOURCE = "assets_catalog.json";
    private static JsonNode root;

    private AssetResolver() { }

    private static synchronized void ensureLoaded() {
        if (root != null) return;
        ObjectMapper mapper = new ObjectMapper();
        InputStream stream = AssetResolver.class.getClassLoader().getResourceAsStream(RESOURCE);
        if (stream == null) stream = AssetResolver.class.getResourceAsStream('/' + RESOURCE);
        if (stream == null) throw new IllegalStateException("Missing asset catalog: " + RESOURCE);

        try (InputStream s = stream) {
            root = mapper.readTree(s);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read asset catalog: " + RESOURCE, e);
        }
    }

    private static JsonNode nodeFor(String key) {
        ensureLoaded();
        return root.path(key);
    }

    public static List<String> getTextures(String key) {
        JsonNode node = nodeFor(key).path("textures");
        if (node.isMissingNode() || !node.isArray()) return Collections.emptyList();
        List<String> res = new ArrayList<>();
        for (JsonNode n : node) res.add(n.asText());
        return res;
    }

    public static String getPath(String key) {
        JsonNode node = nodeFor(key).path("path");
        if (node.isMissingNode()) return null;
        return node.asText();
    }

    public static String getName(String key) {
        JsonNode node = nodeFor(key).path("name");
        return node.isMissingNode() ? null : node.asText();
    }

    public static String getDescription(String key) {
        JsonNode node = nodeFor(key).path("description");
        return node.isMissingNode() ? null : node.asText();
    }
}
