final class Audiobook extends CatalogItem {
    Audiobook(String catalogId, String title, String creator) { super(catalogId, title, creator); }

    @Override String getItemType() { return "AUDIOBOOK"; }
}
