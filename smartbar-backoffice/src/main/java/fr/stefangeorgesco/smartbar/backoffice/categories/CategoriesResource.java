package fr.stefangeorgesco.smartbar.backoffice.categories;

import io.quarkus.hibernate.reactive.rest.data.panache.PanacheEntityResource;

@SuppressWarnings("unused")
public interface CategoriesResource extends PanacheEntityResource<Category, Long> {
}
