package fr.stefangeorgesco.smartbar.backoffice.articles;

import fr.stefangeorgesco.smartbar.backoffice.BaseEntity;
import fr.stefangeorgesco.smartbar.backoffice.categories.Category;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

@Entity
@Table(uniqueConstraints = {
        @UniqueConstraint(columnNames = {"name", "category_id"})
})
@NamedQuery(name = "Article.byCategory", query = "from Article where category.id = :id order by price desc")
@NamedQuery(name = "Article.nameContaining",
        query = "from Article where name like concat('%', ?1, '%') order by price desc")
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
}
