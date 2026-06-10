package repository;

import domain.Account;
import domain.Transaction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

public class TransactionRepository {
    private Map<String, List<Transaction>> txByAccount = new HashMap<>();
//    private List<Transaction> transactions = new ArrayList<>();

    public void add(Transaction transaction) {
        txByAccount.computeIfAbsent(transaction.getAccountNumber(),
                k -> new ArrayList<Transaction>()).add(transaction);
        //OR
        //List<Transaction list = >txByAccount.computeIfAbsent(transaction.getAccountNumber(),
        //          k-> new ArrayList<>());
        //list.add(transaction);
    }
    public void listAllTransactions(String accountNo){
        if(txByAccount.containsKey(accountNo)){
            List<Transaction> list = txByAccount.get(accountNo);
            System.out.println(list.toString());

            System.out.println("\n========== ACCOUNT STATEMENT ==========");
            System.out.println("Account Number: " + accountNo);
            System.out.println("---------------------------------------");

            for (Transaction tx : list) {
                System.out.println("Transaction ID : " + tx.getId());
                System.out.println("Type           : " + tx.getType());
                System.out.println("Amount         : ₹" + tx.getAmount());
                System.out.println("Timestamp      : " + tx.getTimestamp());
                System.out.println("Note           : " + tx.getNote());
                System.out.println("---------------------------------------");
            }
        }else{
            throw new RuntimeException("ACCOUNT DOES NOT EXIST.");
        }
    }
}
