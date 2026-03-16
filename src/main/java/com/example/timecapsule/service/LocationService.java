package com.example.timecapsule.service;

import com.speedment.runtime.core.component.transaction.TransactionHandler;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import com.example.timecapsule.persistence.timecapsule.public_.location.Location;
import com.example.timecapsule.persistence.timecapsule.public_.location.LocationImpl;
import com.example.timecapsule.persistence.timecapsule.public_.location.LocationManager;

@Service
public class LocationService {

    private final LocationManager locationManager;
    private final TransactionHandler tx;

    public LocationService(LocationManager locationManager, TransactionHandler tx) {
        this.locationManager = locationManager;
        this.tx = tx;
    }

    public UUID create(Location input) {
        tx.createAndAccept(tr -> {
            locationManager.persist(input);
            tr.commit();
        });
        return input.getId();
    }

    public List<Location> list() {
        return locationManager.stream().toList();
    }

    public void update(UUID id, java.util.function.Consumer<Location> patch) {
        Location l = locationManager.stream()
                .filter(x -> x.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Location not found"));

        patch.accept(l);
        tx.createAndAccept(tr -> {
            locationManager.update(l);
            tr.commit();
        });
    }

    public void delete(UUID id) {
        Location l = locationManager.stream()
                .filter(x -> x.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Location not found"));

        tx.createAndAccept(tr -> {
            locationManager.remove(l);
            tr.commit();
        });
    }

    public Location buildEntity(UUID id, String name, String address, String city, String country,
                                java.math.BigDecimal latitude, java.math.BigDecimal longitude) {
        return new LocationImpl()
                .setId(id)
                .setName(name)
                .setAddress(address)
                .setCity(city)
                .setCountry(country)
                .setLatitude(latitude)
                .setLongitude(longitude);
    }
}