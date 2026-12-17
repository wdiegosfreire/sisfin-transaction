package br.com.dfdevforge.sisfintransaction.supermarket.model.productinfo.repositories;

import java.util.List;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.Tuple;

import org.springframework.stereotype.Repository;

import br.com.dfdevforge.sisfintransaction.supermarket.model.product.entities.ProductEntity;
import br.com.dfdevforge.sisfintransaction.supermarket.model.productcategory.entities.ProductCategoryEntity;
import br.com.dfdevforge.sisfintransaction.supermarket.model.productinfo.entities.ProductInfoEntity;
import br.com.dfdevforge.sisfintransaction.supermarket.model.productproperty.entities.ProductPropertyEntity;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class ProductInfoRepositorySelectByProductCategory {
	private final EntityManager entityManager;

	public List<ProductInfoEntity> execute(ProductCategoryEntity productCategory, Long userIdentity) {
		StringBuilder jpql = new StringBuilder();

		jpql.append(" select distinct ");
		jpql.append("   prc.identity as prcIdentity, prc.name as prcName, ");
		jpql.append("   ppt.identity as pptIdentity, ppt.name as pptName, ");
		jpql.append("   pri.description as priDescription ");
		jpql.append(" from ");
		jpql.append("   ProductInfoEntity as pri ");
		jpql.append("   inner join pri.product as pro ");
		jpql.append("   inner join pro.productCategory as prc ");
		jpql.append("   inner join pri.productProperty as ppt ");
		jpql.append(" where ");
		jpql.append("   prc.identity = :productCategoryIdentity ");
		jpql.append("   and pri.userIdentity = :userIdentity ");
		jpql.append(" order by ");
		jpql.append("   ppt.name, pri.description ");

		var query = this.entityManager.createQuery(jpql.toString(), Tuple.class);

		query.setParameter("productCategoryIdentity", productCategory.getIdentity());
		query.setParameter("userIdentity", userIdentity);

		return query.getResultList().stream().map(this::toProductInfo).collect(Collectors.toList());
	}

	private ProductInfoEntity toProductInfo(Tuple tuple) {
		var productCategory = new ProductCategoryEntity();
		productCategory.setIdentity(tuple.get("prcIdentity", String.class));
		productCategory.setName(tuple.get("prcName", String.class));

		var product = new ProductEntity();
		product.setProductCategory(productCategory);

		var productProperty = new ProductPropertyEntity();
		productProperty.setIdentity(tuple.get("pptIdentity", String.class));
		productProperty.setName(tuple.get("pptName", String.class));

		var productInfo = new ProductInfoEntity();
		productInfo.setDescription(tuple.get("priDescription", String.class));
		productInfo.setProduct(product);
		productInfo.setProductProperty(productProperty);

		return productInfo;
	}
}
