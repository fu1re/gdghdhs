package com.settings1;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.settings1.mixin.KeyBindingAccessor;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class MultiBinds {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("settings_1.json");

    // binding id -> extra keyboard key codes (GLFW)
    private static final Map<String, List<Integer>> EXTRA = new HashMap<>();

    public static List<Integer> getExtras(KeyBinding kb) {
        return EXTRA.getOrDefault(kb.getId(), Collections.emptyList());
    }

    public static void add(KeyBinding kb, int code) {
        List<Integer> list = EXTRA.computeIfAbsent(kb.getId(), k -> new ArrayList<>());
        if (!list.contains(code)) list.add(code);
        save();
    }

    public static void clear(KeyBinding kb) {
        EXTRA.remove(kb.getId());
        save();
    }

    // Called instantly when a key is pressed (same moment vanilla handles it).
    public static void onPress(int code) {
        if (EXTRA.isEmpty() || code < 32) return; // keyboard codes start at 32
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.options == null) return;

        for (KeyBinding kb : mc.options.allKeys) {
            List<Integer> extras = EXTRA.get(kb.getId());
            if (extras == null || !extras.contains(code)) continue;
            KeyBindingAccessor acc = (KeyBindingAccessor) kb;
            if (acc.settings1$getBoundKey().getCode() == code) continue; // vanilla already handles it
            acc.settings1$setTimesPressed(acc.settings1$getTimesPressed() + 1);
        }
    }

    // Called instantly when a key is pressed or released.
    public static void onState(int code, boolean pressed) {
        if (EXTRA.isEmpty() || code < 32) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.options == null) return;

        for (KeyBinding kb : mc.options.allKeys) {
            List<Integer> extras = EXTRA.get(kb.getId());
            if (extras == null || !extras.contains(code)) continue;
            KeyBindingAccessor acc = (KeyBindingAccessor) kb;
            if (acc.settings1$getBoundKey().getCode() == code) continue;
            kb.setPressed(pressed);
        }
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try (Reader r = Files.newBufferedReader(FILE)) {
            Map<String, List<Integer>> raw = GSON.fromJson(r, new TypeToken<Map<String, List<Integer>>>() {}.getType());
            if (raw == null) return;
            EXTRA.clear();
            raw.forEach((id, codes) -> {
                if (codes != null && !codes.isEmpty()) EXTRA.put(id, new ArrayList<>(codes));
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void save() {
        try (Writer w = Files.newBufferedWriter(FILE)) {
            GSON.toJson(EXTRA, w);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
