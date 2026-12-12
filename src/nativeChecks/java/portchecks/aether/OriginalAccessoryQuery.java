package portchecks.aether;
import com.aetherteam.aether.compat.accessories.api.*;
import com.aetherteam.aether.compat.accessories.api.slot.*;
import com.aetherteam.aether.compat.accessories.impl.slot.SlotReferenceImpl;
import net.minecraft.world.item.ItemStack;
import java.util.*;
import java.util.function.Predicate;
/** Original alias-deduplication query from baseline port commit 7c071be.
 * The benchmark supplies the original LinkedHashMap layout, not the optimized read-only wrapper.
 */
public final class OriginalAccessoryQuery {
    public static SlotEntryReference first(AccessoriesCapability capability, Map<String, AccessoriesContainer> originalAliases, Predicate<ItemStack> predicate) {
        Set<AccessoriesContainer> containers = new LinkedHashSet<>(originalAliases.values());
        for (AccessoriesContainer container : containers) {
            for (int i = 0; i < container.getAccessories().getContainerSize(); i++) {
                ItemStack stack = container.getAccessories().getItem(i);
                if (!stack.isEmpty() && predicate.test(stack)) {
                    final int slotIndex = i;
                    final String sName = container.getSlotName();
                    SlotReference ref = new SlotReferenceImpl(capability.entity(), sName, slotIndex,
                            () -> container.getAccessories().getItem(slotIndex),
                            s -> container.getAccessories().setItem(slotIndex, s));
                    return new SlotEntryReference(ref, stack);
                }
            }
        }
        return null;
    }

}
