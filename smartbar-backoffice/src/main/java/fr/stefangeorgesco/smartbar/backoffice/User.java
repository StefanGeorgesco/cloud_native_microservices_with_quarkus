package fr.stefangeorgesco.smartbar.backoffice;

import io.quarkus.security.jpa.*;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "sbo_user")
@UserDefinition
@SuppressWarnings("unused")
public class User extends BaseEntity {

    @Username
    public String username;

    // Password is stored in MCF format (Modular Crypt Format) - Default for Quarkus
    @Password(PasswordType.MCF)
    public String password;

    @Roles
    public String roles;
}
