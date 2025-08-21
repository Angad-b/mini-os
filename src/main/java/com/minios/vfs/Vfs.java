package com.minios.vfs;

import java.io.IOException;
import java.util.List;

public interface Vfs {
    void mkdirs(String path) throws IOException;
    void writeString(String path, String content) throws IOException;
    String readString(String path) throws IOException;
    List<VfsEntry> list(String dir) throws IOException;
    void delete(String path) throws IOException;

    boolean exists(String path);
    boolean isDirectory(String path);
}