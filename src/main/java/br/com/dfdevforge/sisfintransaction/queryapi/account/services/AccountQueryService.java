package br.com.dfdevforge.sisfintransaction.queryapi.account.services;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.dfdevforge.sisfintransaction.commons.exceptions.InvalidRequestParameterException;
import br.com.dfdevforge.sisfintransaction.commons.exceptions.ResourceNotFoundException;
import br.com.dfdevforge.sisfintransaction.commons.exceptions.UserUnauthorizedException;
import br.com.dfdevforge.sisfintransaction.commons.security.AuthenticatedUser;
import br.com.dfdevforge.sisfintransaction.queryapi.account.dtos.AccountDto;
import br.com.dfdevforge.sisfintransaction.transaction.model.account.entities.AccountEntity;
import br.com.dfdevforge.sisfintransaction.transaction.model.account.repositories.AccountRepository;
import br.com.dfdevforge.sisfintransaction.transaction.model.account.repositories.AccountRepositoryCustomized;

/**
 * Consultas de Account para a camada REST (/api/v1/accounts).
 * Diferente dos servicos de comando de tela (CommonService), e stateless e devolve dados tipados.
 * O usuario e sempre obtido do token autenticado, nunca de parametro do cliente.
 */
@Service
@Transactional(readOnly = true)
public class AccountQueryService {
	private static final int MIN_LEVEL = 1;
	private static final int MAX_LEVEL = 3;

	private final AccountRepository accountRepository;
	private final AccountRepositoryCustomized accountRepositoryCustomized;

	@Autowired
	public AccountQueryService(AccountRepository accountRepository, AccountRepositoryCustomized accountRepositoryCustomized) {
		this.accountRepository = accountRepository;
		this.accountRepositoryCustomized = accountRepositoryCustomized;
	}

	public List<AccountDto> findAll() throws UserUnauthorizedException {
		return toDtoList(this.accountRepository.findByUserIdentityOrderByLevel(this.authenticatedUserIdentity()));
	}

	public List<AccountDto> findAllByLevel(Integer level) throws UserUnauthorizedException, InvalidRequestParameterException {
		if (level < MIN_LEVEL || level > MAX_LEVEL)
			throw new InvalidRequestParameterException("level", "The level must be between " + MIN_LEVEL + " and " + MAX_LEVEL + ".");

		List<AccountEntity> accountList = this.accountRepositoryCustomized.searchAllWithLevel(level, this.authenticatedUserIdentity());
		accountList.sort(Comparator.comparing(AccountEntity::getLevel));

		return toDtoList(accountList);
	}

	public AccountDto findByIdentity(Long identity) throws UserUnauthorizedException, ResourceNotFoundException {
		return AccountDto.from(this.findOwnedAccount(identity));
	}

	public List<AccountDto> findChildren(Long parentIdentity) throws UserUnauthorizedException, ResourceNotFoundException {
		AccountEntity parent = this.findOwnedAccount(parentIdentity);

		return toDtoList(this.accountRepositoryCustomized.searchAllWithParent(parent.getIdentity(), parent.getUserIdentity()));
	}

	/**
	 * Conta de outro usuario responde como inexistente (404), para nao revelar que o registro existe.
	 */
	private AccountEntity findOwnedAccount(Long identity) throws UserUnauthorizedException, ResourceNotFoundException {
		AccountEntity account = this.accountRepository.findByIdentityAndUserIdentity(identity, this.authenticatedUserIdentity());

		if (account == null)
			throw new ResourceNotFoundException();

		return account;
	}

	private Long authenticatedUserIdentity() throws UserUnauthorizedException {
		Long userIdentity = AuthenticatedUser.getIdentity();

		if (userIdentity == null)
			throw new UserUnauthorizedException();

		return userIdentity;
	}

	private static List<AccountDto> toDtoList(List<AccountEntity> accountList) {
		return accountList.stream().map(AccountDto::from).collect(Collectors.toList());
	}
}
