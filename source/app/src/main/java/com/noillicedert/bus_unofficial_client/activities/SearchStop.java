package com.noillicedert.bus_unofficial_client.activities;

import com.noillicedert.bus_unofficial_client.entities.NewStop;

/** Остановка вместе с городом-источником и расстоянием для сортировки. */
public final class SearchStop extends NewStop {
    public final String cityId;
    public int distance = -1;

    public SearchStop(NewStop stop, String cityId) {
        super(stop);
        this.cityId = cityId;
    }
}
