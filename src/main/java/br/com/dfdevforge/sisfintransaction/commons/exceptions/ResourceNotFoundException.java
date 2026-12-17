package br.com.dfdevforge.sisfintransaction.commons.exceptions;

public class ResourceNotFoundException extends BaseException implements HttpStatusNotFound {
	private static final long serialVersionUID = 1L;

	public ResourceNotFoundException() {
		super("Data Not Found", "The requested record was not found.");
	}
}
