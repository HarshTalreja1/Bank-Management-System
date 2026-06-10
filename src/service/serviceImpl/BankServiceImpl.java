package service.serviceImpl;

import domain.Account;
import domain.Customer;
import domain.Transaction;
import domain.Type;
import exceptions.AccountNotFoundException;
import exceptions.InSufficientFundsException;
import exceptions.ValidationException;
import repository.AccountRepository;
import repository.CustomerRepository;
import repository.TransactionRepository;
import service.BankService;
import util.Validation;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class BankServiceImpl implements BankService {
    private final AccountRepository accountRepository = new AccountRepository();
    private final TransactionRepository transactionRepository = new TransactionRepository();
    private final CustomerRepository customerRepository = new CustomerRepository();

    private final Validation<String> validateName = name -> {
        if (name == null || name.isBlank()) {
            throw new ValidationException("NAME IS REQUIRED.");
        }
    };

    private final Validation<String> validateEmail = email -> {
        if (email == null || email.isBlank() || !email.contains("@")) {
            throw new ValidationException("EMAIL IS INVALID.");
        }
    };

    private final Validation<String> validateAccType = accType -> {
        if (accType == null || accType.isBlank() || (!accType.equalsIgnoreCase("SAVINGS") && !accType.equalsIgnoreCase("CURRENT")) ) {
            throw new ValidationException("ACCOUNT TYPE IS INVALID.");
        }
    };

    private final Validation<Double> validateIfAmountIsPositive = amount -> {
        if (amount == null || amount.isNaN() || amount < 0) {
            throw new ValidationException("AMOUNT CANNOT BE NEGATIVE.");
        }
    };
    @Override
    public String openAccount(String name, String email, String accountType) {
        validateName.validate(name);
        validateEmail.validate(email);
        validateAccType.validate(accountType);

        String customerId = UUID.randomUUID().toString();
//        String accountNumber = UUID.randomUUID().toString();
        Customer customer = new Customer(name,email,customerId);
        customerRepository.save(customer);

        String accountNumber = getAccountNumber();
        Account account = new Account(customerId,accountNumber,(double)0,accountType);
        accountRepository.save(account);

        return accountNumber;
    }

    private String getAccountNumber() {
        int temp = accountRepository.findAll().size() + 1;
        String accountNumber = String.format("AC%06d", temp);
        return accountNumber;
    }

    @Override
    public List<Account> listAccounts() {
        return accountRepository.findAll().stream()
                .sorted(Comparator.comparing(Account::getAccountNumber))
                .collect(Collectors.toList());
    }

    @Override
    public void deposit(String accountNo,Double amount,String note) {
        validateIfAmountIsPositive.validate(amount);
        Account account = accountRepository.findAccountByNumber(accountNo)
                .orElseThrow(()->new AccountNotFoundException("ACCOUNT NOT FOUND: "+accountNo) );
        account.setBalance(account.getBalance() + amount);
        Transaction transaction = new Transaction(UUID.randomUUID().toString(), Type.DEPOSIT,accountNo,amount, LocalDateTime.now(),note);
        transactionRepository.add(transaction);
    }

    @Override
    public void printStatements(String accountNo) {
        transactionRepository.listAllTransactions(accountNo);
    }

    @Override
    public void withdrawAmt(String accountNo, Double amount, String note) {
        validateIfAmountIsPositive.validate(amount);
        Account account = accountRepository.findAccountByNumber(accountNo)
                .orElseThrow(()->new AccountNotFoundException("ACCOUNT DOES NOT EXIST. ") );
        if(account.getBalance().compareTo(amount) > 0){
            account.setBalance(account.getBalance() - amount);
            Transaction transaction = new Transaction(UUID.randomUUID().toString(), Type.WITHDRAW,accountNo,amount, LocalDateTime.now(),note);
            transactionRepository.add(transaction);
        }else{
            System.out.println("INSUFFICIENT BALANCE.");
        }
    }

    @Override
    public void transfer(String fromAcc, String toAcc, Double amount,String note) {
        validateIfAmountIsPositive.validate(amount);
        if(fromAcc.equals(toAcc)) throw new RuntimeException("CANNOT TRANSFER TO YOUR OWN ACCOUNT.");
        Account from = accountRepository.findAccountByNumber(fromAcc)
                .orElseThrow(()->new AccountNotFoundException("ACCOUNT DOES NOT EXIST. ") );
        Account to = accountRepository.findAccountByNumber(toAcc)
                .orElseThrow(()->new AccountNotFoundException("ACCOUNT DOES NOT EXIST. ") );
        if(from.getBalance().compareTo(amount) > 0){
            from.setBalance(from.getBalance() - amount);
            to.setBalance(to.getBalance() + amount);

            Transaction fromTransaction = new Transaction(UUID.randomUUID().toString(), Type.TRANSFER_OUT,from.getAccountNumber(),amount, LocalDateTime.now(),note);
            transactionRepository.add(fromTransaction);

            Transaction toTransaction = new Transaction(UUID.randomUUID().toString(), Type.TRANSFER_IN,to.getAccountNumber(),amount, LocalDateTime.now(),note);
            transactionRepository.add(toTransaction);
        }else throw new InSufficientFundsException("INSUFFICIENT BALANCE.");
    }

    @Override
    public List<Account> searchAccountByCustomerName(String name) {
        String query = (name == null)? "" : name.toLowerCase().trim();
        List<Account> result = new ArrayList<>();
        for(Customer c: customerRepository.findAll()){
            if(c.getName()!= null && c.getName().toLowerCase().contains(query)){
                result.addAll(accountRepository.findByCustomerId(c.getId()));
            }
        }
        result.sort(Comparator.comparing(Account::getAccountNumber));
        return result;
    }
}
