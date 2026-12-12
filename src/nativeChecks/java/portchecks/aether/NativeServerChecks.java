package portchecks.aether;
@net.neoforged.fml.common.Mod("aether_checks")
public final class NativeServerChecks {
    public NativeServerChecks(){net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(this::started);}
    private static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
    private void started(net.neoforged.neoforge.event.server.ServerStartedEvent event){
        var server=event.getServer();if(!server.isDedicatedServer())return;
        server.execute(()->{try{
            long items=net.minecraft.core.registries.BuiltInRegistries.ITEM.keySet().stream().filter(id->id.getNamespace().equals("aether")).count();
            long entities=net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.keySet().stream().filter(id->id.getNamespace().equals("aether")).count();
            check(items>100&&entities>15,"Incomplete Aether registries: "+items+" / "+entities);
            var aether=server.getLevel(com.aetherteam.aether.data.resources.registries.AetherDimensions.AETHER_LEVEL);check(aether!=null,"Original Aether dimension missing");
            var source=System.getProperty("portedmod.expectedJar");
            if(source!=null)check(com.aetherteam.aether.Aether.class.getProtectionDomain().getCodeSource().getLocation().toString().contains(source),"Not testing packaged Aether");
            int instances=0;
            for(var type:net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE){
                if(!net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(type).getNamespace().equals("aether"))continue;
                check(type.create(aether,net.minecraft.world.entity.EntitySpawnReason.COMMAND)!=null,"Cannot create Aether entity "+type);instances++;
            }
            long recipes=server.getRecipeManager().getRecipes().stream().filter(r->r.id().identifier().getNamespace().equals("aether")).count();check(recipes>100,"Incomplete recipes "+recipes);
            var templates=server.getStructureManager().listTemplates().filter(id->id.getNamespace().equals("aether")).toList();
            check(templates.size()==34,"Incomplete dungeon templates: "+templates.size());
            for(var id:templates){var t=server.getStructureManager().get(id).orElseThrow();check(t.getSize().getX()>0&&t.getSize().getY()>0&&t.getSize().getZ()>0,"Empty template "+id);}
            int solid=0;
            for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++){
                var chunk=aether.getChunk(x,z);
                for(var section:chunk.getSections())if(!section.hasOnlyAir())solid++;
            }
            check(solid>0,"Aether generated empty terrain");
            var portalPos=new net.minecraft.core.BlockPos(1,221,0);
            for(var portalLevel:java.util.List.of(aether,server.overworld())){
                for(int x=0;x<4;x++)for(int y=0;y<5;y++)portalLevel.setBlock(new net.minecraft.core.BlockPos(x,220+y,0),(x==0||x==3||y==0||y==4)?net.minecraft.world.level.block.Blocks.GLOWSTONE.defaultBlockState():net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),3);
                var shape=com.aetherteam.aether.block.portal.AetherPortalShape.findEmptyAetherPortalShape(portalLevel,portalPos,net.minecraft.core.Direction.Axis.X).orElseThrow(()->new AssertionError("Glowstone portal frame not detected"));shape.createPortalBlocks(portalLevel);
                check(com.aetherteam.aether.block.portal.AetherPortalShape.findAnyShape(portalLevel,portalPos,net.minecraft.core.Direction.Axis.X).isComplete(),"Portal blocks did not fill frame");
            }
            var traveler=com.aetherteam.aether.entity.AetherEntityTypes.PHYG.get().create(aether,net.minecraft.world.entity.EntitySpawnReason.COMMAND);traveler.setPos(1.5,221,0.5);aether.addFreshEntity(traveler);
            var exit=com.aetherteam.aether.block.AetherBlocks.AETHER_PORTAL.get().getPortalDestination(aether,traveler,portalPos);check(exit!=null&&exit.newLevel()==server.overworld(),"Aether exit destination broken");
            var returned=traveler.teleport(exit);check(returned!=null&&returned.level()==server.overworld(),"Aether exit transfer failed");
            var entrance=com.aetherteam.aether.block.AetherBlocks.AETHER_PORTAL.get().getPortalDestination(server.overworld(),returned,portalPos);check(entrance!=null&&entrance.newLevel()==aether,"Aether entrance destination broken");
            var arrived=returned.teleport(entrance);check(arrived!=null&&arrived.level()==aether,"Aether return transfer failed");
            var player=new net.neoforged.neoforge.common.util.FakePlayer(aether,new com.mojang.authlib.GameProfile(java.util.UUID.fromString("08bbe235-b389-4f04-aa1f-b96ce58667d6"),"PortFixture"));
            var holder=com.aetherteam.aether.compat.accessories.api.AetherAccessoryCapabilityHolder.get(player);
            check(holder==com.aetherteam.aether.compat.accessories.api.AetherAccessoryCapabilityHolder.get(player),"Accessory lifetime not stable");
            var container=holder.getContainers().get("ring");check(container!=null&&container.getSize()==2,"Ring slots missing");
            var ring=new net.minecraft.world.item.ItemStack(com.aetherteam.aether.item.AetherItems.IRON_RING.get());
            container.getAccessories().setItem(0,ring);
            var attachment=player.getData(com.aetherteam.aether.attachment.AetherDataAttachments.AETHER_ACCESSORIES);
            check(net.minecraft.world.item.ItemStack.matches(attachment.getItem(3),ring),"Accessory equip not persisted");
            var ops=player.registryAccess().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE);
            var encoded=com.aetherteam.aether.attachment.AetherAccessoryAttachment.CODEC.codec().encodeStart(ops,attachment).getOrThrow();
            var decoded=com.aetherteam.aether.attachment.AetherAccessoryAttachment.CODEC.codec().parse(ops,encoded).getOrThrow();
            check(net.minecraft.world.item.ItemStack.matches(decoded.getItem(3),ring),"Accessory codec lost item");
            holder.reset(true);check(attachment.isEmpty(),"Reset retained accessories");
            if(Boolean.getBoolean("portedmod.benchmarks"))AccessoryBenchmark.run(holder);
            System.out.println("NATIVE_AETHER_GAMEPLAY terrain_sections="+solid+" templates="+templates.size()+" instances="+instances+" recipes="+recipes+" accessories=passed portal_roundtrip=passed");
            System.out.println("NATIVE_AETHER_SERVER_PASSED items="+items+" entities="+entities+" dimension="+aether.dimension().identifier());
            java.nio.file.Files.writeString(java.nio.file.Path.of("native-server.passed"),"Native registry and original dimension startup passed.\n");
        }catch(Exception failure){throw new RuntimeException(failure);}finally{server.halt(false);}});
    }
}
