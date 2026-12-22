package poly.dao;

import poly.entity.User;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.TypedQuery;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class UserManager {
    private final EntityManagerFactory factory = Persistence.createEntityManagerFactory("PolyOE",
            Collections.<String, Object>singletonMap("javax.persistence.jdbc.password",
                    Objects.requireNonNull(System.getenv("POLYOE_DB_PASSWORD"),
                            "Set the POLYOE_DB_PASSWORD environment variable")));
    private final EntityManager em = factory.createEntityManager();

    public void findAll() {
        List<User> users = em.createQuery("SELECT o FROM User o", User.class).getResultList();
        for (User user : users) {
            System.out.println(user.getFullname() + ":" + user.getAdmin());
        }
    }

    public void findById() {
        User user = em.find(User.class, "U01");
        if (user != null) {
            System.out.println(user.getFullname() + ":" + user.getAdmin());
        }
    }

    public void create() {
        EntityManager transactionManager = factory.createEntityManager();
        try {
            transactionManager.getTransaction().begin();
            transactionManager.persist(new User("U01", "123", "teo@gmail.com", "Tèo", false));
            transactionManager.getTransaction().commit();
        } catch (RuntimeException e) {
            if (transactionManager.getTransaction().isActive()) {
                transactionManager.getTransaction().rollback();
            }
            throw e;
        } finally {
            transactionManager.close();
        }
    }

    public void update() {
        EntityManager transactionManager = factory.createEntityManager();
        try {
            transactionManager.getTransaction().begin();
            User user = transactionManager.find(User.class, "U01");
            if (user != null) {
                user.setFullname("Nguyễn Văn Tèo");
                user.setEmail("teonv@gmail.com");
                transactionManager.merge(user);
            }
            transactionManager.getTransaction().commit();
        } catch (RuntimeException e) {
            if (transactionManager.getTransaction().isActive()) {
                transactionManager.getTransaction().rollback();
            }
            throw e;
        } finally {
            transactionManager.close();
        }
    }

    public void deleteById() {
        EntityManager transactionManager = factory.createEntityManager();
        try {
            transactionManager.getTransaction().begin();
            User user = transactionManager.find(User.class, "U01");
            if (user != null) {
                transactionManager.remove(user);
            }
            transactionManager.getTransaction().commit();
        } catch (RuntimeException e) {
            if (transactionManager.getTransaction().isActive()) {
                transactionManager.getTransaction().rollback();
            }
            throw e;
        } finally {
            transactionManager.close();
        }
    }

    public void findByEmailAndAdmin() {
        TypedQuery<User> query = em.createQuery(
                "SELECT o FROM User o WHERE o.email LIKE :search AND o.admin = :role", User.class);
        query.setParameter("search", "%@fpt.edu.vn");
        query.setParameter("role", false);
        for (User user : query.getResultList()) {
            System.out.println(user.getFullname() + ":" + user.getEmail());
        }
    }

    public void findPage3() {
        int pageNumber = 2;
        int pageSize = 5;
        List<User> users = em.createQuery("SELECT o FROM User o", User.class)
                .setFirstResult(pageNumber * pageSize)
                .setMaxResults(pageSize)
                .getResultList();
        for (User user : users) {
            System.out.println(user.getId() + ":" + user.getFullname() + ":" + user.getAdmin());
        }
    }
}
