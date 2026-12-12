package com.aetherteam.aether.client.gui.screen.inventory;

import net.minecraft.client.renderer.RenderPipelines;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.AetherConfig;
import com.aetherteam.aether.client.AetherKeys;
import com.aetherteam.aether.client.gui.screen.perks.AetherCustomizationsScreen;
import com.aetherteam.aether.client.gui.screen.perks.MoaSkinsScreen;
import com.aetherteam.aether.inventory.menu.AetherAccessoriesMenu;
import com.aetherteam.aether.mixin.mixins.client.accessor.ScreenAccessor;
import com.aetherteam.aether.network.packet.serverbound.ClearItemPacket;
import com.aetherteam.aether.perk.PerkUtil;
import com.aetherteam.nitrogen.api.users.User;
import com.aetherteam.nitrogen.api.users.UserData;
import com.mojang.blaze3d.platform.InputConstants;
import com.aetherteam.aether.compat.accessories.api.menu.AccessoriesBasedSlot;
import com.aetherteam.aether.compat.accessories.client.gui.AccessoriesScreen;
import com.aetherteam.aether.compat.accessories.client.gui.ToggleButton;
import com.aetherteam.aether.compat.accessories.networking.AccessoriesNetworking;
import com.aetherteam.aether.compat.accessories.networking.server.NukeAccessories;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.CraftingRecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Tuple;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * [CODE COPY] - {@link InventoryScreen}.<br><br>
 * Modified to register slots for Aether accessories.
 */
public class AetherAccessoriesScreen extends AbstractRecipeBookScreen<AetherAccessoriesMenu> {
    public static final WidgetSprites ACCESSORIES_BUTTON = new WidgetSprites(Identifier.fromNamespaceAndPath(Aether.MODID, "inventory/accessories_button"), Identifier.fromNamespaceAndPath(Aether.MODID, "inventory/accessories_button_highlighted"));
    public static final WidgetSprites SKINS_BUTTON = new WidgetSprites(Identifier.fromNamespaceAndPath(Aether.MODID, "skins/skins_button"), Identifier.fromNamespaceAndPath(Aether.MODID, "skins/skins_button_highlighted"));
    public static final WidgetSprites CUSTOMIZATION_BUTTON = new WidgetSprites(Identifier.fromNamespaceAndPath(Aether.MODID, "customization/customization_button"), Identifier.fromNamespaceAndPath(Aether.MODID, "customization/customization_button_highlighted"));

    private static final Identifier ACCESSORIES_INVENTORY = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/gui/inventory/accessories.png");
    private static final Identifier ACCESSORIES_INVENTORY_CREATIVE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/gui/inventory/accessories_creative.png");

    private static final Identifier PENDANT_SLOT_ICON = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/slot/pendant.png");
    private static final Identifier CAPE_SLOT_ICON = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/slot/cape.png");
    private static final Identifier SHIELD_SLOT_ICON = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/slot/shield.png");
    private static final Identifier RING_SLOT_ICON = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/slot/ring.png");
    private static final Identifier GLOVES_SLOT_ICON = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/slot/gloves.png");
    private static final Identifier MISC_SLOT_ICON = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/slot/misc.png");

    @Nullable
    private static Identifier getSlotIcon(AccessoriesBasedSlot slot) {
        String name = slot.slotName() != null ? slot.slotName().toLowerCase() : "";
        if (name.contains("pendant")) return PENDANT_SLOT_ICON;
        if (name.contains("cape")) return CAPE_SLOT_ICON;
        if (name.contains("shield")) return SHIELD_SLOT_ICON;
        if (name.contains("ring")) return RING_SLOT_ICON;
        if (name.contains("gloves")) return GLOVES_SLOT_ICON;
        if (name.contains("accessory") || name.contains("misc")) return MISC_SLOT_ICON;
        return null;
    }

    private static final SimpleContainer DESTROY_ITEM_CONTAINER = new SimpleContainer(1);
    private final Map<AccessoriesBasedSlot, ToggleButton> cosmeticButtons = new LinkedHashMap<>();
    private final RecipeBookComponent<?> recipeBookComponent;
    private boolean widthTooNarrow;
    private boolean buttonClicked;
    private boolean isRenderButtonHovered;
    private int nukeCoolDown = 0;


