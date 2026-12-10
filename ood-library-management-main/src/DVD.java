final class DVD extends CatalogItem {
    DVD(String catalogId, String title, String creator) { super(catalogId, title, creator); }

    @Override String getItemType() { return "DVD"; }
}
