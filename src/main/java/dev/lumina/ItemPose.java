package dev.lumina;

import java.util.Map;
import java.util.WeakHashMap;

/** Что известно о выброшенном предмете на момент отрисовки. */
public final class ItemPose {
    public record Info(boolean onGround, boolean block, int id) {}

    public static final Map<Object, Info> STATES = new WeakHashMap<>();
}