    public AetherAccessoriesScreen(AetherAccessoriesMenu accessoriesMenu, Inventory playerInventory, Component title) {
        this(accessoriesMenu, new CraftingRecipeBookComponent(accessoriesMenu), playerInventory, title);
    }

    public AetherAccessoriesScreen(AetherAccessoriesMenu accessoriesMenu, RecipeBookComponent<?> recipeBookComponent, Inventory playerInventory, Component title) {
        super(accessoriesMenu, recipeBookComponent, playerInventory, title);
        this.recipeBookComponent = recipeBookComponent;
    }

    @Override
    public void init() {
        super.init();
        this.widthTooNarrow = this.width < 379;
        this.updateScreenPosition();

        if (this.getMinecraft().player != null && this.getRecipeBookComponent().isVisible()) {
            this.getRecipeBookComponent().toggleVisibility();
            this.updateScreenPosition();
        }

        this.updateRenderButtons();


        // Create perk-related buttons.
        User user = UserData.Client.getClientUser();
        if (user != null) {
            if (!AetherConfig.CLIENT.disable_skins_button.get() || PerkUtil.hasAnyMoaSkins().test(user)) { // Add the skins button if the config is enabled. If not, only display for players with access.
                ImageButton skinsButton = this.createSkinsButton();
                this.addRenderableWidget(skinsButton);
            }
            if (PerkUtil.hasDeveloperGlow().test(user) || PerkUtil.hasHalo().test(user)) {
                ImageButton customizationButton = this.createCustomizationButton();
                this.addRenderableWidget(customizationButton);
            }
        }
    }

    @Override
    protected ScreenPosition getRecipeBookButtonPosition() {
        return new ScreenPosition(this.leftPos + 142, this.height / 2 - 22);
    }

    @Override
    protected void onRecipeBookButtonClick() {
        this.updateScreenPosition();
        this.buttonClicked = true;
    }

    @Override
    public void containerTick() {
        if (this.nukeCoolDown > 0) {
            this.nukeCoolDown--;
        }
    }

    /**
     * [CODE COPY] - {@link RecipeBookComponent#updateScreenPosition(int, int)}.
     */
    private void updateScreenPosition() {
        int currentImageWidth = this.imageWidth + this.creativeXOffset();
        int i;
        if (this.getRecipeBookComponent().isVisible() && !this.widthTooNarrow) {
            int offset = 200 - this.creativeXOffset();
            i = 177 + (this.width - currentImageWidth - offset) / 2;
        } else {
            i = (this.width - currentImageWidth) / 2;
        }
        this.leftPos = i;
        this.updateRenderButtons();
    }

