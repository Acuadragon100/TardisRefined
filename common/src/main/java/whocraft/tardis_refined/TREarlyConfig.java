package whocraft.tardis_refined;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import whocraft.tardis_refined.common.util.Platform;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

// We use Java serialization to make sure we don't classload anything that might break other mods.
public class TREarlyConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static TREarlyConfig config;
    private static final Path PATH = Platform.getConfigFolder().resolve(TardisRefined.MODID + "-early.json");

    private static void load() {
        if (Files.exists(PATH)) {
            try (var reader = new JsonReader(new BufferedReader(new FileReader(PATH.toFile())))) {
                config = GSON.fromJson(reader, TREarlyConfig.class);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            config = new TREarlyConfig();
            try (var writer = new JsonWriter(new BufferedWriter(new FileWriter(PATH.toFile())))) {
                writer.setIndent("\t");
                GSON.toJson(config, TREarlyConfig.class, writer);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

    }
    
    public boolean use_data_fixer = true;
    
    public TREarlyConfig() {
        
    }

    public static TREarlyConfig get() {
        if (config == null) {
            load();
        }
        return config;
    }

}
