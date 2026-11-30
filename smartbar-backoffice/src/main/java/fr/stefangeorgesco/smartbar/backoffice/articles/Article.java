package fr.stefangeorgesco.smartbar.backoffice.articles;

import fr.stefangeorgesco.smartbar.backoffice.BaseEntity;
import fr.stefangeorgesco.smartbar.backoffice.categories.Category;
import io.quarkus.panache.common.Sort;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(uniqueConstraints = {
        @UniqueConstraint(columnNames = {"name", "category_id"})
})
@SuppressWarnings("unused")
public class Article extends BaseEntity {

    @NotNull
    public String name;

    @NotNull
    @Positive
    public BigDecimal price;

    @NotNull
    public String description;

    @NotNull
    public String pictureBase64;

    @ManyToOne(optional = false)
    @JoinColumn(name = "category_id")
    public Category category;

    public static List<Article> listByCategory(Category category) {
        return list("category", Sort.by("price", Sort.Direction.Descending), category);
    }
}
