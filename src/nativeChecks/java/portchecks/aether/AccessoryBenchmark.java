package portchecks.aether;
import com.aetherteam.aether.compat.accessories.api.*;
import com.aetherteam.aether.compat.accessories.api.slot.SlotEntryReference;
import com.aetherteam.aether.item.AetherItems;
import java.lang.management.ManagementFactory;
import java.nio.file.*;
import java.util.*;
import java.util.function.Predicate;
import net.minecraft.world.item.ItemStack;

/** Runs only inside the isolated fixture on its server thread. */
public final class AccessoryBenchmark {
    private static volatile Object sink;
    private static final Predicate<ItemStack> ANY=stack->true;
    public static void run(AccessoriesCapability cap) throws Exception {
        var unique=cap.uniqueContainers();
        if(unique.size()!=6||cap.getContainers().size()!=18)throw new AssertionError("Unexpected native accessory layout");
        try{cap.getContainers().clear();throw new AssertionError("Layout must remain immutable");}catch(UnsupportedOperationException expected){}
        // Recreate the pre-optimization map type outside timing. Container objects and live items are shared.
        // Feeding the optimized unmodifiable view to the baseline adds an iterator-wrapper allocation.
        Map<String,AccessoriesContainer> originalAliases=new LinkedHashMap<>(cap.getContainers());
        var bean=(com.sun.management.ThreadMXBean)ManagementFactory.getThreadMXBean();bean.setThreadAllocatedMemoryEnabled(true);
        var csv=new StringBuilder("workload,sample,variant,ns_per_operation,bytes_per_operation\n");
        for(String workload:List.of("empty_miss","early_hit","late_hit")){
            cap.reset(true);
            if(!workload.equals("empty_miss"))cap.getContainers().get(workload.equals("early_hit")?"pendant":"accessory").getAccessories().setItem(workload.equals("early_hit")?0:1,new ItemStack(AetherItems.IRON_RING.get()));
            var original=OriginalAccessoryQuery.first(cap,originalAliases,ANY);var optimized=cap.getFirstEquipped(ANY);
            if((original==null)!=(optimized==null)||original!=null&&(!original.reference().slotName().equals(optimized.reference().slotName())||original.reference().slot()!=optimized.reference().slot()||!ItemStack.matches(original.stack(),optimized.stack())))throw new AssertionError("Query order/content changed");
            for(int sample=-8;sample<16;sample++)for(int order=0;order<2;order++){
                boolean cached=((sample+order)&1)==0;int iterations=200_000;
                long thread=Thread.currentThread().threadId(),bytes=bean.getThreadAllocatedBytes(thread),start=bean.getCurrentThreadCpuTime();
                for(int n=0;n<iterations;n++)sink=cached?cap.getFirstEquipped(ANY):OriginalAccessoryQuery.first(cap,originalAliases,ANY);
                long nanos=bean.getCurrentThreadCpuTime()-start,allocation=bean.getThreadAllocatedBytes(thread)-bytes;
                if(sample>=0)csv.append(workload).append(',').append(sample).append(',').append(cached?"optimized":"original_port").append(',').append((double)nanos/iterations).append(',').append((double)allocation/iterations).append('\n');
            }
        }
        cap.reset(true);
        var output=Path.of("../../benchmarks/results/accessories.csv");Files.createDirectories(output.getParent());Files.writeString(output,csv);
        System.out.println("ACCESSORY_BENCHMARK_PASSED workloads=3 samples=16 warmups=8 query_order_and_contents=identical thread=server");
    }
}
