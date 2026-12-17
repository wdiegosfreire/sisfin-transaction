package br.com.dfdevforge.sisfintransaction.queryapi.account.dtos;

import br.com.dfdevforge.sisfintransaction.transaction.model.account.entities.AccountEntity;
import lombok.Value;

/**
 * Representacao de AccountEntity exposta pela camada REST (/api/v1/accounts).
 * Nao expoe userIdentity nem as relacoes da entidade (accountParent/accountListChild).
 */
@Value
public class AccountDto {
	Long identity;
	String name;
	String level;
	String note;
	String icon;
	Boolean isInactive;
	Long parentIdentity;

	public static AccountDto from(AccountEntity account) {
		Long parentIdentity = account.getAccountParent() == null ? null : account.getAccountParent().getIdentity();

		return new AccountDto(
			account.getIdentity(),
			account.getName(),
			account.getLevel(),
			account.getNote(),
			account.getIcon(),
			account.getIsInactive(),
			parentIdentity
		);
	}
}
