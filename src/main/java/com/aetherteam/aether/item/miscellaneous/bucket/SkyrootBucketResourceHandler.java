package com.aetherteam.aether.item.miscellaneous.bucket;

import com.aetherteam.aether.AetherTags;
import com.aetherteam.aether.item.AetherItems;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.transfer.ItemAccessResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;

import java.util.Objects;

public class SkyrootBucketResourceHandler extends ItemAccessResourceHandler<FluidResource> {
    public SkyrootBucketResourceHandler(ItemAccess itemAccess) {
        super(itemAccess, 1);
    }

    @Override
    protected FluidResource getResourceFrom(ItemResource accessResource, int index) {
        if (accessResource.getItem() instanceof SkyrootBucketItem bucketItem) {
            return FluidResource.of(bucketItem.content);
        } else if (accessResource.is(AetherItems.SKYROOT_MILK_BUCKET.get()) && NeoForgeMod.MILK.isBound()) {
            return FluidResource.of(NeoForgeMod.MILK.get());
        } else {
            return FluidResource.EMPTY;
        }
    }

    @Override
    protected int getAmountFrom(ItemResource accessResource, int index) {
        var resource = getResourceFrom(accessResource, index);
        return resource.isEmpty() ? 0 : FluidType.BUCKET_VOLUME;
    }

    @Override
    protected ItemResource update(ItemResource accessResource, int index, FluidResource newResource, int newAmount) {
        if (newAmount == 0) {
            return ItemResource.of(AetherItems.SKYROOT_BUCKET.get());
        } else if (newAmount != FluidType.BUCKET_VOLUME) {
            return ItemResource.EMPTY;
        } else {
            if (newResource.is(AetherTags.Fluids.ALLOWED_BUCKET_PICKUP) || (NeoForgeMod.MILK_TYPE.isBound() && newResource.getFluidType() == NeoForgeMod.MILK_TYPE.get())) {
                var newStack = newResource.toStack(newAmount);
                var filled = SkyrootBucketItem.swapBucketType(newStack.getFluidType().getBucket(newStack));
                return ItemResource.of(filled);
            }
            return ItemResource.EMPTY;
        }
    }

    @Override
    protected int getCapacity(int index, FluidResource resource) {
        Objects.checkIndex(index, size());
        return FluidType.BUCKET_VOLUME;
    }
}
