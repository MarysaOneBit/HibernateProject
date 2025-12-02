package jm.task.core.jdbc.dao;

import jm.task.core.jdbc.model.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import jm.task.core.jdbc.util.Util;

import java.util.List;

public class UserDaoHibernateImpl implements UserDao {

    private final SessionFactory sessionFactory = new Util().getSessionFactory();

    public UserDaoHibernateImpl() {}

    @Override
    public void createUsersTable() {
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();

            session.createNativeQuery("""
                    CREATE TABLE IF NOT EXISTS Users (
                        id INTEGER PRIMARY KEY AUTO_INCREMENT,
                        name VARCHAR(255),
                        lastName VARCHAR(255),
                        age INTEGER
                    );
                    """).executeUpdate();

            session.getTransaction().commit();
        } catch (RuntimeException e) {
            e.printStackTrace();
            rollbackQuietly();
        }
    }

    @Override
    public void dropUsersTable() {
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();

            session.createNativeQuery("DROP TABLE IF EXISTS Users").executeUpdate();

            session.getTransaction().commit();
        } catch (RuntimeException e) {
            e.printStackTrace();
            rollbackQuietly();
        }
    }

    @Override
    public void saveUser(String name, String lastName, byte age) {
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();

            User user = new User(name, lastName, age);
            session.save(user);

            session.getTransaction().commit();
        } catch (RuntimeException e) {
            e.printStackTrace();
            rollbackQuietly();
        }
    }

    @Override
    public void removeUserById(long id) {
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();

            User user = session.get(User.class, id);
            if (user != null) {
                session.delete(user);
            }

            session.getTransaction().commit();
        } catch (RuntimeException e) {
            e.printStackTrace();
            rollbackQuietly();
        }
    }

    @Override
    public List<User> getAllUsers() {
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();

            List<User> users = session.createQuery("from User", User.class).getResultList();

            session.getTransaction().commit();
            return users;

        } catch (RuntimeException e) {
            e.printStackTrace();
            rollbackQuietly();
            return null;
        }
    }

    @Override
    public void cleanUsersTable() {
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();

            session.createQuery("delete from User").executeUpdate();

            session.getTransaction().commit();
        } catch (RuntimeException e) {
            e.printStackTrace();
            rollbackQuietly();
        }
    }

    private void rollbackQuietly() {
        try (Session session = sessionFactory.getCurrentSession()) {
            if (session.getTransaction().isActive()) {
                session.getTransaction().rollback();
            }
        } catch (Exception ignore) {}
    }
}
