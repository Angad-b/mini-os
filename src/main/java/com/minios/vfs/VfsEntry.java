package com.minios.vfs;

public record VfsEntry(String name, String path, boolean isDirectory, long size) {}