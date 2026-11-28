package com.klef.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import com.klef.sdp.entity.Role;
import com.klef.sdp.entity.User;
import com.klef.sdp.repository.UserRepository;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class UserRepositoryTest 
{
    @Autowired
    private UserRepository repository;

    @Test
    void testFindAllUsers() 
    {
        List<User> users = repository.findAll();
        assertNotNull(users);//tst caase passed
        assertFalse(users.isEmpty()); //true passed
        System.out.println("Total Users: " + users.size());
    }

    @Test
    void testFindUserById() 
    {
        Optional<User> user = repository.findById(10L); //if id ends with L means long
        assertTrue(user.isPresent());
        assertEquals(10L, user.get().getUserId());
        System.out.println("User ID: " + user.get().getUserId());
        System.out.println("Email: " + user.get().getEmail());//testcase-2 passed
    }

    @Test
    void testFindUserByEmail() 
    {
        Optional<User> user = repository.findByEmail("tulasi@gmail.com");
        assertTrue(user.isPresent());
        assertEquals("tulasi@gmail.com", user.get().getEmail());
        System.out.println("Email: " + user.get().getEmail());
        System.out.println("Role: " + user.get().getRole());//tsc passed
    }

    @Test
    void testFindUserByInvalidEmail() 
    {
        Optional<User> user = repository.findByEmail("notfound@gmail.com");
        assertFalse(user.isPresent());//tsc failed
    }

    @Test
    void testDatabaseConnection() 
    {
        long count = repository.count();
        assertTrue(count >= 0);
        System.out.println("Total Users in Database: " + count);//tsc passed
    }

    @Test
    void testUserDetails() 
    {
        Optional<User> user = repository.findById(10L);
        assertTrue(user.isPresent());
        User foundUser = user.get();
        assertNotNull(foundUser.getName());
        assertNotNull(foundUser.getEmail());
        assertNotNull(foundUser.getPassword());
        assertNotNull(foundUser.getContact());
        assertNotNull(foundUser.getRole());
        System.out.println("Name: " + foundUser.getName());
        System.out.println("Email: " + foundUser.getEmail());
        System.out.println("Role: " + foundUser.getRole());//tsc passed
    }

    @Test
    void testUserRole() 
    {
        Optional<User> user = repository.findById(10L);
        assertTrue(user.isPresent());
        assertEquals("ADMIN", user.get().getRole().name());
        System.out.println("Role: " + user.get().getRole());//tsc passed
    }

    @Test
    void testTotalUserCount() 
    {
        long count = repository.count();
        assertEquals(6L, count);//tsc passed
    }
    
    @Test
    void testUserRoles()
    {
    	List<User> users = repository.findByRole(Role.USER);
    	assertNotNull(users);
    	assertEquals(2,users.size());
    }
    
    
}
