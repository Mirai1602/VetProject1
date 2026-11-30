package com.proyectofinal.veterinarialosarcos.utils;

import io.github.cdimascio.dotenv.Dotenv;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;

public class JpaUtil {

    private static final String UNIDAD = "veterinariaPU";

    private static final EntityManagerFactory emf = crear();

    private static EntityManagerFactory crear() {
        Dotenv dotenv = Dotenv.configure()
                .ignoreIfMissing()
                .load();

        Map<String, String> propiedades = new HashMap<>();
        propiedades.put("jakarta.persistence.jdbc.url", dotenv.get("DB_URL"));
        propiedades.put("jakarta.persistence.jdbc.user", dotenv.get("DB_USER"));
        propiedades.put("jakarta.persistence.jdbc.password", dotenv.get("DB_PASSWORD"));

        EntityManagerFactory factory = Persistence.createEntityManagerFactory(UNIDAD, propiedades);

        crearAdminInicial(factory, dotenv);

        return factory;
    }

    private static void crearAdminInicial(EntityManagerFactory factory, Dotenv dotenv) {
        String nombre = dotenv.get("ADMIN_NOMBRE");
        String email = dotenv.get("ADMIN_EMAIL");
        String hash = dotenv.get("ADMIN_PASSWORD");

        if (nombre == null || nombre.isBlank()
                || email == null || email.isBlank()
                || hash == null || hash.isBlank()) {
            System.err.println("[JpaUtil] Variables ADMIN_* incompletas o .env no encontrado; se omite crear admin.");
            return;
        }

        EntityManager em = factory.createEntityManager();
        try {
            em.getTransaction().begin();
            int filas = em.createNativeQuery(
                            "INSERT INTO usuarios (nombres, email, contrasenia, negocio) " +
                                    "VALUES (:nombres, :email, :contrasenia, 'admin') " +
                                    "ON CONFLICT (email) DO NOTHING"
                    )
                    .setParameter("nombres", nombre)
                    .setParameter("email", email)
                    .setParameter("contrasenia", hash)
                    .executeUpdate();
            em.getTransaction().commit();
            System.out.println("[JpaUtil] Seed admin ejecutado. Filas insertadas: " + filas);
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public static EntityManagerFactory getEntityManagerFactory() {
        return emf;
    }

    public static EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public static void stop() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}
