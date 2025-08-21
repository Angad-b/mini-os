package com.minios.vfs;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryVfs implements Vfs {
    private final Map<String, byte[]> files = new ConcurrentHashMap<>();
    private final Set<String> dirs = ConcurrentHashMap.newKeySet();

    public InMemoryVfs() {
        dirs.add("/"); // root
    }

    @Override
    public void mkdirs(String path) {
        String p = norm(path);
        if ("/".equals(p)) return;
        // add every parent segment
        String[] parts = p.substring(1).split("/");
        String cur = "";
        for (String part : parts) {
            cur += "/" + part;
            dirs.add(cur);
        }
    }

    @Override
    public void writeString(String path, String content) throws IOException {
        String p = norm(path);
        String parent = parentOf(p);
        mkdirs(parent);
        files.put(p, content.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public String readString(String path) throws IOException {
        String p = norm(path);
        byte[] b = files.get(p);
        if (b == null) throw new IOException("No such file: " + p);
        return new String(b, StandardCharsets.UTF_8);
    }

    @Override
    public List<VfsEntry> list(String dir) {
        String d = norm(dir);
        if (!dirs.contains(d)) return List.of();

        Set<String> children = new HashSet<>();

        // find child dirs
        for (String dd : dirs) {
            if (dd.equals(d)) continue;
            if (isDirectChild(d, dd)) children.add(dd);
        }
        // find child files
        for (String f : files.keySet()) {
            if (isDirectChild(d, f)) children.add(f);
        }

        List<VfsEntry> out = new ArrayList<>();
        for (String c : children) {
            boolean isDir = dirs.contains(c) && !files.containsKey(c);
            long size = isDir ? 0 : files.getOrDefault(c, new byte[0]).length;
            out.add(new VfsEntry(nameOf(c), c, isDir, size));
        }
        // sort: dirs first, then files, alphabetically
        out.sort(Comparator
                .comparing(VfsEntry::isDirectory).reversed()
                .thenComparing(VfsEntry::name, String.CASE_INSENSITIVE_ORDER));
        return out;
    }

    @Override
    public void delete(String path) {
        String p = norm(path);
        if (files.containsKey(p)) {
            files.remove(p);
            return;
        }
        // delete dir recursively
        if (dirs.contains(p)) {
            var toRemoveFiles = new ArrayList<String>();
            for (String f : files.keySet()) if (f.startsWith(p + "/")) toRemoveFiles.add(f);
            for (String f : toRemoveFiles) files.remove(f);

            var toRemoveDirs = new ArrayList<String>();
            for (String d : dirs) if (!d.equals("/") && d.startsWith(p + "/")) toRemoveDirs.add(d);
            for (String d : toRemoveDirs) dirs.remove(d);
            if (!p.equals("/")) dirs.remove(p);
        }
    }

    @Override public boolean exists(String path) {
        String p = norm(path);
        return files.containsKey(p) || dirs.contains(p);
    }

    @Override public boolean isDirectory(String path) {
        String p = norm(path);
        return dirs.contains(p) && !files.containsKey(p);
    }

    // ---------- helpers ----------
    private String norm(String p) {
        if (p == null || p.isEmpty()) return "/";
        String s = p.replace('\\', '/').trim();
        if (!s.startsWith("/")) s = "/" + s;
        if (s.length() > 1 && s.endsWith("/")) s = s.substring(0, s.length() - 1);
        return s;
    }

    private String parentOf(String p) {
        if ("/".equals(p)) return "/";
        int i = p.lastIndexOf('/');
        return (i <= 0) ? "/" : p.substring(0, i);
    }

    private String nameOf(String p) {
        if ("/".equals(p)) return "/";
        int i = p.lastIndexOf('/');
        return (i < 0) ? p : p.substring(i + 1);
    }

    private boolean isDirectChild(String dir, String candidate) {
        if (dir.equals(candidate)) return false;
        if (!candidate.startsWith(dir.endsWith("/") ? dir : dir + "/")) return false;
        String rest = candidate.substring(dir.length());
        if (rest.startsWith("/")) rest = rest.substring(1);
        return !rest.isEmpty() && !rest.contains("/");
    }
}