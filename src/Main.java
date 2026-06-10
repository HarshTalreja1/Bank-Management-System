import domain.Account;
import service.BankService;
import service.serviceImpl.BankServiceImpl;

import java.util.*;

class Main{
    public static void main() {
        System.out.println("WELCOME TO BANK CONSOLE APP: ");

        BankService bankService = new BankServiceImpl();

        boolean running = true;
        while(running){

            System.out.println("""
            1)OPEN ACCOUNT
            2)DEPOSIT
            3)WITHDRAW
            4)TRANSFER
            5)ACCOUNT STATEMENTS
            6)LIST ACCOUNTS
            7)SEARCH ACCOUNTS BY NAME
            0)EXIT
            """);

            Scanner sc = new Scanner(System.in);
            System.out.println("CHOOSE: ");
            String choice = sc.nextLine().trim();

            switch(choice){
                case "1" -> openAccount(sc,bankService);
                case "2" -> deposit(sc, bankService);
                case "3" -> withdraw(sc,bankService);
                case "4" -> transfer(sc, bankService);
                case "5" -> statements(sc,bankService);
                case "6" -> listAccounts(sc,bankService);
                case "7" -> searchAccount(sc, bankService);
                case "0" -> running = false;
            }

        }

    }

    private static void openAccount(Scanner sc, BankService bankService) {
        System.out.println("CUSTOMER NAME: ");
        String name = sc.nextLine().trim();

        System.out.println("CUSTOMER EMAIL: ");
        String email = sc.nextLine().trim();

        System.out.println("ACCOUNT TYPE(SAVINGS/CURRENT): ");
        String type = sc.nextLine().trim();

        System.out.println("Initial Deposit(optional, 0 for blank): ");
        String amountStr = sc.nextLine().trim();
        if (amountStr.isBlank()) amountStr="0";
        Double initialDeposit = Double.valueOf(amountStr);

        String accountNo = bankService.openAccount(name,email,type);
        if(initialDeposit>0) bankService.deposit(accountNo,initialDeposit,"Initial DEPOSIT");
        System.out.println("Account Opened Successfully. ACCOUNT NO: " + accountNo);
    }

    private static void deposit(Scanner sc,BankService bankService) {
        System.out.println("Enter the Account Number: ");
        String accountNo = sc.nextLine().trim();

        System.out.println("Enter the amount: ");
        Double amount = sc.nextDouble();
        bankService.deposit(accountNo,amount,"Deposit");
        System.out.println("Amount Deposited.");
    }

    private static void withdraw(Scanner sc,BankService bankService) {
        System.out.println("Enter the Account Number: ");
        String accountNo = sc.nextLine().trim();

        System.out.println("Enter the amount: ");
        Double amount = sc.nextDouble();

        bankService.withdrawAmt(accountNo, amount,"WITHDRAWAL");
        System.out.println("Amount withdrawn.");
    }

    private static void transfer(Scanner sc,BankService bankService) {
        System.out.println("FROM ACCOUNT: ");
        String from = sc.nextLine().trim();

        System.out.println("TO ACCOUNT: ");
        String to = sc.nextLine().trim();

        System.out.println("Enter the amount to transfer: ");
        Double amount = sc.nextDouble();

        bankService.transfer(from, to , amount,"TRANSFER");
        System.out.println("Amount transferred successfully.");
    }

    private static void statements(Scanner sc,BankService bankService) {
        System.out.println("Enter the Account Number: ");
        String accountNo = sc.nextLine().trim();

        bankService.printStatements(accountNo);
    }

    private static void listAccounts(Scanner sc,BankService bankService) {
        bankService.listAccounts()
                   .forEach(a-> System.out.println(a.getAccountNumber() + " | "+a.getAccountType() + " | "+a.getBalance()) );
    }

    private static void searchAccount(Scanner sc, BankService bankService) {
        System.out.println("Enter the CUSTOMER'S NAME: ");
        String name = sc.nextLine().trim();

        bankService.searchAccountByCustomerName(name).forEach(
                account -> System.out.println(account.getAccountNumber() +" | "+account.getAccountType()+" | "+account.getBalance()));
    }
}
