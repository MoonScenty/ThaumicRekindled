package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.research.ScanTarget;
import me.moonscenty.thaumicrekindled.research.Scanning;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class ScanAimTests {
    private static final String TEMPLATE = "empty_32x40x32";

    private static ScanTarget aim(GameTestHelper helper, boolean walled) {
        for (int x = 4; x <= 6; x++) {
            for (int z = 2; z <= 10; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
        if (walled) {
            for (int y = 2; y <= 5; y++) {
                helper.setBlock(new BlockPos(5, y, 5), Blocks.DIRT);
            }
        }
        Vec3 at = helper.absoluteVec(new Vec3(5.5, 2.0, 7.5));
        ItemEntity item = new ItemEntity(helper.getLevel(), at.x, at.y, at.z, new ItemStack(Items.BONE), 0, 0, 0);
        helper.getLevel().addFreshEntity(item);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(helper.absoluteVec(new Vec3(5.5, 2.0, 3.5)));
        player.lookAt(EntityAnchorArgument.Anchor.EYES, at.add(0, 0.1, 0));
        return Scanning.lookingAt(player).orElse(null);
    }

    @GameTest(template = TEMPLATE)
    public static void aDroppedItemIsReadAsItsStack(GameTestHelper helper) {
        ScanTarget seen = aim(helper, false);
        helper.assertTrue(seen instanceof ScanTarget.OfItem(ItemStack stack) && stack.is(Items.BONE),
                "the bone on the floor is what is read, not " + seen);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aDroppedItemBehindAWallIsNotRead(GameTestHelper helper) {
        ScanTarget seen = aim(helper, true);
        helper.assertTrue(seen instanceof ScanTarget.OfBlock block && block.state().is(Blocks.DIRT),
                "the wall is what is read, not " + seen);
        helper.succeed();
    }
}
