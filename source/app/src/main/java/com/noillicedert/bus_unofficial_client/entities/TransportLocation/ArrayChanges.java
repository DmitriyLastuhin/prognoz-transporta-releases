package com.noillicedert.bus_unofficial_client.entities.TransportLocation;

import java.util.HashSet;
import java.util.Iterator;
import java.util.concurrent.atomic.AtomicInteger;
/* loaded from: classes.dex */
public class ArrayChanges {
    public HashSet<Integer> updated = new HashSet<>();
    private HashSet<AtomicInteger> inserted = new HashSet<>();

    public void addInserted(int i) {
        Iterator<AtomicInteger> it = this.inserted.iterator();
        while (it.hasNext()) {
            it.next().incrementAndGet();
        }
        this.inserted.add(new AtomicInteger(i));
    }
}
