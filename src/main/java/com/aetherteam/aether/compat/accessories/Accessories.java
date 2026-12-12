package com.aetherteam.aether.compat.accessories;

public class Accessories {
    public static final String MODID = "accessories";
    private static final Config CONFIG = new Config();

    public static Config config() {
        return CONFIG;
    }

    public static class Config {
        public ClientOptions clientOptions = new ClientOptions();
    }

    public static class ClientOptions {
        public boolean showCosmeticAccessories() {
            return true;
        }
    }
}