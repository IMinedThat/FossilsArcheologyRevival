package com.github.teamfossilsarcheology.fossil.neoforge.tests;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.client.DinopediaBioLoader;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@PrefixGameTestTemplate(value = false)
@GameTestHolder(FossilMod.MOD_ID)
public class MiscTests {

    /**
     * Tests that every creature has an english dinopedia bio. The bio loader only runs on the client (client
     * resources), so on a dedicated server the bundled en_us file is checked instead.
     */
    @GameTest(batch = "misc", template = "empty", timeoutTicks = 2)
    public static void ensureAllDinosHaveBio(GameTestHelper helper) {
        for (PrehistoricEntityInfo info : PrehistoricEntityInfo.values()) {
            boolean hasBio = helper.getLevel().getServer().isDedicatedServer()
                    ? FossilMod.class.getClassLoader().getResource("assets/" + FossilMod.MOD_ID + "/dinopedia/en_us/" + info.resourceName + ".txt") != null
                    : DinopediaBioLoader.INSTANCE.hasFallback(info.resourceName);
            if (!hasBio) {
                throw new GameTestAssertException(info.resourceName + " should have an english bio");
            }
        }
        helper.succeed();
    }
}
