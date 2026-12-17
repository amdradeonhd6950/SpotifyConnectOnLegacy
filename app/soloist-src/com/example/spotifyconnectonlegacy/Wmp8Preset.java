package com.example.spotifyconnectonlegacy;

/** WMP effect families available in the dock and their renderer indices. */
enum Wmp8Preset {
    BARS("Bars and Waves", 4, "Bars", "Ocean Mist", "Fire Storm", "Scope"),
    SPIKES("Spikes", 0, "Spike", "Amoeba"),
    DOT_PLANE("Dot Plane", 0, "Standard", "Rotation"),
    AMBIENCE("Ambience", new int[] {15, 17, 18, 19, 4, 20, 21, 22, 8, 23, 10, 11, 12, 13},
            "Random", "Swirl", "Warp", "Anon", "Falloff", "Water", "Bubble", "Dizzy",
            "Windmill", "Niagara", "Blender", "X Marks the Spot", "Down the Drain", "Thingus"),
    BATTERY("Battery", 26, "Randomization", "brightsphere", "dance of the freaky circles",
            "cominatcha", "cottonstar", "dandelionaid", "drinkdeep", "eletriarnation",
            "event horizon", "hizodge", "gemstonematrix", "sepiaswirl", "illuminator",
            "i see the truth", "kaleidovision", "chemicalnova", "lotus", "green is not your enemy",
            "relatively calm", "sleepyspray", "smoke or water?", "spider's last moment...",
            "strawberryaid", "the world", "my tornado is resting", "back to the groove"),
    PLENOPTIC("Plenoptic", 0, "Random", "Smokey Circles", "Smokey Lines", "Vox",
            "Flame", "Fountain", "Spyro"),
    ENERGY_BLISS("Energy Bliss", 0, "Energy Bliss"),
    RHYTHM_WAVES("Rhythm and Waves", 0, "Rhythm and Waves"),
    SONY("Sony Visualizer", 0, "Random", "Gate", "Balloon", "Glow", "Animal", "Albums", "Graffiti", "Ink");

    final String title;
    final String[] names;
    private final int firstPreset;
    private final int[] presetIndices;

    Wmp8Preset(String title, int firstPreset, String... names) {
        this(title, firstPreset, null, names);
    }

    Wmp8Preset(String title, int[] presetIndices, String... names) {
        this(title, 0, presetIndices, names);
    }

    Wmp8Preset(String title, int firstPreset, int[] presetIndices, String[] names) {
        this.title = title;
        this.names = names;
        this.firstPreset = firstPreset;
        this.presetIndices = presetIndices;
    }

    String displayName() {
        if (this == ENERGY_BLISS) return title + " · WMP 10";
        if (this == RHYTHM_WAVES) return title + " · WMP 9";
        if (this == SONY) return title;
        return title + " · WMP 8";
    }

    int rendererIndex(int choice) {
        return presetIndices == null ? firstPreset + choice : presetIndices[choice];
    }
}
