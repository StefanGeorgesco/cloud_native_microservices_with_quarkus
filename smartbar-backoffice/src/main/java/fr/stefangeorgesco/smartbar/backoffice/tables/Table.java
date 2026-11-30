package fr.stefangeorgesco.smartbar.backoffice.tables;

import fr.stefangeorgesco.smartbar.backoffice.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Entity
@jakarta.persistence.Table(name = "Sbo_Table", uniqueConstraints = {
        @UniqueConstraint(columnNames = "name")
})
@SuppressWarnings("unused")
public class Table extends BaseEntity {

    @NotNull
    public String name;

    @NotNull
    @Positive
    public Integer seatCount;

    @NotNull
    public Boolean active;
}