    /**
     * Creates the button for the {@link MoaSkinsScreen}.
     *
     * @return The {@link ImageButton}.
     */
    private ImageButton createSkinsButton() {
        ImageButton skinsButton = new ImageButton(this.leftPos - 22, this.topPos + 2, 20, 20, SKINS_BUTTON,
                (pressed) -> this.getMinecraft().setScreen(new MoaSkinsScreen(this)),
                Component.translatable("gui.aether.accessories.skins_button")) {
            @Override
            public void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
                if (!AetherAccessoriesScreen.this.getRecipeBookComponent().isVisible()) {
                    this.setX(AetherAccessoriesScreen.this.leftPos - 22);
                    this.setY(AetherAccessoriesScreen.this.topPos + 2);
                } else {
                    this.setX(AetherAccessoriesScreen.this.leftPos + 2);
                    this.setY(AetherAccessoriesScreen.this.topPos - 22);
                }
                super.extractContents(guiGraphics, mouseX, mouseY, partialTick);
            }
        };
        skinsButton.setTooltip(Tooltip.create(Component.translatable("gui.aether.accessories.skins_button")));
        return skinsButton;
    }

    /**
     * Creates the button for the {@link AetherCustomizationsScreen}.
     *
     * @return The {@link ImageButton}.
     */
    private ImageButton createCustomizationButton() {
        ImageButton customizationButton = new ImageButton(this.leftPos - 22, this.topPos + 24, 20, 20, CUSTOMIZATION_BUTTON,
                (pressed) -> this.getMinecraft().setScreen(new AetherCustomizationsScreen(this)),
                Component.translatable("gui.aether.accessories.customization_button")) {
            @Override
            public void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
                if (!AetherAccessoriesScreen.this.getRecipeBookComponent().isVisible()) {
                    this.setX(AetherAccessoriesScreen.this.leftPos - 22);
                    this.setY(AetherAccessoriesScreen.this.topPos + 24);
                } else {
                    this.setX(AetherAccessoriesScreen.this.leftPos + 24);
                    this.setY(AetherAccessoriesScreen.this.topPos - 22);
                }
                super.extractContents(guiGraphics, mouseX, mouseY, partialTick);
            }
        };
        customizationButton.setTooltip(Tooltip.create(Component.translatable("gui.aether.accessories.customization_button")));
        return customizationButton;
    }

    private void updateRenderButtons() {
        ScreenAccessor screenAccessor = (ScreenAccessor) this;
        screenAccessor.aether$getNarratables().removeIf(widget -> widget instanceof ToggleButton);
        this.children().removeIf(widget -> widget instanceof ToggleButton);
        this.cosmeticButtons.clear();
        for (Slot slot : this.menu.slots) {
            if (slot instanceof AccessoriesBasedSlot accessoriesSlot) {
                ToggleButton slotButton = ToggleButton.ofSlot(slot.x + this.leftPos + 13, slot.y + this.topPos - 2, 0, accessoriesSlot);

                slotButton.visible = accessoriesSlot.isActive();
                slotButton.active = accessoriesSlot.isActive();

                this.cosmeticButtons.put(accessoriesSlot, this.addWidget(slotButton));
            }
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
        if (this.getRecipeBookComponent().isVisible() && this.widthTooNarrow) {
            this.extractBackground(guiGraphics, mouseX, mouseY, partialTicks);
            this.getRecipeBookComponent().extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);
        } else {
            super.extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);

            for (var cosmeticButton : this.cosmeticButtons.values()) {
                cosmeticButton.extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);
            }

            boolean isButtonHovered = false;
            for (GuiEventListener widget : this.children()) {
                if (widget instanceof ToggleButton renderButton) {
                    if (renderButton.isHovered()) {
                        isButtonHovered = true;
                    }
                }
            }
            this.isRenderButtonHovered = isButtonHovered;
            LocalPlayer clientPlayer = Minecraft.getInstance().player;
            if (!this.isRenderButtonHovered && clientPlayer != null && this.getMenu().getCarried().isEmpty() && this.hoveredSlot != null) {
                Slot slot = this.hoveredSlot;
                if (slot instanceof AccessoriesBasedSlot accessorySlot && !slot.hasItem()) {
                    guiGraphics.setTooltipForNextFrame(Component.translatable(accessorySlot.slotType().translation()), mouseX, mouseY);
                }
            }

            if (this.getMinecraft().player != null && this.getMinecraft().player.isCreative()) {
                if (this.isHovering(172, 142, 16, 16, mouseX, mouseY)) {
                    guiGraphics.setTooltipForNextFrame(Component.translatable("inventory.binSlot"), mouseX, mouseY);
                }
            }
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
        if (this.getMinecraft().player != null) {
            int i = this.getGuiLeft();
            int j = this.getGuiTop();
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, this.getMinecraft().player.isCreative() ? ACCESSORIES_INVENTORY_CREATIVE : ACCESSORIES_INVENTORY, i, j, 0.0F, 0.0F, this.imageWidth + this.creativeXOffset(), this.imageHeight, 256, 256);
            InventoryScreen.extractEntityInInventoryFollowsMouse(guiGraphics, i + 9, j + 8, i + 58, j + 78, 30, 0.1575F, mouseX, mouseY, this.getMinecraft().player);

            for (Slot slot : this.menu.slots) {
                if (slot instanceof AccessoriesBasedSlot accSlot && !slot.hasItem()) {
                    Identifier icon = getSlotIcon(accSlot);
                    if (icon != null) {
                        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, icon, i + slot.x, j + slot.y, 0.0F, 0.0F, 16, 16, 16, 16);
                    }
                }
            }
        }
    }

    /**
     * @return The {@link Integer} y-offset for the GUI.
     */
    private int creativeXOffset() {
        return this.getMinecraft().player != null && this.getMinecraft().player.isCreative() ? 18 : 0;
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        Minecraft minecraft = this.getMinecraft();
        LocalPlayer clientPlayer = minecraft.player;
        if (clientPlayer != null && this.getMenu().getCarried().isEmpty()) {
            if (!this.isRenderButtonHovered) {
                if (this.hoveredSlot != null && this.hoveredSlot.hasItem()) {
                    guiGraphics.setTooltipForNextFrame(this.font, this.hoveredSlot.getItem(), mouseX, mouseY);
                }
            }
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        if (this.getMinecraft().player != null) {
            guiGraphics.text(this.font, this.title, 115, 6, 0xFF404040, false);
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (this.getRecipeBookComponent().isVisible() && this.widthTooNarrow) {
            this.getRecipeBookComponent().toggleVisibility();
            this.updateScreenPosition();
            return true;
        } else if (AetherKeys.OPEN_ACCESSORY_INVENTORY.matches(event)) {
            LocalPlayer playerEntity = this.getMinecraft().player;
            if (playerEntity != null) {
                playerEntity.closeContainer();
            }
            return true;
        } else {
            return super.keyPressed(event);
        }
    }

    @Override
    protected boolean isHovering(int rectX, int rectY, int rectWidth, int rectHeight, double pointX, double pointY) {
        if (this.isRenderButtonHovered) {
            return false;
        }
        return (!this.widthTooNarrow || !this.getRecipeBookComponent().isVisible()) && super.isHovering(rectX, rectY, rectWidth, rectHeight, pointX, pointY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (this.getRecipeBookComponent().mouseClicked(event, doubleClick)) {
            this.setFocused(this.getRecipeBookComponent());
            return true;
        }

        if (this.getMinecraft().player != null && this.getMinecraft().player.isCreative() && this.getMinecraft().gameMode != null) {
            int binX = this.leftPos + 172;
            int binY = this.topPos + 142;
            if (event.x() >= binX && event.x() < binX + 16 && event.y() >= binY && event.y() < binY + 16) {
                if (event.hasShiftDown()) {
                    for (int j = 0; j < this.getMinecraft().player.inventoryMenu.getItems().size(); ++j) {
                        if (this.nukeCoolDown <= 0) {
                            AccessoriesNetworking.sendToServer(new NukeAccessories());
                            this.nukeCoolDown = 10;
                        }
                        this.getMinecraft().gameMode.handleCreativeModeItemAdd(ItemStack.EMPTY, j);
                    }
                } else {
                    this.getMenu().setCarried(ItemStack.EMPTY);
                    ClientPacketDistributor.sendToServer(new ClearItemPacket(this.getMinecraft().player.getId()));
                }
                return true;
            }
        }

        return (!this.widthTooNarrow || !this.getRecipeBookComponent().isVisible()) && super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (this.buttonClicked) {
            this.buttonClicked = false;
            return true;
        } else {
            return super.mouseReleased(event);
        }
    }

    @Override
    protected void slotClicked(@Nullable Slot slot, int slotId, int mouseButton, ContainerInput type) {
        super.slotClicked(slot, slotId, mouseButton, type);
    }

    public RecipeBookComponent<?> getRecipeBookComponent() {
        return this.recipeBookComponent;
    }

//    @Override
//    public boolean canSeeEffects() {
//        int i = this.getGuiLeft() + this.getXSize() + 2 + this.creativeXOffset();
//        int j = this.width - i;
//        return j > 13;
//    }

    /**
     * Offsets the accessories screen button based on what screen is currently open.
     *
     * @param screen The current {@link Screen}.
     * @return A {@link Tuple} containing the x and y {@link Integer}s.
     */
    public static Tuple<Integer, Integer> getButtonOffset(Screen screen) {
        int x = 0;
        int y = 0;
        if (screen instanceof InventoryScreen || screen instanceof AccessoriesScreen) {
            x = AetherConfig.CLIENT.button_inventory_x.get();
            y = AetherConfig.CLIENT.button_inventory_y.get();
        }
        if (screen instanceof CreativeModeInventoryScreen) {
            x = AetherConfig.CLIENT.button_creative_x.get();
            y = AetherConfig.CLIENT.button_creative_y.get();
        }
        if (screen instanceof AetherAccessoriesScreen) {
            x = AetherConfig.CLIENT.button_accessories_x.get();
            y = AetherConfig.CLIENT.button_accessories_y.get();
        }
        return new Tuple<>(x, y);
    }
}
