package lruCache;

public class ItemCache {

    public final int    filmId;
    public final String nome;

    public ItemCache(int filmId, String nome) {
        this.filmId = filmId;
        this.nome   = nome;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ItemCache)) return false;
        return this.filmId == ((ItemCache) o).filmId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(filmId);
    }
}
