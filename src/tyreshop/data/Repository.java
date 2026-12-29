package tyreshop.data;

import java.io.*;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import tyreshop.model.Record;


public class Repository<T extends Record> {
    private final File file;
    private final List<T> items = new ArrayList<>();

    Repository(File file) { this.file = file; }

    File getFile() { return file; }
    File getTempFile() { return new File(file.getPath() + ".tmp"); }

    public List<T> all() { return Collections.unmodifiableList(items); }

    public T find(int id) {
        for (T item : items) {
            if (item.getId() == id) return item;
        }
        return null;
    }

    void add(T item) {
        int max = 0;
        for (T other : items) max = Math.max(max, other.getId());
        item.setId(max + 1);
        items.add(item);
    }

    void replace(int id, T item) {
        T old = find(id);
        if (old == null) throw new IllegalArgumentException("Record " + id + " no longer exists.");
        item.setId(id);
        items.set(items.indexOf(old), item);
    }

    void remove(int id) { items.removeIf(item -> item.getId() == id); }

    @SuppressWarnings("unchecked")
    void load() throws IOException {
        items.clear();
        if (!file.exists()) return;
        try (ObjectInputStream in = new ObjectInputStream(
                new BufferedInputStream(Files.newInputStream(file.toPath())))) {
            items.addAll((List<T>) in.readObject());
        } catch (ClassNotFoundException | ClassCastException e) {
            throw new IOException("Unreadable file " + file.getName(), e);
        }
    }


    void writeTemp() throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(
                new BufferedOutputStream(Files.newOutputStream(getTempFile().toPath())))) {
            out.writeObject(new ArrayList<>(items));
        }
    }
}
