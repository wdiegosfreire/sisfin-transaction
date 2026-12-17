package br.com.dfdevforge.sisfintransaction.queryapi.productinfo.services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.dfdevforge.sisfintransaction.commons.exceptions.ResourceNotFoundException;
import br.com.dfdevforge.sisfintransaction.commons.exceptions.UserUnauthorizedException;
import br.com.dfdevforge.sisfintransaction.commons.security.AuthenticatedUser;
import br.com.dfdevforge.sisfintransaction.queryapi.productinfo.dtos.ProductInfoDto;
import br.com.dfdevforge.sisfintransaction.supermarket.model.productcategory.entities.ProductCategoryEntity;
import br.com.dfdevforge.sisfintransaction.supermarket.model.productcategory.repositories.ProductCategoryRepository;
import br.com.dfdevforge.sisfintransaction.supermarket.model.productinfo.entities.ProductInfoEntity;
import br.com.dfdevforge.sisfintransaction.supermarket.model.productinfo.repositories.ProductInfoRepository;
import br.com.dfdevforge.sisfintransaction.supermarket.model.productinfo.repositories.ProductInfoRepositorySelectByProductCategory;

/**
 * Consultas de ProductInfo para a camada REST (/api/v1/product-infos).
 * O usuario e sempre obtido do token autenticado, nunca de parametro do cliente.
 */
@Service
@Transactional(readOnly = true)
public class ProductInfoQueryService {
	private final ProductInfoRepository productInfoRepository;
	private final ProductInfoRepositorySelectByProductCategory productInfoRepositorySelectByProductCategory;
	private final ProductCategoryRepository productCategoryRepository;

	@Autowired
	public ProductInfoQueryService(ProductInfoRepository productInfoRepository, ProductInfoRepositorySelectByProductCategory productInfoRepositorySelectByProductCategory, ProductCategoryRepository productCategoryRepository) {
		this.productInfoRepository = productInfoRepository;
		this.productInfoRepositorySelectByProductCategory = productInfoRepositorySelectByProductCategory;
		this.productCategoryRepository = productCategoryRepository;
	}

	public List<ProductInfoDto> findAll() throws UserUnauthorizedException {
		return toDtoList(this.productInfoRepository.findByUserIdentityOrderByOrderAsc(this.authenticatedUserIdentity()));
	}

	/**
	 * Propriedades/descricoes distintas usadas pelos produtos da categoria (ver ProductInfoDto).
	 * Categoria de outro usuario responde como inexistente (404).
	 */
	public List<ProductInfoDto> findAllByProductCategory(String productCategoryIdentity) throws UserUnauthorizedException, ResourceNotFoundException {
		Long userIdentity = this.authenticatedUserIdentity();
		ProductCategoryEntity productCategory = this.productCategoryRepository.findByIdentityAndUserIdentity(productCategoryIdentity, userIdentity);

		if (productCategory == null)
			throw new ResourceNotFoundException();

		return toDtoList(this.productInfoRepositorySelectByProductCategory.execute(productCategory, userIdentity));
	}

	/**
	 * Registro de outro usuario responde como inexistente (404), para nao revelar que o registro existe.
	 */
	public ProductInfoDto findByIdentity(String identity) throws UserUnauthorizedException, ResourceNotFoundException {
		ProductInfoEntity productInfo = this.productInfoRepository.findByIdentityAndUserIdentity(identity, this.authenticatedUserIdentity());

		if (productInfo == null)
			throw new ResourceNotFoundException();

		return ProductInfoDto.from(productInfo);
	}

	private Long authenticatedUserIdentity() throws UserUnauthorizedException {
		Long userIdentity = AuthenticatedUser.getIdentity();

		if (userIdentity == null)
			throw new UserUnauthorizedException();

		return userIdentity;
	}

	private static List<ProductInfoDto> toDtoList(List<ProductInfoEntity> productInfoList) {
		return productInfoList.stream().map(ProductInfoDto::from).collect(Collectors.toList());
	}
}
