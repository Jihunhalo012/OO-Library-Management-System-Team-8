final class Book extends CatalogItem {
    Book(String catalogId, String title, String creator) { super(catalogId, title, creator); }

    @Override String getItemType() { return "BOOK"; }
}
