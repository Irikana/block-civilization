package com.blockcivilization.registry;

import com.blockcivilization.BlockCivilization;

public final class RegistryHelper {
    private static RegistryHelper instance;
    
    private RegistryHelper() {}
    
    public static RegistryHelper getInstance() {
        if (instance == null) {
            instance = new RegistryHelper();
        }
        return instance;
    }
    
    public String getRegistryName(String name) {
        return BlockCivilization.MOD_ID + ":" + name;
    }
}
