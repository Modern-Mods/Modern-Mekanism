package mekanism.common.item;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;

/**
 * Since 26.1 item tooltips are appended through a {@link Consumer} instead of a {@link List}. A lot of our helpers still work on lists, so this list forwards everything
 * added to it to the given consumer (the elements are also kept so that the list can be read back).
 */
public final class TooltipList extends AbstractList<Component> {

    private final List<Component> backing = new ArrayList<>();
    private final Consumer<Component> consumer;

    private TooltipList(Consumer<Component> consumer) {
        this.consumer = consumer;
    }

    public static List<Component> of(Consumer<Component> consumer) {
        return new TooltipList(consumer);
    }

    @Override
    public Component get(int index) {
        return backing.get(index);
    }

    @Override
    public int size() {
        return backing.size();
    }

    @Override
    public void add(int index, Component element) {
        //Tooltip lines can only ever be appended to the consumer
        backing.add(element);
        consumer.accept(element);
        modCount++;
    }
}
