package org.example.slideshow;

import java.io.File;
import java.io.FilenameFilter;
import java.util.NoSuchElementException;

public class ImageCollection implements Aggregate {
    private File[] files;
    private String currentFilter = "all";

    public ImageCollection(File directory) {
        this(directory, "all");
    }

    public ImageCollection(File directory, String filter) {
        this.currentFilter = filter;
        loadFiles(directory, filter);
    }

    private void loadFiles(File directory, String filter) {
        if (directory != null && directory.exists() && directory.isDirectory()) {
            FilenameFilter imageFilter = (dir, name) -> {
                String lowerName = name.toLowerCase();
                switch (filter) {
                    case "jpg":
                        return lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg");
                    case "png":
                        return lowerName.endsWith(".png");
                    case "gif":
                        return lowerName.endsWith(".gif");
                    default:
                        return lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") ||
                                lowerName.endsWith(".png") || lowerName.endsWith(".gif") ||
                                lowerName.endsWith(".bmp");
                }
            };
            this.files = directory.listFiles(imageFilter);
            if (this.files == null) {
                this.files = new File[0];
            }
        } else {
            this.files = new File[0];
        }
    }

    public void setFilter(String filter) {
        if (!this.currentFilter.equals(filter)) {
            this.currentFilter = filter;
            File directory = getDirectory();
            loadFiles(directory, filter);
        }
    }

    private File getDirectory() {
        if (files != null && files.length > 0) {
            return files[0].getParentFile();
        }
        return null;
    }

    public Iterator getIterator() {
        return new ImageFileIterator();
    }

    public File getFile(int index) {
        if (index >= 0 && index < files.length) {
            return files[index];
        }
        return null;
    }

    public int size() {
        return files.length;
    }

    class ImageFileIterator implements Iterator {
        private int currentIndex = 0;

        @Override
        public boolean hasNext() {
            return files.length > 0 && currentIndex < files.length - 1;
        }

        @Override
        public Object next() {
            if (files.length == 0) {
                return null;
            }
            if (hasNext()) {
                currentIndex++;
            } else {
                currentIndex = 0;
            }
            return files[currentIndex];
        }

        @Override
        public Object preview() {
            if (files.length == 0) {
                return null;
            }
            if (haspreview()) {
                currentIndex--;
            } else {
                currentIndex = files.length - 1;
            }
            return files[currentIndex];
        }

        @Override
        public boolean haspreview() {
            return files.length > 0 && currentIndex > 0;
        }

        @Override
        public int getCurrentIndex() {
            return currentIndex;
        }

        public void reset() {
            currentIndex = 0;
        }

        public void setCurrentIndex(int index) {
            if (index >= 0 && index < files.length) {
                currentIndex = index;
            }
        }
    }
}