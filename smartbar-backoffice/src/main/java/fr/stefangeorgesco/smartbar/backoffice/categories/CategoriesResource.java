package fr.stefangeorgesco.smartbar.backoffice.categories;

import io.quarkus.hibernate.orm.rest.data.panache.PanacheEntityResource;

@SuppressWarnings("unused")
public interface CategoriesResource extends PanacheEntityResource<Category, Long> {
}
