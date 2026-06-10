package service;

import domain.Account;

import java.util.List;

public interface BankService {
    String openAccount(String name,String email,String accountType);

    List<Account> listAccounts();

    void deposit(String accountNo, Double amount, String note);

    void printStatements(String accountNo);

    void withdrawAmt(String accountNo, Double amount, String note);

    void transfer(String from, String to, Double amount, String note);

    List<Account> searchAccountByCustomerName(String name);
}
