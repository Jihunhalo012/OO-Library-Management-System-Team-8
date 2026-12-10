import java.util.LinkedHashMap;
import java.util.Map;

/** Keeps all catalog items and finds items and copies by ID. */
final class Catalog {
    private final Map<String, CatalogItem> items = new LinkedHashMap<>();

    void addItem(CatalogItem item) {
        if (items.putIfAbsent(item.getCatalogId(), item) != null) {
            throw new IllegalArgumentException("Duplicate catalog ID: " + item.getCatalogId());
        }
    }

    CatalogItem findItem(String catalogId) {
        CatalogItem item = items.get(catalogId);
        if (item == null) throw new LibraryException("Unknown item: " + catalogId);
        return item;
    }

    ItemCopy findCopy(String copyId) {
        for (CatalogItem item : items.values()) {
            for (ItemCopy copy : item.getCopies()) {
                if (copy.getCopyId().equals(copyId)) return copy;
            }
        }
        throw new LibraryException("Unknown copy: " + copyId);
    }
}
