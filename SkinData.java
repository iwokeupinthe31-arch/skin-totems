package com.example.skintotems;

import net.minecraft.util.Identifier;

/** What the renderer needs: the skin texture and whether it's a slim (3px arm) skin. */
public record SkinData(Identifier texture, boolean slim) {}
