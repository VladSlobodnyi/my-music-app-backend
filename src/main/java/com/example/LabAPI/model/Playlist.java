package com.example.LabAPI.model;

import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;

@Entity
public class Playlist {
    @Id
    @GeneratedValue
    private Long id;

    private String name;

    @ManyToMany
    private List<Track> tracks;
}

