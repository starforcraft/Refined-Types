package com.ultramega.refinedtypes.mixin.souls;

import com.refinedmods.refinedstorage.common.autocrafting.autocrafter.AutocrafterBlock;
import com.refinedmods.refinedstorage.common.exporter.ExporterBlock;
import com.refinedmods.refinedstorage.common.importer.ImporterBlock;
import com.refinedmods.refinedstorage.common.storage.externalstorage.ExternalStorageBlock;

import com.buuz135.industrialforegoingsouls.block.SoulPipeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoulPipeBlock.class)
public class SoulPipeBlockMixin {
    @Inject(method = "getConnectionType", at = @At("HEAD"), cancellable = true)
    protected void getConnectionType(final Level level,
                                     final BlockPos pos,
                                     final Direction direction,
                                     final BlockState state,
                                     final CallbackInfoReturnable<SoulPipeBlock.PipeState> cir) {
        final Block relativeBlock = level.getBlockState(pos.relative(direction)).getBlock();
        if (relativeBlock instanceof ExporterBlock || relativeBlock instanceof AutocrafterBlock
            || relativeBlock instanceof ImporterBlock || relativeBlock instanceof ExternalStorageBlock) {
            cir.setReturnValue(SoulPipeBlock.PipeState.BLOCK);
        }
    }
}
