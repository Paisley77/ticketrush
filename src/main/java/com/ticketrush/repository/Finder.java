package com.ticketrush.repository;

import java.util.Optional;

public interface Finder<ID, ENTITY> {
    Optional<ENTITY> findById(ID id);
}
