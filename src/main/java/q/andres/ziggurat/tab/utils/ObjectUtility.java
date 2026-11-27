package q.andres.ziggurat.tab.utils;

import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ObjectUtility {
    public static BufferedTabObject createTabEntry(String text, TabColumn column, int slot, int ping, SkinTexture skin) {
        return new BufferedTabObject()
                .text(text)
                .column(column)
                .slot(slot)
                .ping(ping)
                .skin(skin);
    }

    public static HashSet<BufferedTabObject> buildFromSections(List<TabObject> left, List<TabObject> middle, List<TabObject> right, List<TabObject> far_right) {
        return Stream.of(left, middle, right, far_right)
                .flatMap(List::stream)
                .map(obj -> ObjectUtility.createTabEntry(obj.getText(), obj.getColumn(), obj.getSlot(), obj.getPing(), obj.getHead()))
                .collect(Collectors.toCollection(HashSet::new));
    }
}
