package me.pan_truskawka045.calculator.tools;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class RegistryIdEstimator {
    private static final Pattern BLOCK_DECLARATION = Pattern.compile(
            "public\\s+static\\s+final\\s+Block\\s+([A-Z0-9_]+)\\s*=\\s*register\\(\\s*\"([a-z0-9_]+)\""
    );

    private RegistryIdEstimator() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 3) {
            throw new IllegalArgumentException("Usage: RegistryIdEstimator <Blocks.java> <blockstates-dir> <block-name>");
        }
        Estimate estimate = estimateBlockStateId(Path.of(args[0]), Path.of(args[1]), args[2]);
        System.out.printf("%s defaultBlockStateId=%d declarationsBefore=%d countedStatesBefore=%d%n",
                estimate.blockName(), estimate.defaultBlockStateId(), estimate.declarationsBefore(), estimate.countedStatesBefore());
    }

    public static Estimate estimateBlockStateId(Path blocksJava, Path blockstatesDir, String blockName) throws IOException {
        String source = Files.readString(blocksJava);
        Matcher matcher = BLOCK_DECLARATION.matcher(source);
        int stateId = 0;
        int declarations = 0;
        while (matcher.find()) {
            String name = matcher.group(2);
            if (name.equals(blockName)) {
                return new Estimate(blockName, stateId, declarations, stateId);
            }
            stateId += countBlockStates(blockstatesDir.resolve(name + ".json"));
            declarations++;
        }
        throw new IllegalArgumentException("Block not found in Blocks.java: " + blockName);
    }

    private static int countBlockStates(Path blockstateJson) throws IOException {
        if (!Files.exists(blockstateJson)) {
            return 1;
        }
        String json = Files.readString(blockstateJson);
        int variantsIndex = json.indexOf("\"variants\"");
        if (variantsIndex < 0) {
            return 1;
        }
        int objectStart = json.indexOf('{', variantsIndex);
        if (objectStart < 0) {
            return 1;
        }
        int objectEnd = matchingBrace(json, objectStart);
        if (objectEnd < 0) {
            return 1;
        }
        String variantsObject = json.substring(objectStart + 1, objectEnd);
        int depth = 0;
        boolean inString = false;
        boolean escaped = false;
        int count = 0;
        for (int i = 0; i < variantsObject.length(); i++) {
            char c = variantsObject.charAt(i);
            if (escaped) {
                escaped = false;
                continue;
            }
            if (c == '\\') {
                escaped = inString;
                continue;
            }
            if (c == '"') {
                inString = !inString;
                continue;
            }
            if (inString) {
                continue;
            }
            if (c == '{' || c == '[') {
                depth++;
            } else if (c == '}' || c == ']') {
                depth--;
            } else if (c == ':' && depth == 0) {
                count++;
            }
        }
        return Math.max(1, count);
    }

    private static int matchingBrace(String text, int start) {
        int depth = 0;
        boolean inString = false;
        boolean escaped = false;
        for (int i = start; i < text.length(); i++) {
            char c = text.charAt(i);
            if (escaped) {
                escaped = false;
                continue;
            }
            if (c == '\\') {
                escaped = inString;
                continue;
            }
            if (c == '"') {
                inString = !inString;
                continue;
            }
            if (inString) {
                continue;
            }
            if (c == '{') {
                depth++;
            } else if (c == '}') {
                depth--;
                if (depth == 0) {
                    return i;
                }
            }
        }
        return -1;
    }

    public record Estimate(String blockName, int defaultBlockStateId, int declarationsBefore, int countedStatesBefore) {
    }
}
