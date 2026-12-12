package com.aetherteam.aether.blockentity;

import com.aetherteam.aether.AetherTags;
import com.aetherteam.aether.mixin.mixins.common.accessor.AbstractFurnaceBlockEntityAccessor;
import com.mojang.logging.LogUtils;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.Optional;

/**
 * [CODE COPY] - {@link AbstractFurnaceBlockEntity}.<br><br>
 * Certain static methods are copied with minor noted changes, and use accessors for {@link AbstractFurnaceBlockEntity}.
 */
public abstract class AbstractAetherFurnaceBlockEntity extends AbstractFurnaceBlockEntity {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int[] SLOTS_FOR_UP = new int[]{0};
    private static final int[] SLOTS_FOR_DOWN = new int[]{2, 0};
    private static final int[] SLOTS_FOR_SIDES = new int[]{1};
    protected ItemStack remainderItem = ItemStack.EMPTY;

    public AbstractAetherFurnaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, RecipeType<? extends AbstractCookingRecipe> recipeType) {
        super(type, pos, state, recipeType);
    }

    private static boolean isLit(AbstractFurnaceBlockEntityAccessor accessor) {
        return accessor.aether$getLitTime() > 0;
    }

    public static void serverTick(ServerLevel level, BlockPos pos, BlockState state, AbstractAetherFurnaceBlockEntity blockEntity) {
        AbstractFurnaceBlockEntityAccessor abstractFurnaceBlockEntityAccessor = (AbstractFurnaceBlockEntityAccessor) blockEntity;
        boolean flag = isLit(abstractFurnaceBlockEntityAccessor);
        boolean flag1 = false;

        if (isLit(abstractFurnaceBlockEntityAccessor)) {
            abstractFurnaceBlockEntityAccessor.aether$setLitTime(abstractFurnaceBlockEntityAccessor.aether$getLitTime() - 1);
        }

        ItemStack itemstack = abstractFurnaceBlockEntityAccessor.aether$getItems().get(1);
        ItemStack itemstack1 = abstractFurnaceBlockEntityAccessor.aether$getItems().get(0);
        boolean flag2 = !itemstack1.isEmpty();
        boolean flag3 = !itemstack.isEmpty();
        if (isLit(abstractFurnaceBlockEntityAccessor) || flag3 && flag2) {
            SingleRecipeInput recipeInput = new SingleRecipeInput(itemstack1);
            RecipeHolder<? extends AbstractCookingRecipe> recipe;
            if (flag2) {
                recipe = abstractFurnaceBlockEntityAccessor.aether$getQuickCheck().getRecipeFor(new SingleRecipeInput(itemstack1), level).orElse(null);
            } else {
                recipe = null;
            }

            int i = blockEntity.getMaxStackSize();
            ItemStack fuelRemainder = itemstack.getCraftingRemainder() != null ? itemstack.getCraftingRemainder().create() : ItemStack.EMPTY;
            ItemStack assembledResult = recipe != null ? ((Recipe<SingleRecipeInput>) recipe.value()).assemble(recipeInput) : ItemStack.EMPTY;
            if (!isLit(abstractFurnaceBlockEntityAccessor) && recipe != null && AbstractFurnaceBlockEntityAccessor.callCanBurn(abstractFurnaceBlockEntityAccessor.aether$getItems(), i, assembledResult)) {
                abstractFurnaceBlockEntityAccessor.aether$setLitTime(abstractFurnaceBlockEntityAccessor.callGetBurnDuration(level.fuelValues(), itemstack));
                abstractFurnaceBlockEntityAccessor.aether$setLitDuration(abstractFurnaceBlockEntityAccessor.aether$getLitTime());
                if (isLit(abstractFurnaceBlockEntityAccessor)) {
                    flag1 = true;
                    if (!fuelRemainder.isEmpty())
                        abstractFurnaceBlockEntityAccessor.aether$getItems().set(1, fuelRemainder);
                    else if (flag3) {
                        itemstack.shrink(1);
                        if (itemstack.isEmpty()) {
                            abstractFurnaceBlockEntityAccessor.aether$getItems().set(1, fuelRemainder);
                        }
                    }
                }
            }

            ItemStack burnResult = recipe.value().assemble(recipeInput);
            if (isLit(abstractFurnaceBlockEntityAccessor) && !burnResult.isEmpty() && AbstractFurnaceBlockEntityAccessor.callCanBurn(abstractFurnaceBlockEntityAccessor.aether$getItems(), i, burnResult)) {
                abstractFurnaceBlockEntityAccessor.aether$setCookingProgress(abstractFurnaceBlockEntityAccessor.aether$getCookingProgress() + 1);
                if (abstractFurnaceBlockEntityAccessor.aether$getCookingProgress() == abstractFurnaceBlockEntityAccessor.aether$getCookingTotalTime()) {
                    abstractFurnaceBlockEntityAccessor.aether$setCookingProgress(0);
                    abstractFurnaceBlockEntityAccessor.aether$setCookingTotalTime(AbstractFurnaceBlockEntityAccessor.callGetTotalCookTime(level, blockEntity));
                    if (blockEntity.burn(level.registryAccess(), recipe, recipeInput, blockEntity.items, i)) {
                        blockEntity.setRecipeUsed(recipe);
                    }

                    flag1 = true;
                }
            } else {
                abstractFurnaceBlockEntityAccessor.aether$setCookingProgress(0);
            }
        } else if (!isLit(abstractFurnaceBlockEntityAccessor) && abstractFurnaceBlockEntityAccessor.aether$getCookingProgress() > 0) {
            abstractFurnaceBlockEntityAccessor.aether$setCookingProgress(Mth.clamp(abstractFurnaceBlockEntityAccessor.aether$getCookingProgress() - 2, 0, abstractFurnaceBlockEntityAccessor.aether$getCookingTotalTime()));
        }

        if (flag != isLit(abstractFurnaceBlockEntityAccessor)) {
            flag1 = true;
            state = state.setValue(AbstractFurnaceBlock.LIT, isLit(abstractFurnaceBlockEntityAccessor));
            level.setBlock(pos, state, 1 | 2);
        }

        if (flag1) {
            setChanged(level, pos, state);
        }

        if (abstractFurnaceBlockEntityAccessor.aether$getItems().get(0).isEmpty() && abstractFurnaceBlockEntityAccessor.aether$getItems().get(2).isEmpty()) {
            blockEntity.remainderItem = ItemStack.EMPTY; // Resets the remainder item variable used for hopper extraction at the end of the tick loop. This is necessary so that it actually has enough time to get extracted.
        }
    }

    /**
     * Ensures that NBT is carried over between input and result stacks.<br><br>
     * Warning for "unchecked" is suppressed because casting {@link Recipe}<{@link WorldlyContainer}> is fine and done by vanilla.
     *
     * @param recipe    The {@link Recipe Recipe<?>} being burned.
     * @param stacks    The {@link NonNullList NonNullList<ItemStack>} of items in the menu.
     * @param stackSize The max stack size as an {@link Integer}.
     * @return A {@link Boolean} for whether the item successfully burnt.
     */
    private boolean burn(RegistryAccess registryAccess, @Nullable RecipeHolder<? extends AbstractCookingRecipe> recipe, SingleRecipeInput recipeInput, NonNullList<ItemStack> stacks, int stackSize) {
        AbstractFurnaceBlockEntityAccessor abstractFurnaceBlockEntityAccessor = (AbstractFurnaceBlockEntityAccessor) this;
        if (recipe != null) {
            ItemStack inputSlotStack = stacks.get(0);
            ItemStack resultStack = ((Recipe<SingleRecipeInput>) recipe.value()).assemble(new SingleRecipeInput(abstractFurnaceBlockEntityAccessor.aether$getItems().getFirst()));
            if (AbstractFurnaceBlockEntityAccessor.callCanBurn(stacks, stackSize, resultStack)) {
                ItemStack resultSlotStack = stacks.get(2);

                if (inputSlotStack.is(resultStack.getItem()) || resultStack.is(AetherTags.Items.SAVE_NBT_IN_RECIPE)) {
                    resultStack = new ItemStack(resultStack.typeHolder(), 1, inputSlotStack.getComponentsPatch());
                }
                if (inputSlotStack.is(resultStack.getItem())) {
                    resultStack.setDamageValue(0);
                }

                if (resultSlotStack.isEmpty()) {
                    stacks.set(2, resultStack.copy());
                } else if (resultSlotStack.is(resultStack.getItem())) {
                    resultSlotStack.grow(resultStack.getCount());
                }

                ItemStackTemplate inputRemainderTemplate = inputSlotStack.getCraftingRemainder();
                ItemStack inputRemainder = inputRemainderTemplate != null ? inputRemainderTemplate.create() : ItemStack.EMPTY;
                ItemStackTemplate resultRemainderTemplate = resultStack.getCraftingRemainder();
                ItemStack resultRemainder = resultRemainderTemplate != null ? resultRemainderTemplate.create() : ItemStack.EMPTY;
                if (!inputRemainder.isEmpty() && !inputRemainder.is(resultRemainder.getItem())) {
                    stacks.set(0, inputRemainder);
                } else {
                    inputSlotStack.shrink(1);
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public int[] getSlotsForFace(Direction direction) {
        if (direction == Direction.DOWN) {
            return SLOTS_FOR_DOWN;
        } else {
            return direction == Direction.UP ? SLOTS_FOR_UP : SLOTS_FOR_SIDES;
        }
    }

    @Override
    public boolean canPlaceItem(int index, ItemStack stack) {
        if (index == 2) {
            return false;
        } else if (index != 1) {
            return true;
        } else {
            return this.getBurnDuration(this.level.fuelValues(), stack) > 0;
        }
    }

    /**
     * Allows the Aether's furnaces to have remaining crafting byproducts extracted (like buckets) alongside product items.
     *
     * @param index     The {@link Integer} for the slot index.
     * @param stack     The {@link ItemStack} trying to be taken from the block.
     * @param direction The {@link Direction} for a face.
     * @return Whether the item can be taken by a hopper through the face, as a {@link Boolean}.
     */
    @Override
    public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
        if (this.level instanceof ServerLevel serverLevel) {
            AbstractFurnaceBlockEntityAccessor abstractFurnaceBlockEntityAccessor = (AbstractFurnaceBlockEntityAccessor) this;
            Optional<Ingredient> ingredient = abstractFurnaceBlockEntityAccessor.aether$getQuickCheck().getRecipeFor(new SingleRecipeInput(abstractFurnaceBlockEntityAccessor.aether$getItems().getFirst()), serverLevel).map((recipe) -> recipe.value().input());
            if (this.remainderItem.isEmpty()) {
                ingredient.ifPresent(ing -> {
                    ItemStackTemplate template = stack.getCraftingRemainder();
                    this.remainderItem = template != null ? template.create() : ItemStack.EMPTY;
                });
            }
            if (direction == Direction.DOWN && index == 0) {
                if (!this.remainderItem.isEmpty()) {
                    return stack.is(this.remainderItem.getItem()); // An item can be taken as long as it matches the stored crafting remainder item.
                } else {
                    return false;
                }
            } else {
                return true;
            }
        }
        return false;
    }

    @Override
    public void setItem(int index, ItemStack stack) {
        super.setItem(index, stack);
        if (this.getLevel() != null) {
            this.getLevel().sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 1 | 2);
        }
    }

    @Override
    public void handleUpdateTag(ValueInput input) {
        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, this.items);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registry) {
        CompoundTag tag = super.getUpdateTag(registry);
        try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(this.problemPath(), LOGGER)) {
            TagValueOutput output = TagValueOutput.createWithContext(reporter, registry);
            ContainerHelper.saveAllItems(output, this.items, true);
            tag.merge(output.buildResult());
        }
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
