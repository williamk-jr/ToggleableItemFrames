package net.iamaprogrammer.toggleableitemframes.networking;

import net.fabricmc.loader.api.FabricLoader;

public class VersionIdentifier {
    public static final String MOD_VERSION = FabricLoader.getInstance().getModContainer("toggleableitemframes").orElseThrow().getMetadata().getVersion().getFriendlyString();
}
