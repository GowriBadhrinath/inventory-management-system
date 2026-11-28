package com.portfolio.inventory_management.entity;

import jakarta.persistence.*;
/*
@Entity — tells Spring/JPA that this Java class represents a database table.

@Table(name = "categories") — connects it to your existing categories table.

@Id — identifies the primary key.

@GeneratedValue — MySQL automatically generates the category ID.

@Column — maps Java fields to the corresponding database columns.

nullable = false — category name cannot be empty at the database level.

unique = true — duplicate category names aren't allowed.
*/

@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Long categoryId;

    @Column(name = "category_name", nullable = false, unique = true, length = 100)
    private String categoryName;

    @Column(name = "description", length = 255)
    private String description;

    // Default constructor
    public Category() {
    }

    // Getters and Setters

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}