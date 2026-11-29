package com.dailyhabit.repository;

import com.dailyhabit.model.Category;

import java.util.List;
import java.util.Optional;

/** Akses data tabel categories. */
public class CategoryRepository {

    public List<Category> findAll() {
        // TODO: SELECT * FROM categories ORDER BY name
        throw new UnsupportedOperationException("TODO");
    }

    public Optional<Category> findById(int id) {
        // TODO: SELECT * FROM categories WHERE id = ?
        throw new UnsupportedOperationException("TODO");
    }
}
