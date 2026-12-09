package fr.stefangeorgesco.smartbar.backoffice.articles;

import fr.stefangeorgesco.smartbar.backoffice.categories.Category;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
@SuppressWarnings("unused")
public class ArticlesRepository implements PanacheRepositoryBase<Article, Long> {

    public List<Article> listAllInCategory(final Category category) {
        return list("category", category);
    }

}
