package com.r4l.waystone_organiser.util;

import java.lang.reflect.Field;
import java.util.List;

import net.blay09.mods.waystones.util.WaystoneEntry;
import net.minecraft.client.gui.FontRenderer;

public class Utils {

    // Reflection shenanigans
    public static <Target, Base> Target getField(String fieldName, Base base, Class<Target> target_class)
            throws NoSuchFieldException, IllegalAccessException {
        Target target = null;

        Field[] fields = base.getClass().getDeclaredFields();

        for (Field field : fields) {
            if (field.getName().equals(fieldName)) {
                field.setAccessible(true);
                Object value = field.get(base);
                target = target_class.cast(value);
            }
        }

        return target;
    }

    // Rendering
    public static void drawCenteredString(FontRenderer fontRendererIn, String text, int x, int y, int color) {
        fontRendererIn.drawStringWithShadow(text, (float) (x - fontRendererIn.getStringWidth(text) / 2), (float) y, color);
    }

    // Fixed Waystone comparison
    public static boolean compareWaystones(WaystoneEntry entry1, WaystoneEntry entry2) {
        if (entry1 == null || entry2 == null) {
            return false;
        }
        return entry1.equals(entry2) && entry1.getName().equals(entry2.getName());
    }

    // Contains Functions
    public static boolean containsWaystone(List<WaystoneEntry> entryList, WaystoneEntry entry) {
        for (WaystoneEntry e : entryList) {
            if (compareWaystones(e, entry)) {
                return true;
            }
        }
        return false;
    }

    public static boolean containsWaystone(WaystoneEntry[] entryList, WaystoneEntry entry) {
        for (WaystoneEntry e : entryList) {
            if (compareWaystones(e, entry)) {
                return true;
            }
        }
        return false;
    }
}