package com.github.teamfossilsarcheology.fossil.neoforge.tests;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.client.DinopediaBioLoader;
import com.github.teamfossilsarcheology.fossil.entity.ModEntities;
import com.github.teamfossilsarcheology.fossil.entity.ThrownBirdEgg;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo;
import com.github.teamfossilsarcheology.fossil.item.ModItems;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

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

    /**
     * Crafting recipes that upstream shipped only in its Forge/Fabric source sets and that the port had dropped. Each
     * must load and every ingredient must match at least one item, so the tags it uses (c:slime_balls,
     * c:glass_blocks, c:eggs) are resolved.
     */
    @GameTest(batch = "misc", template = "empty", timeoutTicks = 2)
    public static void restoredCraftingRecipesLoad(GameTestHelper helper) {
        for (String name : List.of("culture_vat", "feeder", "bio_goo_from_failuresaurus_flesh", "bio_goo_from_rotten_flesh")) {
            var holder = helper.getLevel().getRecipeManager().byKey(FossilMod.location(name))
                    .orElseThrow(() -> new GameTestAssertException("Recipe fossil:" + name + " is not loaded"));
            for (Ingredient ingredient : holder.value().getIngredients()) {
                if (!ingredient.isEmpty() && ingredient.getItems().length == 0) {
                    throw new GameTestAssertException("Recipe fossil:" + name + " has an ingredient that matches no item");
                }
            }
        }
        if (!new ItemStack(ModItems.TAR_DROP.get()).is(Tags.Items.SLIME_BALLS)) {
            throw new GameTestAssertException("fossil:tar_drop should be in c:slime_balls");
        }
        helper.succeed();
    }

    /**
     * A thrown bird egg loaded from disk (saved mid-flight) has no type set, because only the throwing code sets it.
     * It used to crash the server with a NullPointerException when it landed. It must now take its type from its
     * item: a cultivated dodo egg always hatches one dodo.
     */
    @GameTest(batch = "misc_egg", template = "combat_arena", timeoutTicks = 60)
    public static void loadedBirdEggHatches(GameTestHelper helper) {
        ThrownBirdEgg egg = ModEntities.THROWN_BIRD_EGG.get().create(helper.getLevel());
        if (egg == null) {
            throw new GameTestAssertException("Could not create thrown bird egg");
        }
        egg.setItem(new ItemStack(PrehistoricEntityInfo.DODO.cultivatedBirdEggItem));
        egg.moveTo(helper.absoluteVec(new Vec3(7.5, 3, 7.5)));
        helper.getLevel().addFreshEntity(egg);
        helper.succeedWhen(() -> helper.assertEntityPresent(ModEntities.DODO.get()));
    }
}
