package portchecks.aether;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.client.event.ClientTickEvent;
@net.neoforged.fml.common.Mod(value="aether_checks",dist=net.neoforged.api.distmarker.Dist.CLIENT)
public final class NativeClientChecks {
    private boolean requested,scene,captureRequested,captured,reported,menuRequested,menuSeen,ringRequested,ringSynced;
    private int ticks,items,frames;
    private volatile Throwable failure;
    private final List<Entity> previews=new ArrayList<>();
    private final Set<String> families=new TreeSet<>();
    private static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
    public NativeClientChecks(){net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(this::tick);net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(this::extract);}
    private void extract(net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent event){
        try{
            var client=Minecraft.getInstance();if(!scene||client.player==null)return;
            if(previews.isEmpty()){
                int index=0;
                for(var type:BuiltInRegistries.ENTITY_TYPE){var id=BuiltInRegistries.ENTITY_TYPE.getKey(type);if(!id.getNamespace().equals("aether"))continue;
                    var entity=type.create(event.getLevel(),EntitySpawnReason.COMMAND);check(entity!=null,"Cannot create preview "+id);
                    entity.setPos(client.player.getX()+(index%8-3.5)*2.5,client.player.getY()+0.5,client.player.getZ()+8+(index/8)*6);entity.setNoGravity(true);
                    if(entity instanceof net.minecraft.world.entity.Mob mob)mob.setNoAi(true);
                    if(entity instanceof com.aetherteam.aether.entity.passive.Moa moa){moa.setMoaTypeByKey(com.aetherteam.aether.data.resources.registries.AetherMoaTypes.BLUE);moa.setItemSlot(EquipmentSlot.SADDLE,new ItemStack(Items.SADDLE));}
                    entity.setOldPosAndRot();previews.add(entity);index++;
                }
                String[] materials={"zanite","gravitite","neptune","phoenix","valkyrie","obsidian"};
                EquipmentSlot[] slots={EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET};
                String[] parts={"helmet","chestplate","leggings","boots"};
                for(int n=0;n<materials.length;n++){
                    var stand=EntityType.ARMOR_STAND.create(event.getLevel(),EntitySpawnReason.COMMAND);stand.setPos(client.player.getX()+(n-2.5)*2,client.player.getY()+0.5,client.player.getZ()+4);stand.setNoGravity(true);
                    for(int i=0;i<4;i++)stand.setItemSlot(slots[i],new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse("aether:"+materials[n]+"_"+parts[i]))));
                    stand.setOldPosAndRot();previews.add(stand);
                }
            }
            for(var entity:previews){
                entity.tickCount++;entity.setOldPosAndRot();
                var renderer=(net.minecraft.client.renderer.entity.EntityRenderer<Entity,net.minecraft.client.renderer.entity.state.EntityRenderState>)(Object)client.getEntityRenderDispatcher().getRenderer(entity);
                check(renderer!=null,"Missing renderer "+entity.getType());
                var state=renderer.createRenderState(entity,event.getDeltaTracker().getGameTimeDeltaPartialTick(false));
                if(entity instanceof com.aetherteam.aether.entity.passive.Moa)check(((com.aetherteam.aether.client.renderer.entity.state.MoaRenderState)state).saddle,"Moa saddle missing from render state");
                if(state instanceof net.minecraft.client.renderer.entity.state.LivingEntityRenderState living&&!(entity instanceof net.minecraft.world.entity.decoration.ArmorStand))living.scale*=0.4f;
                event.getRenderState().entityRenderStates.add(state);frames++;
                var id=BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());if(id.getNamespace().equals("aether"))families.add(id.getPath());
            }
        }catch(Throwable problem){failure=problem;}
    }
    private void tick(ClientTickEvent.Post event){
        var client=Minecraft.getInstance();if(failure!=null)throw new AssertionError("Aether client checks failed",failure);if(client.getOverlay()!=null)return;
        if(captured&&!reported){reported=true;check(families.size()>20&&frames>100,"Incomplete entity submission coverage "+families);try{Files.writeString(Path.of("native-client.passed"),"items="+items+" families="+families+" frames="+frames);}catch(Exception e){throw new RuntimeException(e);}System.out.println("NATIVE_AETHER_CLIENT_PASSED items="+items+" families="+families.size()+" frames="+frames+" menu=passed accessory_sync=passed");client.stop();return;}
        if(!requested&&client.screen instanceof TitleScreen){
            var expected=System.getProperty("portedmod.expectedJar");if(expected!=null)check(com.aetherteam.aether.Aether.class.getProtectionDomain().getCodeSource().getLocation().toString().contains(expected),"Not testing packaged Aether");
            var missing=client.getModelManager().getItemModel(Identifier.parse("aether_checks:deliberately_missing"));
            var absent=new ArrayList<String>();
            for(var item:BuiltInRegistries.ITEM){var id=BuiltInRegistries.ITEM.getKey(item);if(!id.getNamespace().equals("aether"))continue;if(client.getModelManager().getItemModel(id)==missing)absent.add(id.toString());items++;}
            check(absent.isEmpty(),"Missing item definitions "+absent);
            check(items>100,"Incomplete item registry "+items);requested=true;
            var settings=new net.minecraft.world.level.LevelSettings("Native Aether validation",net.minecraft.world.level.GameType.CREATIVE,new net.minecraft.world.level.LevelSettings.DifficultySettings(net.minecraft.world.Difficulty.NORMAL,false,false),true,net.minecraft.world.level.WorldDataConfiguration.DEFAULT);
            client.createWorldOpenFlows().createFreshLevel("native-aether-"+System.currentTimeMillis(),settings,new net.minecraft.world.level.levelgen.WorldOptions(12345L,false,false),access->net.minecraft.world.level.levelgen.presets.WorldPresets.createFlatWorldDimensions(access),client.screen);return;
        }
        if(client.level==null||client.player==null)return;
        client.player.setYRot(0);client.player.setXRot(4);client.player.setOldRot();client.mouseHandler.releaseMouse();
        if(!scene){scene=true;}
        ++ticks;
        if(ticks>=20&&!menuRequested){menuRequested=true;net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(new com.aetherteam.aether.network.packet.serverbound.OpenAccessoriesPacket(ItemStack.EMPTY));}
        if(menuRequested&&!menuSeen){
            if(client.screen instanceof com.aetherteam.aether.client.gui.screen.inventory.AetherAccessoriesScreen){menuSeen=true;check(client.player.containerMenu.slots.size()==54,"Incomplete accessory menu slots "+client.player.containerMenu.slots.size());}
            else {check(ticks<300,"Accessory menu packet roundtrip timed out");return;}
        }
        if(menuSeen&&!ringRequested){ringRequested=true;client.getSingleplayerServer().execute(()->{
            var serverPlayer=client.getSingleplayerServer().getPlayerList().getPlayer(client.player.getUUID());
            var cap=com.aetherteam.aether.compat.accessories.api.AccessoriesCapability.get(serverPlayer);
            cap.getContainers().get("ring").getAccessories().setItem(0,new ItemStack(com.aetherteam.aether.item.AetherItems.IRON_RING.get()));
        });}
        if(ringRequested&&!ringSynced){
            var attachment=client.player.getData(com.aetherteam.aether.attachment.AetherDataAttachments.AETHER_ACCESSORIES);
            if(attachment.getItem(3).is(com.aetherteam.aether.item.AetherItems.IRON_RING.get())){ringSynced=true;client.player.closeContainer();}
            else {check(ticks<300,"Accessory item synchronization timed out");return;}
        }
        if(ticks<150||captureRequested)return;
        check(menuSeen&&ringSynced,"Menu/sync checks missing");
        captureRequested=true;Screenshot.takeScreenshot(client.getMainRenderTarget(),image->{try(image){image.writeToFile(Path.of("native-client.png"));captured=true;}catch(Throwable problem){failure=problem;}});
    }
}
