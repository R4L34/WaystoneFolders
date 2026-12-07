package com.r4l.waystone_organiser.storage;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.r4l.waystone_organiser.Main;

import net.blay09.mods.waystones.util.WaystoneEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.common.Loader;

public class FolderManager {

    private static final String ROOT_DIR_NAME = "waystone_folders";
    private static final String FILE_NAME = "waystones.json";

    private static final FolderManager INSTANCE = new FolderManager();

    private final Gson gson;
    private FolderSet folderSet;
    private File currentSaveFile;

    private FolderManager() {
        this.gson = new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeAdapter(WaystoneEntry.class, new WaystoneEntryAdapter())
            .create();
    }

    public static FolderManager getInstance() {
        return INSTANCE;
    }

    public synchronized FolderSet getFolderSet() {
        return folderSet;
    }

    public synchronized void loadForCurrentWorld(boolean isLocal, String fallbackRemoteAddress) {
        currentSaveFile = resolveSaveFile(isLocal, fallbackRemoteAddress);

        if (currentSaveFile.exists()) {
            try (Reader reader = new InputStreamReader(new FileInputStream(currentSaveFile), StandardCharsets.UTF_8)) {
                FolderSet loaded = gson.fromJson(reader, FolderSet.class);
                folderSet = (loaded != null) ? loaded : new FolderSet();
            } catch (Exception e) {
                Main.logger.error("Failed to load waystone folders from {}, starting with empty set.", currentSaveFile, e);
                folderSet = new FolderSet();
            }
        } else {
            folderSet = new FolderSet();
            writeToDisk(currentSaveFile, folderSet);
        }
    }

    public synchronized void saveAndUnload() {
        if (folderSet == null || currentSaveFile == null) {
            return;
        }

        try {
            writeToDisk(currentSaveFile, folderSet);
        } finally {
            folderSet = null;
            currentSaveFile = null;
        }
    }

    private void writeToDisk(File targetFile, FolderSet data) {
        File parent = targetFile.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            Main.logger.error("Could not create directory: {}", parent.getAbsolutePath());
            return;
        }

        try (Writer writer = new OutputStreamWriter(new FileOutputStream(targetFile), StandardCharsets.UTF_8)) {
            gson.toJson(data, writer);
        } catch (IOException e) {
            Main.logger.error("Failed to save waystone folders to {}", targetFile, e);
        }
    }

    private File resolveSaveFile(boolean isLocal, String fallbackRemoteAddress) {
        File mcRoot = Loader.instance().getConfigDir().getParentFile();
        File modRoot = new File(mcRoot, ROOT_DIR_NAME);
        Minecraft mc = Minecraft.getMinecraft();

        if (isLocal || (mc.isSingleplayer() && mc.getIntegratedServer() != null)) {
            String rawName = (mc.getIntegratedServer() != null)
                ? mc.getIntegratedServer().getFolderName()
                : "singleplayer";
            File worldDir = new File(new File(modRoot, "sp"), sanitizeFileName(rawName));
            return new File(worldDir, FILE_NAME);
        }

        ServerData serverData = mc.getCurrentServerData();
        String rawServer;
        if (serverData != null && serverData.serverIP != null && !serverData.serverIP.isEmpty()) {
            rawServer = serverData.serverIP;
        } else if (fallbackRemoteAddress != null && !fallbackRemoteAddress.isEmpty()) {
            rawServer = fallbackRemoteAddress;
        } else {
            rawServer = "unknown_server";
        }

        File serverDir = new File(new File(modRoot, "mp"), sanitizeFileName(rawServer));
        return new File(serverDir, FILE_NAME);
    }

    private static String sanitizeFileName(String name) {
        String sanitized = name.replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", "_").trim();
        while (sanitized.endsWith(".") || sanitized.endsWith(" ")) {
            sanitized = sanitized.substring(0, sanitized.length() - 1);
        }
        return sanitized.isEmpty() ? "default" : sanitized;
    }

    private static class WaystoneEntryAdapter implements JsonSerializer<WaystoneEntry>, JsonDeserializer<WaystoneEntry> {

        @Override
        public JsonElement serialize(WaystoneEntry src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject obj = new JsonObject();
            obj.addProperty("name", src.getName());
            obj.addProperty("nbt", src.writeToNBT().toString());
            return obj;
        }

        @Override
        public WaystoneEntry deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            JsonObject obj = json.getAsJsonObject();
            String nbtString = obj.get("nbt").getAsString();
            try {
                NBTTagCompound tag = JsonToNBT.getTagFromJson(nbtString);
                return WaystoneEntry.read(tag);
            } catch (NBTException e) {
                throw new JsonParseException("Failed to parse WaystoneEntry NBT: " + nbtString, e);
            }
        }
    }
}