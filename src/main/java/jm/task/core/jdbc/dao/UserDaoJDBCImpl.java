package jm.task.core.jdbc.dao;

import jm.task.core.jdbc.model.User;
import jm.task.core.jdbc.util.Util;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDaoJDBCImpl implements UserDao {

    public UserDaoJDBCImpl() {

    }

    public void createUsersTable() {
        String sqlCreateTable = """
                CREATE TABLE IF NOT EXISTS Users (
                id int primary key auto_increment,
                name VARCHAR(255),
                lastName VARCHAR(255),
                age INT)
                
                """;
        try (var con = Util.getConnection(); Statement stmt = con.createStatement()) {

            stmt.executeUpdate(sqlCreateTable);


        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void dropUsersTable() {
        String sqlDropTable = """
                DROP  TABLE Users;
                """;
        try (var con = Util.getConnection(); Statement stmt = con.createStatement()) {


            stmt.executeUpdate(sqlDropTable);


        } catch (SQLException e) {
            System.out.println("Table not dropped " + e.getMessage());
        }
    }

    public void saveUser(String name, String lastName, byte age) {

        String sql = "INSERT INTO Users (name, lastName, age) VALUES (?, ?, ?)";
        try (var con = Util.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, lastName);
            ps.setInt(3, age);
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }

    }

    public void removeUserById(long id) {

        String sqlDeleteFindId = """
                delete from Users where id = ?;
                """;
        try (var con = Util.getConnection()) {
            PreparedStatement ps = con.prepareStatement(sqlDeleteFindId);
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    public List<User> getAllUsers() {
        List<User> users = new ArrayList<User>();

        String sql = "SELECT * FROM Users";

        try (var con = Util.getConnection(); Statement stmt = con.createStatement()) {
            ResultSet resultSet = stmt.executeQuery(sql);
            while (resultSet.next()) {
                User user = new User();
                user.setId((long) resultSet.getInt("id"));
                user.setName(resultSet.getString("name"));
                user.setLastName(resultSet.getString("lastName"));
                user.setAge(resultSet.getByte("age"));
                users.add(user);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }


        return users;
    }

    public void cleanUsersTable() {

        String sqlDeleteDataUsersTable = """
                delete from Users;
                """;
        try (var con = Util.getConnection(); Statement stmt = con.createStatement()) {
            stmt.executeUpdate(sqlDeleteDataUsersTable);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
