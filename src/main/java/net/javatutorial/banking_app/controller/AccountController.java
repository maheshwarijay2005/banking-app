package net.javaguides.banking_app.controller;

import net.javaguides.banking_app.dto.AccountDto;
import net.javaguides.banking_app.dto.TransactionDto;
import net.javaguides.banking_app.dto.TransferFundDto;
import net.javaguides.banking_app.service.AccountService;
import net.javaguides.banking_app.service.RedisService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    private final AccountService accountService;
    private final RedisService redisService;

    public AccountController(AccountService accountService, RedisService redisService) {
        this.accountService = accountService;
        this.redisService = redisService;
    }

    //Add account Rest Api
    @PostMapping
    public ResponseEntity<AccountDto> addAccount(@RequestBody AccountDto accountDto){
        AccountDto createdAccount = accountService.createAccount(accountDto);
        if (createdAccount != null && createdAccount.id() != null) {
            redisService.set("account:" + createdAccount.id(), createdAccount, 600L);
        }
        return new ResponseEntity<>(createdAccount, HttpStatus.CREATED);
    }

    // Get Account REST Api with Redis Caching
    @GetMapping("/{id}")
    public ResponseEntity<AccountDto> getAccountbyId(@PathVariable Long id){
        String redisKey = "account:" + id;
        AccountDto cachedAccount = redisService.get(redisKey, AccountDto.class);
        if (cachedAccount != null) {
            return new ResponseEntity<>(cachedAccount, HttpStatus.OK);
        }

        AccountDto accountDto = accountService.getAccountById(id);
        redisService.set(redisKey, accountDto, 600L);
        return new ResponseEntity<>(accountDto, HttpStatus.OK);
    }

    //Deposit Rest Api
    @PutMapping("/{id}/deposit")
    public ResponseEntity<AccountDto> deposit(@PathVariable Long id,@RequestBody HashMap<String, Double> request){
        Double amount = request.get("amount");
        AccountDto accountDto = accountService.deposit(id,amount);
        redisService.set("account:" + id, accountDto, 600L);
        return new ResponseEntity<>(accountDto, HttpStatus.OK);
    }

    //Withdraw
    @PutMapping("{id}/withdraw")
    public ResponseEntity<AccountDto> withdraw(@PathVariable Long id, @RequestBody HashMap<String, Double> request){
        Double amount = request.get("amount");
        AccountDto accountDto = accountService.withdraw(id,amount);
        redisService.set("account:" + id, accountDto, 600L);
        return new ResponseEntity<>(accountDto, HttpStatus.OK);
    }

    //Get aLL accounts api
    @GetMapping
    public ResponseEntity<List<AccountDto>> getAllAccounts(){
        List<AccountDto> accountDtos = accountService.getAllAccounts();
        return new ResponseEntity<>(accountDtos, HttpStatus.OK);
    }

    //Delete Account RestApi
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAccountById(@PathVariable Long id){
        accountService.deleteAccountById(id);
        redisService.delete("account:" + id);
        return new ResponseEntity<>("Account is deleted successfully",HttpStatus.OK);
    }

    //Build transfer RestApi
    @PostMapping("/transfer")
    public ResponseEntity<String> transferFundDto (@RequestBody TransferFundDto transferFundDto){
        accountService.transferFunds(transferFundDto);
        if (transferFundDto.fromAccountId() != null) {
            redisService.delete("account:" + transferFundDto.fromAccountId());
        }
        if (transferFundDto.toAccountId() != null) {
            redisService.delete("account:" + transferFundDto.toAccountId());
        }
        return new ResponseEntity<>("Transcation Successful", HttpStatus.OK);
    }

    @GetMapping("/{id}/transactions")
    public ResponseEntity<List<TransactionDto>> fetchAccountTransaction (@PathVariable("id") Long accountId){
        List<TransactionDto> transactions = accountService.getTransactions(accountId);
        return new ResponseEntity<>(transactions, HttpStatus.OK);
    }
}

