package org.example.slideshow;

public interface Iterator {
     boolean hasNext();
     Object next();
     Object preview();
     boolean haspreview();
     int getCurrentIndex();
}