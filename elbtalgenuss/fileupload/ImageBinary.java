package de.elbtalgenuss.fileupload;

import org.salespointframework.files.NamedBinary;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.IOException;

public class ImageBinary implements NamedBinary {

    private final String name;
    private final byte[] content;

    public ImageBinary(String name, byte[] content) {
        this.name = name;
        this.content = content;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public InputStream getInputStream() throws IOException {
        return new ByteArrayInputStream(content);
    }
}