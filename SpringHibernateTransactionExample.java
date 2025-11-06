// SpringHibernateTransactionExample.java
package com.example.bankingsystem;

import javax.persistence.*;
import org.hibernate.*;
import org.hibernate.cfg.Configuration;
import org.springframework.context.annotation.*;
import org.springframework.stereotype.*;
import org.springframework.transaction.annotation.*;

@Entity
@Table(name = "account")
class Account {
    @Id
    @Column(name = "account_id")
    private int accountId;

    @Column(name = "balance")
    private double balance;

    public Account() {}

    public Account(int accountId, double balance) {
        this.accountId = accountId;
        this.balance = balance;
    }

    public int getAccountId() { return accountId; }
    public double getBalance() { return balance; }

    public void setBalance(double balance) { this.balance = balance; }
}

@Repository
class AccountDAO {

    private static SessionFactory factory = new Configuration().configure().buildSessionFactory();

    public Account getAccount(int id) {
        Session session = factory.openSession();
        Account account = session.get(Account.class, id);
        session.close();
        return account;
    }

    public void updateAccount(Account account) {
        Session session = factory.openSession();
        Transaction tx = session.beginTransaction();
        session.update(account);
        tx.commit();
        session.close();
    }
}

@Service
class BankingService {

    private final AccountDAO accountDAO;

    public BankingService(AccountDAO accountDAO) {
        this.accountDAO = accountDAO;
    }

    @Transactional
    public void transferFunds(int fromAccountId, int toAccountId, double amount) {
        Account from = accountDAO.getAccount(fromAccountId);
        Account to = accountDAO.getAccount(toAccountId);

        from.setBalance(from.getBalance() - amount);
        to.setBalance(to.getBalance() + amount);

        accountDAO.updateAccount(from);
        accountDAO.updateAccount(to);
    }
}

@Configuration
@EnableTransactionManagement
class AppConfig {

    @Bean
    public AccountDAO accountDAO() {
        return new AccountDAO();
    }

    @Bean
    public BankingService bankingService() {
        return new BankingService(accountDAO());
    }
}

public class SpringHibernateTransactionExample {
    public static void main(String[] args) {
        ApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);
        BankingService service = context.getBean(BankingService.class);

        service.transferFunds(1, 2, 1000.0);
        System.out.println("Transaction Successful!");
    }
}
