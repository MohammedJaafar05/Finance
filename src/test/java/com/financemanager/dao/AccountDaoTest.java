/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit5TestClass.java to edit this template
 */
package com.financemanager.dao;

import com.financemanager.model.Account;
import com.financemanager.model.AccountBalance;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author moody
 */
public class AccountDaoTest {
    
    public AccountDaoTest() {
    }
    
    @BeforeAll
    public static void setUpClass() {
    }
    
    @AfterAll
    public static void tearDownClass() {
    }
    
    @BeforeEach
    public void setUp() {
    }
    
    @AfterEach
    public void tearDown() {
    }

    /**
     * Test of findAll method, of class AccountDao.
     */
    @Test
    public void testFindAll() {
        System.out.println("findAll");
        AccountDao instance = new AccountDaoImpl();
        List<Account> expResult = null;
        List<Account> result = instance.findAll();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of findAllWithBalances method, of class AccountDao.
     */
    @Test
    public void testFindAllWithBalances() {
        System.out.println("findAllWithBalances");
        AccountDao instance = new AccountDaoImpl();
        List<AccountBalance> expResult = null;
        List<AccountBalance> result = instance.findAllWithBalances();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of insert method, of class AccountDao.
     */
    @Test
    public void testInsert() {
        System.out.println("insert");
        Account account = null;
        AccountDao instance = new AccountDaoImpl();
        Account expResult = null;
        Account result = instance.insert(account);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of update method, of class AccountDao.
     */
    @Test
    public void testUpdate() {
        System.out.println("update");
        Account account = null;
        AccountDao instance = new AccountDaoImpl();
        instance.update(account);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of delete method, of class AccountDao.
     */
    @Test
    public void testDelete() {
        System.out.println("delete");
        long id = 0L;
        AccountDao instance = new AccountDaoImpl();
        instance.delete(id);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of hasTransactions method, of class AccountDao.
     */
    @Test
    public void testHasTransactions() {
        System.out.println("hasTransactions");
        long id = 0L;
        AccountDao instance = new AccountDaoImpl();
        boolean expResult = false;
        boolean result = instance.hasTransactions(id);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    public class AccountDaoImpl implements AccountDao {

        public List<Account> findAll() {
            return null;
        }

        public List<AccountBalance> findAllWithBalances() {
            return null;
        }

        public Account insert(Account account) {
            return null;
        }

        public void update(Account account) {
        }

        public void delete(long id) {
        }

        public boolean hasTransactions(long id) {
            return false;
        }
    }
    
}
