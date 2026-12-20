package com.example.bikeshop.config;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Shopping cart of the current visitor (one instance per HTTP session). */
@Component
@SessionScope
public class Cart {

    private final Set<Long> bikeIds = new LinkedHashSet<>();

    public void add(long bikeId) { bikeIds.add(bikeId); }
    public void remove(long bikeId) { bikeIds.remove(bikeId); }
    public void clear() { bikeIds.clear(); }
    public int size() { return bikeIds.size(); }
    public boolean isEmpty() { return bikeIds.isEmpty(); }
    public List<Long> getBikeIds() { return new ArrayList<>(bikeIds); }
}
