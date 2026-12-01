package com.project;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;

public class Manager {

    private static SessionFactory factory;

    // Inicialitza la fàbrica de sessions d'Hibernate registrant les entitats JPA
    public static void createSessionFactory() {
        try {
            Configuration configuration = new Configuration();
            configuration.addAnnotatedClass(Ciutat.class);
            configuration.addAnnotatedClass(Ciutada.class);

            StandardServiceRegistry serviceRegistry = new StandardServiceRegistryBuilder()
                .applySettings(configuration.getProperties())
                .build();
            factory = configuration.buildSessionFactory(serviceRegistry);
        } catch (Throwable ex) {
            System.err.println("Error al crear SessionFactory: " + ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    // Tanca la connexió global d'Hibernate en finalitzar el programa
    public static void close() {
        if (factory != null) {
            factory.close();
        }
    }

    // Insereix una nova ciutat a la base de dades
    public static Ciutat addCiutat(String nom, String pais, int poblacio) {
        Session session = factory.openSession();
        Transaction tx = null;
        Ciutat result = null;
        try {
            tx = session.beginTransaction();
            result = new Ciutat(nom, pais, poblacio);
            session.persist(result);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
        return result;
    }

    // Insereix un nou ciutadà a la base de dades
    public static Ciutada addCiutada(String nom, String cognom, int edat) {
        Session session = factory.openSession();
        Transaction tx = null;
        Ciutada result = null;
        try {
            tx = session.beginTransaction();
            result = new Ciutada(nom, cognom, edat);
            session.persist(result);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
        return result;
    }

    // Actualitza les dades d'una ciutat i sincronitza la seva llista de ciutadans
    public static void updateCiutat(long ciutatId, String nom, String pais, int poblacio, Set<Ciutada> ciutadans) {
        Session session = factory.openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Ciutat ciutat = session.find(Ciutat.class, ciutatId);
            if (ciutat != null) {
                ciutat.setNom(nom);
                ciutat.setPais(pais);
                ciutat.setPoblacio(poblacio);

                if (ciutadans != null) {
                    // Desvinculem els ciutadans anteriors abans d'assignar els nous
                    for (Ciutada oldC : ciutat.getCiutadans()) {
                        oldC.setCiutat(null);
                    }
                    ciutat.getCiutadans().clear();

                    // Recuperem cada ciutadà actualitzat de la BD i el vinculem a la ciutat
                    for (Ciutada c : ciutadans) {
                        Ciutada managedCiutada = session.find(Ciutada.class, c.getCiutadaId());
                        if (managedCiutada != null) {
                            managedCiutada.setCiutat(ciutat);
                            ciutat.getCiutadans().add(managedCiutada);
                        }
                    }
                }
                session.merge(ciutat);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
    }

    // Actualitza les dades bàsiques d'un ciutadà existent
    public static void updateCiutada(long ciutadaId, String nom, String cognom, int edat) {
        Session session = factory.openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Ciutada ciutada = session.find(Ciutada.class, ciutadaId);
            if (ciutada != null) {
                ciutada.setNom(nom);
                ciutada.setCognom(cognom);
                ciutada.setEdat(edat);
                session.merge(ciutada);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
    }

    // Recupera una ciutat pel seu ID juntament amb els seus ciutadans associats
    public static Ciutat getCiutatWithCiutadans(long ciutatId) {
        Session session = factory.openSession();
        Ciutat ciutat = null;
        try {
            ciutat = session.find(Ciutat.class, ciutatId);
        } finally {
            session.close();
        }
        return ciutat;
    }

    // Cerca qualsevol entitat pel seu identificador
    public static Object getById(Class<?> clazz, long id) {
        Session session = factory.openSession();
        Object obj = null;
        try {
            obj = session.find(clazz, id);
        } finally {
            session.close();
        }
        return obj;
    }

    // Elimina un registre de la base de dades segons la seva classe i ID
    public static void delete(Class<?> clazz, Serializable id) {
        Session session = factory.openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Object obj = session.find(clazz, id);
            if (obj != null) {
                // Si esborrem una ciutat, deixem a null la referència dels seus ciutadans
                if (obj instanceof Ciutat) {
                    Ciutat c = (Ciutat) obj;
                    for (Ciutada ciutada : c.getCiutadans()) {
                        ciutada.setCiutat(null);
                    }
                    c.getCiutadans().clear();
                }
                session.remove(obj);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
    }

    // Llista tots els registres d'una entitat aplicant un filtre WHERE opcional
    public static Collection<?> listCollection(Class<?> clazz, String where) {
        Session session = factory.openSession();
        List<?> result = null;
        try {
            String hql = "FROM " + clazz.getName();
            if (where != null && !where.isEmpty()) {
                hql += " WHERE " + where;
            }
            result = session.createQuery(hql, clazz).list();
        } finally {
            session.close();
        }
        return result;
    }

    // Sobrecàrrega per llistar tots els registres sense filtre WHERE
    public static Collection<?> listCollection(Class<?> clazz) {
        return listCollection(clazz, "");
    }

    // Converteix una col·lecció d'entitats en un String formatat línia per línia
    public static String collectionToString(Class<?> clazz, Collection<?> collection) {
        StringBuilder txt = new StringBuilder();
        for (Object obj : collection) {
            txt.append(obj.toString()).append("\n");
        }
        return txt.toString();
    }
}
