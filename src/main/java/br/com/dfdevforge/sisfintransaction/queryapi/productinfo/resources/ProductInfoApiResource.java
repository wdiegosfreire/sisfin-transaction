package br.com.dfdevforge.sisfintransaction.queryapi.productinfo.resources;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.dfdevforge.sisfintransaction.commons.exceptions.BaseException;
import br.com.dfdevforge.sisfintransaction.queryapi.productinfo.dtos.ProductInfoDto;
import br.com.dfdevforge.sisfintransaction.queryapi.productinfo.services.ProductInfoQueryService;

/**
 * Camada REST somente leitura de ProductInfo, para chamadas secundarias de tela.
 */
@RestController
@RequestMapping(value = "/api/v1/product-infos")
public class ProductInfoApiResource {
	private final ProductInfoQueryService productInfoQueryService;

	@Autowired
	public ProductInfoApiResource(ProductInfoQueryService productInfoQueryService) {
		this.productInfoQueryService = productInfoQueryService;
	}

	@GetMapping
	public ResponseEntity<List<ProductInfoDto>> findAll(@RequestParam(required = false) String productCategoryIdentity) throws BaseException {
		if (productCategoryIdentity == null)
			return ResponseEntity.ok(this.productInfoQueryService.findAll());

		return ResponseEntity.ok(this.productInfoQueryService.findAllByProductCategory(productCategoryIdentity));
	}

	@GetMapping(value = "/{identity}")
	public ResponseEntity<ProductInfoDto> findByIdentity(@PathVariable String identity) throws BaseException {
		return ResponseEntity.ok(this.productInfoQueryService.findByIdentity(identity));
	}
}
