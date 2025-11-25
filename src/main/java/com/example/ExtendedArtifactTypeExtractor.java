package com.example;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

public class ExtendedArtifactTypeExtractor {
    public static void main(String[] args) {

        if (args.length < 1) {
            System.err.println("Usage: java ExtendedArtifactTypeExtractor <path-to-zip-file>");
            System.exit(1);
        }
        // Read the zip file into a byte array
        byte[] apiProject = new byte[0];
        try {
            apiProject = java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(args[0]));
        } catch (IOException e) {
            System.err.println("Error reading zip file: " + e.getMessage());
            System.exit(1);
        }

        String apiMetadata = null;
        try {
            apiMetadata = extractAPIMetadata(apiProject);
        } catch (Exception e) {
            System.err.println("Error extracting API metadata: " + e.getMessage());
        }
        ExtendedArtifactType extendedArtifactType = null;
        try {
            extendedArtifactType = getExtendedArtifactTypeFromAPIMetadata(apiMetadata);
        } catch (Exception e) {
            System.err.println("Error determining ExtendedArtifactType: " + e.getMessage());
        }
        System.out.println("ExtendedArtifactType: " + extendedArtifactType);
    }

    public static String extractAPIMetadata(byte[] apiProjectZip) throws Exception {
        String apiMetadata;
        try (ZipInputStream zipInputStream = new ZipInputStream(new ByteArrayInputStream(apiProjectZip))) {
            ZipEntry entry;
            while ((entry = zipInputStream.getNextEntry()) != null) {
                if (entry.getName().contains(File.separator + "api.yaml")) {
                    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                    byte[] buffer = new byte[1024];
                    int length;
                    while ((length = zipInputStream.read(buffer)) != -1) {
                        outputStream.write(buffer, 0, length);
                    }
                    apiMetadata = new String(outputStream.toByteArray(), StandardCharsets.UTF_8);
                    return apiMetadata;
                }
            }
        } catch (IOException e) {
            throw new Exception("Error while extracting API details from zip", e);
        }
        return null; // Return null if no matching metadata is found
    }

    private static ExtendedArtifactType getExtendedArtifactTypeFromAPIMetadata(String apiMetadata)
            throws Exception {
        ObjectMapper yamlMapper = new ObjectMapper(new YAMLFactory());
        JsonNode rootNode;
        try {
            rootNode = yamlMapper.readTree(apiMetadata);
            JsonNode dataNode = rootNode.path("data"); // Get the 'data' node
            if (dataNode != null && dataNode.has("type")) {
                String type = dataNode.path("type").asText();
                return getExtendedArtifactTypeFromAPIType(type);
            }
        } catch (JsonProcessingException e) {
            throw new Exception("Error while retrieving  API type from project for API", e);
        }
        return null;
    }

    private static ExtendedArtifactType getExtendedArtifactTypeFromAPIType(String apiType) {
        switch (apiType.toUpperCase(Locale.ENGLISH)) {
            case "REST":
            case "HTTP":
                return ExtendedArtifactType.REST_API;
            case "WS":
            case "SSE":
            case "WEBSUB":
            case "WEBHOOK":
            case "ASYNC":
                return ExtendedArtifactType.ASYNC_API;
            default:
                return null;
        }
    }


}
