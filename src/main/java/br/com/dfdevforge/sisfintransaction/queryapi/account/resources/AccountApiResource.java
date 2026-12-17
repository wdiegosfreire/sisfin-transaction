package br.com.dfdevforge.sisfintransaction.queryapi.account.resources;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.dfdevforge.sisfintransaction.commons.exceptions.BaseException;
import br.com.dfdevforge.sisfintransaction.queryapi.account.dtos.AccountDto;
import br.com.dfdevforge.sisfintransaction.queryapi.account.services.AccountQueryService;

/**
 * Camada REST somente leitura de Account, para chamadas secundarias de tela (ex.: combos dependentes).
 * Os comandos de tela (accessModule, executeRegistration etc.) continuam em AccountResource.
 */
@RestController
@RequestMapping(value = "/api/v1/accounts")
public class AccountApiResource {
	private final AccountQueryService accountQueryService;

	@Autowired
	public AccountApiResource(AccountQueryService accountQueryService) {
		this.accountQueryService = accountQueryService;
	}

	@GetMapping
	public ResponseEntity<List<AccountDto>> findAll(@RequestParam(required = false) Integer level) throws BaseException {
		if (level == null)
			return ResponseEntity.ok(this.accountQueryService.findAll());

		return ResponseEntity.ok(this.accountQueryService.findAllByLevel(level));
	}

	@GetMapping(value = "/{identity}")
	public ResponseEntity<AccountDto> findByIdentity(@PathVariable Long identity) throws BaseException {
		return ResponseEntity.ok(this.accountQueryService.findByIdentity(identity));
	}

	@GetMapping(value = "/{identity}/children")
	public ResponseEntity<List<AccountDto>> findChildren(@PathVariable Long identity) throws BaseException {
		return ResponseEntity.ok(this.accountQueryService.findChildren(identity));
	}
}
