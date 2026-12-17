package br.com.dfdevforge.sisfintransaction.queryapi.productinfo.dtos;

import br.com.dfdevforge.sisfintransaction.supermarket.model.product.entities.ProductEntity;
import br.com.dfdevforge.sisfintransaction.supermarket.model.productcategory.entities.ProductCategoryEntity;
import br.com.dfdevforge.sisfintransaction.supermarket.model.productinfo.entities.ProductInfoEntity;
import br.com.dfdevforge.sisfintransaction.supermarket.model.productproperty.entities.ProductPropertyEntity;
import lombok.Value;

/**
 * Representacao de ProductInfoEntity exposta pela camada REST (/api/v1/product-infos).
 * Nao expoe userIdentity nem as relacoes da entidade; relacoes sao expostas por identity/name.
 *
 * Na consulta por categoria as linhas sao distintas por (categoria, propriedade, descricao),
 * entao identity, order, showInfo, showLabel e productIdentity vem nulos.
 */
@Value
public class ProductInfoDto {
	String identity;
	Integer order;
	String description;
	Boolean showInfo;
	Boolean showLabel;
	String productIdentity;
	String productPropertyIdentity;
	String productPropertyName;
	String productCategoryIdentity;
	String productCategoryName;

	public static ProductInfoDto from(ProductInfoEntity productInfo) {
		ProductEntity product = productInfo.getProduct();
		ProductPropertyEntity productProperty = productInfo.getProductProperty();
		ProductCategoryEntity productCategory = product == null ? null : product.getProductCategory();

		return new ProductInfoDto(
			productInfo.getIdentity(),
			productInfo.getOrder(),
			productInfo.getDescription(),
			productInfo.getShowInfo(),
			productInfo.getShowLabel(),
			product == null ? null : product.getIdentity(),
			productProperty == null ? null : productProperty.getIdentity(),
			productProperty == null ? null : productProperty.getName(),
			productCategory == null ? null : productCategory.getIdentity(),
			productCategory == null ? null : productCategory.getName()
		);
	}
}
